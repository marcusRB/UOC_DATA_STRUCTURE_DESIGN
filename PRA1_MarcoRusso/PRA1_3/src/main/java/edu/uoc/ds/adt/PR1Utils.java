package edu.uoc.ds.adt;



public class PR1Utils {

    /**
     * Invierte el contenido de una cola usando una pila auxiliar.
     * Tras la operación, la cola original queda vacía y se devuelve
     * una nueva cola con los elementos en orden inverso.
     */
    public static PR1Queue reverseQueue(PR1Queue original) {
        PR1Stack auxStack = new PR1Stack();
        PR1Queue result = new PR1Queue();

        // Cola -> Pila
        while (!original.getQueue().isEmpty()) {
            auxStack.push(original.poll());
        }

        // Pila -> Cola (queda invertida)
        while (!auxStack.getStack().isEmpty()) {
            result.add(auxStack.pop());
        }

        return result;
    }

    /**
     * Transfiere todos los elementos de una pila a una cola.
     * La pila queda vacía y la cola recibe los elementos en el
     * orden en que salen de la pila (LIFO -> FIFO).
     */
    public static PR1Queue stackToQueue(PR1Stack stack) {
        PR1Queue queue = new PR1Queue();
        while (!stack.getStack().isEmpty()) {
            queue.add(stack.pop());
        }
        return queue;
    }

    /**
     * Transfiere todos los elementos de una cola a una pila.
     */
    public static PR1Stack queueToStack(PR1Queue queue) {
        PR1Stack stack = new PR1Stack();
        while (!queue.getQueue().isEmpty()) {
            stack.push(queue.poll());
        }
        return stack;
    }

    /**
     * Suma todos los elementos de una pila sin destruirla.
     */
    public static int sumStack(PR1Stack stack) {
        PR1Stack aux = new PR1Stack();
        int sum = 0;
        while (!stack.getStack().isEmpty()) {
            int n = stack.pop();
            sum += n;
            aux.push(n);
        }
        // Restaurar la pila original
        while (!aux.getStack().isEmpty()) {
            stack.push(aux.pop());
        }
        return sum;
    }
}
