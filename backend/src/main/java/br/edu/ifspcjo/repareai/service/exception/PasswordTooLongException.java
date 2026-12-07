// Identifica uma senha que excede o limite em bytes aceito pelo BCrypt.
package br.edu.ifspcjo.repareai.service.exception;

public class PasswordTooLongException extends RuntimeException {

    // O identificador fixa a versão serializável da exceção Java.
    private static final long serialVersionUID = 1L;
}
