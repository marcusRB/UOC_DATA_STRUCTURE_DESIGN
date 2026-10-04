package edu.uoc.ds.adt.expections;

/** Excepción lanzada cuando la serpiente intenta salir del tablero. */
public class SnakeOutOfBoundsException extends Exception {
    public SnakeOutOfBoundsException(String message) {
        super(message);
    }
}