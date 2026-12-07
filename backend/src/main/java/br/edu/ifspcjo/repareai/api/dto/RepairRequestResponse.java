// Define os dados do pedido devolvidos pela API. As fotos são consultadas separadamente.
package br.edu.ifspcjo.repareai.api.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import br.edu.ifspcjo.repareai.domain.model.RepairRequest;
import br.edu.ifspcjo.repareai.domain.model.User;

public record RepairRequestResponse(
        // A resposta expõe os dados utilizados na lista, incluindo a data e o solicitante.
        Long id,
        String itemName,
        RepairCategory category,
        String description,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate createdDate,
        Requester requester) {

    // Converte a entidade em resposta e copia somente os dados do solicitante previstos no contrato.
    public static RepairRequestResponse from(RepairRequest request) {
        User requester = request.getRequester();
        return new RepairRequestResponse(request.getId(), request.getItemName(), request.getCategory(),
                request.getDescription(), request.getCreatedDate(),
                new Requester(requester.getId(), requester.getName()));
    }

    // Este registro interno resume o solicitante pelo identificador e pelo nome.
    public record Requester(Long id, String name) {
    }
}
