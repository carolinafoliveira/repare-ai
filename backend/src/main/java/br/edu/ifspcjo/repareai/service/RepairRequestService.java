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

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> filter(String email, RepairCategory category,
            LocalDate initialDate, LocalDate finalDate) {
        requireActiveResident(email);
        if (initialDate != null && finalDate != null && initialDate.isAfter(finalDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial deve ser anterior ou igual à final");
        }
        return repairRequests.filter(email, category, initialDate, finalDate).stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(long id, String email) {
        requireActiveResident(email);
        return RepairRequestResponse.from(findOwnedRequest(id, email));
    }

    public RepairRequestResponse create(RepairRequestInput request, String email) {
        User requester = requireActiveResident(email);
        RepairRequest repairRequest = new RepairRequest(requester, request.itemName(), request.category(), request.description());
        return RepairRequestResponse.from(repairRequests.save(repairRequest));
    }

    public RepairRequestResponse createWithPhotos(RepairRequestInput request, String email, List<MultipartFile> photos) {
        if (photos.size() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione até 5 fotos");
        }

        // Se uma foto falhar, a transação desfaz também o cadastro da solicitação.
        RepairRequestResponse saved = create(request, email);
        for (int index = 0; index < photos.size(); index++) {
            MultipartFile photo = photos.get(index);
            if (photo.isEmpty() || photo.getSize() > 2 * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada foto deve ter até 2 MB e conter uma imagem");
            }

            byte[] data;
            try {
                data = photo.getBytes();
            } catch (IOException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler a foto", exception);
            }
            jdbc.update("""
                    INSERT INTO repair_request_photos (request_id, position_index, media_type, image_data)
                    VALUES (?, ?, ?, ?)
                    """, saved.id(), index, photoMediaType(data), data);
        }
        return saved;
    }

    @Transactional(readOnly = true)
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

    public RepairRequestResponse update(long id, RepairRequestInput request, String email) {
        requireActiveResident(email);
        RepairRequest repairRequest = findOwnedRequest(id, email);
        repairRequest.update(request.itemName(), request.category(), request.description());
        return RepairRequestResponse.from(repairRequest);
    }

    public void delete(long id, String email) {
        requireActiveResident(email);
        repairRequests.delete(requireNonNull(findOwnedRequest(id, email)));
    }

    private RepairRequest findOwnedRequest(long id, String email) {
        return repairRequests.findByIdAndRequesterEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitação de conserto não encontrada"));
    }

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
