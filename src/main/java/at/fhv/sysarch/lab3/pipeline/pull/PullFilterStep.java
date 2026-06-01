package at.fhv.sysarch.lab3.pipeline.pull;

import java.util.function.Predicate;

public class PullFilterStep<T> implements Pullable<T> {
    private final Pullable<T> source;
    private final Predicate<T> condition;
    private T nextItem = null;

    public PullFilterStep(Pullable<T> source, Predicate<T> condition) {
        this.source = source;
        this.condition = condition;
    }

    @Override
    public boolean hasNext() {
        while (nextItem == null && source.hasNext()) {
            T item = source.pull();
            if (condition.test(item)) {
                nextItem = item;
            }
        }
        return nextItem != null;
    }

    @Override
    public T pull() {
        if (nextItem == null) {
            hasNext();
        }
        T itemToReturn = nextItem;
        nextItem = null;
        return itemToReturn;
    }
}