package com.bytehonor.sdk.toolkit.intent.exception;

/**
 * @author lijianqiang
 */
public class IntentException extends RuntimeException {

    private static final long serialVersionUID = 8241747723232910227L;

    public IntentException() {
        super();
    }

    public IntentException(String message) {
        super(message);
    }

    public IntentException(Exception cause) {
        super(cause);
    }
}
