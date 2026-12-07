// Define os dados de conta enviados ao navegador e mantém o hash da senha fora da resposta.
package br.edu.ifspcjo.repareai.api.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.ifspcjo.repareai.domain.model.Gender;
import br.edu.ifspcjo.repareai.domain.model.User;
import br.edu.ifspcjo.repareai.domain.model.UserProfile;

public record UserResponse(
        // A resposta contém dados de perfil, incluindo a data de nascimento no formato esperado pela interface.
        Long id,
        String name,
        String email,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        Gender gender,
        boolean active,
        String neighborhood,
        UserProfile profile,
        String displayName) {

    // Seleciona explicitamente os campos copiados da entidade para a resposta pública.
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getBirthDate(),
                user.getGender(),
                user.isActive(),
                user.getNeighborhood(),
                user.getProfile(),
                user.getDisplayName());
    }
}
