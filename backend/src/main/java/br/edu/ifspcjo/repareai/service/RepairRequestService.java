// Aplica as regras de acesso, consulta e gravação dos pedidos e de suas fotos.
package br.edu.ifspcjo.repareai.service;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import br.edu.ifspcjo.repareai.api.dto.RepairRequestInput;
import br.edu.ifspcjo.repareai.api.dto.RepairRequestResponse;
import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import br.edu.ifspcjo.repareai.domain.model.RepairRequest;
import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.domain.model.UserProfile;
import br.edu.ifspcjo.repareai.repository.RepairRequestRepository;
import br.edu.ifspcjo.repareai.repository.UserRepository;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repairRequests;
    private final UserRepository users;
    private final JdbcTemplate jdbc;

    public RepairRequestService(RepairRequestRepository repairRequests, UserRepository users, JdbcTemplate jdbc) {
        this.repairRequests = repairRequests;
        this.users = users;
        this.jdbc = jdbc;
    }

    // O modo de leitura sinaliza que a consulta não pretende alterar dados.
    @Transactional(readOnly = true)
    public List<RepairRequestResponse> filter(String email, RepairCategory category,
            LocalDate initialDate, LocalDate finalDate) {
        // Rejeita datas invertidas antes de enviar o intervalo ao repositório.
        requireActiveResident(email);
        if (initialDate != null && finalDate != null && initialDate.isAfter(finalDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial deve ser anterior ou igual à final");
        }
        return repairRequests.filter(email, category, initialDate, finalDate).stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    // Busca os dados do pedido pelo ID após confirmar a identidade e o perfil do solicitante.
    public RepairRequestResponse findById(long id, String email) {
        requireActiveResident(email);
        return RepairRequestResponse.from(findOwnedRequest(id, email));
    }

    public RepairRequestResponse create(RepairRequestInput request, String email) {
        // Associa o pedido à conta obtida pela autenticação e deixa a entidade definir a data de criação.
        User requester = requireActiveResident(email);
        RepairRequest repairRequest = new RepairRequest(requester, request.itemName(), request.category(), request.description());
        return RepairRequestResponse.from(repairRequests.save(repairRequest));
    }

    // A contagem limita os arquivos de uma única solicitação. A transação envolve tanto o pedido quanto as fotos.
    public RepairRequestResponse createWithPhotos(RepairRequestInput request, String email, List<MultipartFile> photos) {
        if (photos.size() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione até 5 fotos");
        }

        // Se uma foto falhar, a transação desfaz também o cadastro da solicitação.
        RepairRequestResponse saved = create(request, email);
        for (int index = 0; index < photos.size(); index++) {
            // Cada arquivo deve ter conteúdo e ficar dentro do limite individual de 2 MB.
            MultipartFile photo = photos.get(index);
            if (photo.isEmpty() || photo.getSize() > 2 * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada foto deve ter até 2 MB e conter uma imagem");
            }

            byte[] data;
            // A leitura transforma o arquivo multipart em bytes. Uma falha de leitura cancela o cadastro.
            try {
                data = photo.getBytes();
            } catch (IOException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler a foto", exception);
            }
            // A tabela da V5 usa a posição para preservar a ordem dos arquivos. O MEDIUMBLOB guarda os bytes originais.
            jdbc.update("""
                    INSERT INTO repair_request_photos (request_id, position_index, media_type, image_data)
                    VALUES (?, ?, ?, ?)
                    """, saved.id(), index, photoMediaType(data), data);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    // Confirma que o pedido pertence ao morador antes de ler as fotos.
    public List<String> photos(long id, String email) {
        requireActiveResident(email);
        findOwnedRequest(id, email);
        // Devolve as fotos como URLs de dados na resposta autenticada.
        return jdbc.query("""
                SELECT media_type, image_data FROM repair_request_photos
                WHERE request_id = ? ORDER BY position_index
                """, (row, index) -> "data:" + row.getString("media_type") + ";base64,"
                        + Base64.getEncoder().encodeToString(row.getBytes("image_data")), id);
    }

    // Identifica o formato pela assinatura do arquivo, sem confiar na extensão.
    private String photoMediaType(byte[] data) {
        // Compara os primeiros bytes com os cabeçalhos esperados para JPEG, PNG e WebP.
        String header = java.util.HexFormat.of().formatHex(data, 0, Math.min(data.length, 16));
        if (header.startsWith("ffd8ff")) {
            return "image/jpeg";
        }
        if (header.startsWith("89504e470d0a1a0a")) {
            return "image/png";
        }
        if (header.matches("52494646[0-9a-f]{8}57454250565038(20|4c|58)")) {
            return "image/webp";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione imagens JPEG, PNG ou WebP");
    }

    // Carrega a entidade do morador, altera os campos textuais e devolve a resposta atualizada.
    public RepairRequestResponse update(long id, RepairRequestInput request, String email) {
        requireActiveResident(email);
        RepairRequest repairRequest = findOwnedRequest(id, email);
        repairRequest.update(request.itemName(), request.category(), request.description());
        return RepairRequestResponse.from(repairRequest);
    }

    // Exclui o pedido do morador. A chave estrangeira da V5 remove as fotos associadas em cascata.
    public void delete(long id, String email) {
        requireActiveResident(email);
        repairRequests.delete(requireNonNull(findOwnedRequest(id, email)));
    }

    // Inclui o dono na consulta para que uma conta só consiga operar em seus próprios pedidos.
    private RepairRequest findOwnedRequest(long id, String email) {
        return repairRequests.findByIdAndRequesterEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitação de conserto não encontrada"));
    }

    // Reconfere no banco se a conta ainda está ativa e tem o perfil de morador.
    private User requireActiveResident(String email) {
        User user = users.findByEmailIgnoreCase(email)
                .filter(candidate -> candidate.isActive())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuário inexistente ou inativo"));
        if (user.getProfile() != UserProfile.MORADOR) {
            throw new AccessDeniedException("O gerenciamento de solicitações exige o perfil Morador");
        }
        return user;
    }
}
