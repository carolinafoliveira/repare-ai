// Expõe os endpoints de solicitações. Cada operação exige a permissão correspondente e usa a identidade autenticada.
package br.edu.ifspcjo.repareai.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifspcjo.repareai.api.dto.RepairRequestInput;
import br.edu.ifspcjo.repareai.api.dto.RepairRequestResponse;
import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import br.edu.ifspcjo.repareai.service.RepairRequestService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/repair-requests")
public class RepairRequestResource {

    private final RepairRequestService requests;

    public RepairRequestResource(RepairRequestService requests) {
        this.requests = requests;
    }

    // A listagem aceita categoria e datas opcionais. Authentication fornece o e-mail do morador ao serviço.
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_SEARCH_REPAIR_REQUEST')")
    public List<RepairRequestResponse> filter(
            @RequestParam(required = false) RepairCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate initialDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate finalDate,
            Authentication authentication) {
        return requests.filter(authentication.getName(), category, initialDate, finalDate);
    }

    // A variável de caminho id identifica o pedido, e o serviço restringe a busca ao dono.
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_SEARCH_REPAIR_REQUEST')")
    public RepairRequestResponse findById(@PathVariable long id, Authentication authentication) {
        return requests.findById(id, authentication.getName());
    }

    // Atende ao mesmo endereço de cadastro quando o navegador envia apenas os campos de texto.
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    // O retorno 201 indica criação. A validação do DTO ocorre antes de salvar.
    @PreAuthorize("hasAuthority('ROLE_REGISTER_REPAIR_REQUEST')")
    public RepairRequestResponse create(@Valid @RequestBody RepairRequestInput request, Authentication authentication) {
        return requests.create(request, authentication.getName());
    }

    // O formulário multipart traz os dados da solicitação e as fotos opcionais.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_REGISTER_REPAIR_REQUEST')")
    // A parte request tem o JSON e photos pode conter vários arquivos. Quando a parte de fotos está ausente, o serviço recebe uma lista vazia.
    public RepairRequestResponse createWithPhotos(@Valid @RequestPart("request") RepairRequestInput request,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            Authentication authentication) {
        return requests.createWithPhotos(request, authentication.getName(), photos == null ? List.of() : photos);
    }

    // O Angular consulta as imagens só quando o morador abre as fotos.
    @GetMapping("/{id}/photos")
    @PreAuthorize("hasAuthority('ROLE_SEARCH_REPAIR_REQUEST')")
    public List<String> photos(@PathVariable long id, Authentication authentication) {
        return requests.photos(id, authentication.getName());
    }

    // Atualiza os campos textuais de um pedido existente.
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_REGISTER_REPAIR_REQUEST')")
    // A edição recebe a identificação do pedido na URL e os novos campos no JSON.
    public RepairRequestResponse update(@PathVariable long id, @Valid @RequestBody RepairRequestInput request,
            Authentication authentication) {
        return requests.update(id, request, authentication.getName());
    }

    // A exclusão exige permissão de remoção e devolve 204 sem corpo quando termina com sucesso.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_REMOVE_REPAIR_REQUEST')")
    public void delete(@PathVariable long id, Authentication authentication) {
        requests.delete(id, authentication.getName());
    }
}
