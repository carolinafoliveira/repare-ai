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
        @NotBlank @Size(min = 3, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Past @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        @NotNull Gender gender,
        @NotBlank @Size(max = 100) String neighborhood,
        @NotNull UserProfile profile,
        @Size(max = 100) String displayName) {
}
