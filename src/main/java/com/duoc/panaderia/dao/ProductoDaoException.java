package com.duoc.panaderia.dao;

public class ProductoDaoException extends RuntimeException {
    public ProductoDaoException(String message) {
        super(message);
    }

    public ProductoDaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
