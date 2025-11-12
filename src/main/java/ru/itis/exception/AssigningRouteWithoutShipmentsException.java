package ru.itis.exception;

public class AssigningRouteWithoutShipmentsException extends RuntimeException {
    public AssigningRouteWithoutShipmentsException(String message) {
        super(message);
    }
}
