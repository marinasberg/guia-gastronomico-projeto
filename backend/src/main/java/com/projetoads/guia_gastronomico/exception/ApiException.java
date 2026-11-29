package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/**
 * CLASSE ABSTRATA pai de todas as exceções de negócio do projeto.
 *
 * Cada situação (não encontrado, proibido, conflito...) é uma classe FILHA que
 * HERDA desta e sobrescreve getStatus() dizendo qual código HTTP devolver.
 * O GlobalExceptionHandler captura só ApiException e chama getStatus(): por
 * POLIMORFISMO, o método executado é o da classe filha que foi lançada.
 */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String message) {
        super(message);
    }

    /** Código HTTP que a resposta deve ter. Cada filha define o seu. */
    public abstract HttpStatus getStatus();
}
