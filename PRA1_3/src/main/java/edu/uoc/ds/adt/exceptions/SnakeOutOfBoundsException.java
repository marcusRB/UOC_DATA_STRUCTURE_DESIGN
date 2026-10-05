package edu.uoc.ds.adt.exceptions;

/** Excepción lanzada cuando la serpiente intenta salir del tablero. */
public class SnakeOutOfBoundsException extends Exception {
    public SnakeOutOfBoundsException(String message) {
        super(message);
    }
}