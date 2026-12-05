package br.edu.ifspcjo.repareai.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_SEARCH_REPAIR_REQUEST')")
    public List<RepairRequestResponse> filter(
            @RequestParam(required = false) RepairCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate initialDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate finalDate,
            Authentication authentication) {
        return requests.filter(authentication.getName(), category, initialDate, finalDate);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_SEARCH_REPAIR_REQUEST')")
    public RepairRequestResponse findById(@PathVariable long id, Authentication authentication) {
        return requests.findById(id, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_REGISTER_REPAIR_REQUEST')")
    public RepairRequestResponse create(@Valid @RequestBody RepairRequestInput request, Authentication authentication) {
        return requests.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_REGISTER_REPAIR_REQUEST')")
    public RepairRequestResponse update(@PathVariable long id, @Valid @RequestBody RepairRequestInput request,
            Authentication authentication) {
        return requests.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_REMOVE_REPAIR_REQUEST')")
    public void delete(@PathVariable long id, Authentication authentication) {
        requests.delete(id, authentication.getName());
    }
}
