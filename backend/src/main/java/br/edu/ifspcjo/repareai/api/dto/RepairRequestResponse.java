package br.edu.ifspcjo.repareai.api.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import br.edu.ifspcjo.repareai.domain.model.RepairRequest;
import br.edu.ifspcjo.repareai.domain.model.User;

public record RepairRequestResponse(
        Long id,
        String itemName,
        RepairCategory category,
        String description,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate createdDate,
        Requester requester) {

    public static RepairRequestResponse from(RepairRequest request) {
        User requester = request.getRequester();
        return new RepairRequestResponse(request.getId(), request.getItemName(), request.getCategory(),
                request.getDescription(), request.getCreatedDate(),
                new Requester(requester.getId(), requester.getName()));
    }

    public record Requester(Long id, String name) {
    }
}
