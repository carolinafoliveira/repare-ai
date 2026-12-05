package br.edu.ifspcjo.repareai.api.dto;

import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RepairRequestInput(
        @NotBlank(message = "Informe o nome do item") @Size(max = 120, message = "O nome do item deve ter até 120 caracteres")
        String itemName,

        @NotNull(message = "Selecione uma categoria") RepairCategory category,

        @NotBlank(message = "Informe a descrição") @Size(max = 1000, message = "A descrição deve ter até 1000 caracteres")
        String description) {
}
