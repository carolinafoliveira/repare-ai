// Define e valida os campos que a API recebe para cadastrar ou editar o pedido.
package br.edu.ifspcjo.repareai.api.dto;

import br.edu.ifspcjo.repareai.domain.model.RepairCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RepairRequestInput(
        // Nome e descrição têm limites alinhados às colunas do banco. A categoria precisa ser um valor do enum.
        @NotBlank(message = "Informe o nome do item") @Size(max = 120, message = "O nome do item deve ter até 120 caracteres")
        String itemName,

        // A categoria é obrigatória e precisa corresponder aos códigos do enum RepairCategory.
        @NotNull(message = "Selecione uma categoria") RepairCategory category,

        // A descrição exige texto além de espaços e aceita até 1.000 caracteres.
        @NotBlank(message = "Informe a descrição") @Size(max = 1000, message = "A descrição deve ter até 1000 caracteres")
        String description) {
}
