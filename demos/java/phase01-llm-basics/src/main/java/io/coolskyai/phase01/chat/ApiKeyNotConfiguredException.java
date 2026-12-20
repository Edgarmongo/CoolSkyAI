package io.coolskyai.phase01.chat;

public class ApiKeyNotConfiguredException extends RuntimeException {

    public ApiKeyNotConfiguredException(String message) {
        super(message);
    }
}
