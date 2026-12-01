package br.edu.ifspcjo.repareai.service.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EmailAlreadyRegisteredException() {
        super("A user tried to register an email that already exists.");
    }
}
