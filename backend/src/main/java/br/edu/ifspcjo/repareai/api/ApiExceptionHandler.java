package br.edu.ifspcjo.repareai.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import br.edu.ifspcjo.repareai.service.exception.EmailAlreadyRegisteredException;
import br.edu.ifspcjo.repareai.service.exception.PasswordTooLongException;
import br.edu.ifspcjo.repareai.service.exception.UserNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<List<ApiError>> handleResponseStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(List.of(new ApiError(exception.getReason(), exception.getStatusCode().toString())));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<List<ApiError>> handleInvalidParameter(MethodArgumentTypeMismatchException exception) {
        String field = exception.getName();
        String label = switch (field) {
            case "category" -> "Categoria";
            case "initialDate" -> "Data inicial";
            case "finalDate" -> "Data final";
            default -> field;
        };
        return ResponseEntity.badRequest().body(List.of(new ApiError(label + " com valor inválido", field)));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<List<ApiError>> handleUserNotFound(UserNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(List.of(new ApiError("Usuário não encontrado", "UserNotFoundException")));
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<List<ApiError>> handleDuplicateEmail(EmailAlreadyRegisteredException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(List.of(new ApiError("E-mail já cadastrado", "EmailAlreadyRegisteredException")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<ApiError>> handleValidation(MethodArgumentNotValidException exception) {
        List<ApiError> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiError(validationMessage(error.getField(), error.getDefaultMessage()), error.getField()))
                .toList();
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<List<ApiError>> handleUnreadableMessage(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(List.of(new ApiError("Dados enviados em formato inválido", "InvalidRequestBody")));
    }

    @ExceptionHandler(PasswordTooLongException.class)
    public ResponseEntity<List<ApiError>> handlePasswordTooLong(PasswordTooLongException exception) {
        return ResponseEntity.badRequest()
                .body(List.of(new ApiError("A senha excede o tamanho máximo permitido", "InvalidPasswordLength")));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError("Usuário e/ou senha inválidos", "Unauthorized"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError(
                        "Você não tem permissão para executar esta ação",
                        "Forbidden"));
    }

    private String validationMessage(String field, String defaultMessage) {
        return switch (field) {
            case "name" -> "Informe um nome com no mínimo 3 caracteres";
            case "email" -> "Informe um e-mail válido";
            case "password" -> "A senha deve ter entre 8 e 72 caracteres";
            case "birthDate" -> "A data de nascimento deve estar no passado";
            case "gender" -> "Selecione um gênero válido";
            case "neighborhood" -> "Informe seu bairro";
            case "profile" -> "Selecione Morador ou Prestador";
            case "itemName", "category", "description" -> defaultMessage;
            default -> "Verifique o campo " + field;
        };
    }

    public record ApiError(String userMessage, String developerMessage) {
    }
}
