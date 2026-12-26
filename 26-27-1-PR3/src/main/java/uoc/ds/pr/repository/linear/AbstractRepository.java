package uoc.ds.pr.repository.linear;

import uoc.ds.pr.util.DSList;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.BiConsumer;

public abstract class AbstractRepository<T> {

    protected final DSList<T> data;

    public AbstractRepository(DSList<T> storage) {
        this.data = storage;
    }

    protected T addElement(String id,
                              Function<String, T> creator,
                              BiConsumer<T, String[]> updater,
                              String... data) {
        T element = this.data.get(id);
        if (element == null) {
            element = creator.apply(id);
            this.data.put(id, element);
        } else {
            updater.accept(element, data);
        }

        return element;
    }

    protected T getElement(String id) {
        return data.get(id);
    }

    protected void removeElement(String id) {
        data.remove(id);
    }

    protected <E extends Exception> T getElementOrThrow(String id, Supplier<E> exceptionSupplier) throws E {
        T element = data.get(id);
        if (element == null) throw exceptionSupplier.get();
        return element;
    }

    protected int numElements() {
        return data.size();
    }
}
