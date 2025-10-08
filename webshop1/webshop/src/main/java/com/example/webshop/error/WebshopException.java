package com.example.webshop.error;

public abstract class WebshopException extends RuntimeException {
    public WebshopException(String message) { super(message); }
    public WebshopException(String message, Throwable cause) { super(message, cause); }
    public int status() { return 500; } // default

    public static final class DataAccess extends WebshopException {
        public DataAccess(String msg, Throwable cause) { super(msg, cause); }
        @Override public int status() { return 500; }
    }

    public static final class Validation extends WebshopException {
        public Validation(String msg) { super(msg); }
        @Override public int status() { return 400; }
    }

    public static final class NotFound extends WebshopException {
        public NotFound(String msg) { super(msg); }
        @Override public int status() { return 404; }
    }

    public static final class Forbidden extends WebshopException {
        public Forbidden(String msg) { super(msg); }
        @Override public int status() { return 403; }
    }

    public static final class Conflict extends WebshopException {
        public Conflict(String msg) { super(msg); }
        @Override public int status() { return 409; }
    }
}
