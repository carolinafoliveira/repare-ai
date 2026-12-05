package br.edu.ifspcjo.repareai.service;

import static java.util.Objects.requireNonNull;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    public RepairRequestService(RepairRequestRepository repairRequests, UserRepository users) {
        this.repairRequests = repairRequests;
        this.users = users;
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
