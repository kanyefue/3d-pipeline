package at.fhv.sysarch.lab3.pipeline.pull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class PullBuffer<T> implements Pullable<T> {
    private final Pullable<T> source;
    private final Comparator<T> comparator;
    private Iterator<T> sortedIterator;

    public PullBuffer(Pullable<T> source, Comparator<T> comparator) {
        this.source = source;
        this.comparator = comparator;
        this.sortedIterator = Collections.emptyIterator();
    }

    @Override
    public boolean hasNext() {
        // Wenn der aktuelle Iterator leer ist, aber die Quelle neue Daten hat (Neues Frame!)
        if (!sortedIterator.hasNext() && source.hasNext()) {
            List<T> buffer = new ArrayList<>();
            while (source.hasNext()) {
                buffer.add(source.pull());
            }
            buffer.sort(comparator);
            sortedIterator = buffer.iterator();
        }
        return sortedIterator.hasNext();
    }

    @Override
    public T pull() {
        if (hasNext()) {
            return sortedIterator.next();
        }
        return null;
    }
}