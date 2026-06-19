package com.bytewallet.api.exceptions;

public class UnauthorizedTransferException extends BusinessException {
    public UnauthorizedTransferException(String message) {
        super(message);
    }
}
