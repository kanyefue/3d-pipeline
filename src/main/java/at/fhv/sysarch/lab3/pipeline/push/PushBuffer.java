package at.fhv.sysarch.lab3.pipeline.push;

import at.fhv.sysarch.lab3.obj.Face;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PushBuffer<T extends Face> implements Pushable<T> {
    private final Pushable<T> successor;
    private final Comparator<T> comparator;
    private final List<T> buffer;

    public PushBuffer(Pushable<T> successor, Comparator<T> comparator) {
        this.successor = successor;
        this.comparator = comparator;
        this.buffer = new ArrayList<>();
    }

    @Override
    public void write(T payload) {
        if (payload.getV1().getW() == PushFilterStep.FLUSH_SIGNAL) {
            buffer.sort(comparator);
            for (T item : buffer) {
                successor.write(item);
            }
            buffer.clear();
            successor.write(payload);
        } else {
            buffer.add(payload);
        }
    }
}