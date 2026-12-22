package com.novabank.novabank.statement.batch;

public class StatementInconsistencyException extends RuntimeException{
    public StatementInconsistencyException(String message) {
        super(message);
    }
}
