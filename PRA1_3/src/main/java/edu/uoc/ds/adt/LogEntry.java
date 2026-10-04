package edu.uoc.ds.adt;

import edu.uoc.ds.adt.ISnakeGame.Direction;

/**
 * Entrada del log de auditoría: guarda la posición previa de la cabeza,
 * la dirección aplicada y el mensaje ("MOVE", "EAT" o "COLLISION").
 */
public class LogEntry {

    private final int x;
    private final int y;
    private final Direction direction;
    private final String msg;

    public LogEntry(int x, int y, Direction direction, String msg) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.msg = msg;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Direction getDirection() { return direction; }
    public String getMsg() { return msg; }
}