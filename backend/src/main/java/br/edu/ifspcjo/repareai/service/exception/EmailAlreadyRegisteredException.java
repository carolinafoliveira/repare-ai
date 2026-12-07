// Identifica e-mail duplicado para que a API possa devolver uma resposta de conflito.
package br.edu.ifspcjo.repareai.service.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // Carrega o motivo que permite distinguir esse caso de outras falhas de cadastro.
    public EmailAlreadyRegisteredException() {
        super("A user tried to register an email that already exists.");
    }
}
