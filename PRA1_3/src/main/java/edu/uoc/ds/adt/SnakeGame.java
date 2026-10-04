package edu.uoc.ds.adt;

import edu.uoc.ds.adt.expections.SnakeOutOfBoundsException;
import edu.uoc.ds.adt.model.ISnake;
import edu.uoc.ds.adt.Segment;
import edu.uoc.ds.adt.model.Snake;
import edu.uoc.ds.adt.sequential.Queue;
import edu.uoc.ds.adt.sequential.QueueArrayImpl;
import edu.uoc.ds.traversal.Iterator;

/**
 * Implementación del juego Snake: mantiene el tablero, la serpiente
 * (TAD LinkedList) y un log de auditoría (TAD QueueArrayImpl).
 */
public class SnakeGame implements ISnakeGame {

    private static final char EMPTY = '.';
    private static final char FOOD  = '@';
    private static final char SNAKE = 'S';

    private final ISnake snake;
    private final char[][] board;
    private final Queue<LogEntry> log;

    public SnakeGame() {
        this.snake = new Snake();
        this.board = new char[BOARD_SIZE][BOARD_SIZE];
        this.log = new QueueArrayImpl<>(MAX_LOG_SIZE);
        clearBoard();
    }

    /** Inicializa el tablero con celdas vacías. */
    private void clearBoard() {
        for (int y = 0; y < BOARD_SIZE; y++)
            for (int x = 0; x < BOARD_SIZE; x++)
                board[y][x] = EMPTY;
    }

    /** Añade un segmento al final de la serpiente y lo marca en el tablero. */
    @Override
    public void addSegment(int x, int y) {
        if (!inBounds(x, y)) return;
        snake.addSegment(x, y);
        board[y][x] = SNAKE;
    }

    /** Añade varios segmentos en orden (el primero será la cabeza). */
    @Override
    public void addSegments(int[][] segments) {
        for (int[] s : segments) addSegment(s[0], s[1]);
    }

    @Override
    public int size() { return snake.size(); }

    /** Coloca comida en la celda indicada. */
    @Override
    public void addFood(int x, int y) {
        if (inBounds(x, y)) board[y][x] = FOOD;
    }

    @Override
    public boolean hasFoodAt(int x, int y) {
        return inBounds(x, y) && board[y][x] == FOOD;
    }

    @Override
    public char getSegment(int x, int y) {
        return inBounds(x, y) ? board[y][x] : EMPTY;
    }

    @Override
    public Segment head() { return snake.head(); }

    @Override
    public Segment tail() { return snake.tail(); }

    /**
     * Mueve la serpiente en la dirección indicada.
     * - Registra en el log la posición PREVIA de la cabeza.
     * - Si come: registra EAT + MOVE y no elimina la cola.
     * - Si colisiona: registra COLLISION y lanza SnakeOutOfBoundsException.
     */
    @Override
    public void move(Direction direction) throws SnakeOutOfBoundsException {

        Segment currentHead = snake.head();
        if (currentHead == null) return;

        int preX = currentHead.getX();
        int preY = currentHead.getY();
        int newX = preX + direction.getDx();
        int newY = preY + direction.getDy();

        // Colisión con las paredes
        if (!inBounds(newX, newY)) {
            addLog(preX, preY, direction, "COLLISION");
            throw new SnakeOutOfBoundsException(
                    "Snake out of bounds at {" + newX + "," + newY + "}"
            );
        }

        boolean eats = hasFoodAt(newX, newY);

        if (eats) {
            // Crece: EAT y MOVE con la posición previa, sin eliminar la cola
            addLog(preX, preY, direction, "EAT");
            addLog(preX, preY, direction, "MOVE");
            snake.addHead(new Segment(newX, newY));
            board[newY][newX] = SNAKE;
        } else {
            // Movimiento normal: MOVE, eliminar la cola y añadir nueva cabeza
            addLog(preX, preY, direction, "MOVE");
            Segment oldTail = snake.deleteTail();
            if (oldTail != null && inBounds(oldTail.getX(), oldTail.getY())) {
                board[oldTail.getY()][oldTail.getX()] = EMPTY;
            }
            snake.addHead(new Segment(newX, newY));
            board[newY][newX] = SNAKE;
        }
    }

    @Override
    public Iterator<LogEntry> logEntries() {
        return log.values();
    }

    // ---------- Helpers ----------

    /** Añade una entrada al log respetando el tamaño máximo. */
    private void addLog(int x, int y, Direction direction, String msg) {
        if (log.size() >= MAX_LOG_SIZE) log.poll();
        log.add(new LogEntry(x, y, direction, msg));
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE;
    }
}