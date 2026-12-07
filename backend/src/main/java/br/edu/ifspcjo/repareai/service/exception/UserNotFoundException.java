// Indica que o identificador consultado não corresponde a uma conta.
package br.edu.ifspcjo.repareai.service.exception;

public class UserNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // Inclui o ID consultado na exceção para facilitar o diagnóstico interno.
    public UserNotFoundException(long id) {
        super("User with id " + id + " was not found.");
    }
}
