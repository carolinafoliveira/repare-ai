// Valida os campos do cadastro antes que o serviço tente salvar a conta.
package br.edu.ifspcjo.repareai.api.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.ifspcjo.repareai.domain.model.Gender;
import br.edu.ifspcjo.repareai.domain.model.UserProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(
        // @NotBlank, @Email e @Size bloqueiam valores vazios, formato incorreto e valores fora dos limites.
        @NotBlank @Size(min = 3, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        // O nascimento deve ser informado como uma data no passado. Gênero e perfil precisam corresponder aos enums.
        @NotNull @Past @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        @NotNull Gender gender,
        @NotBlank @Size(max = 100) String neighborhood,
        @NotNull UserProfile profile,
        @Size(max = 100) String displayName) {
}
