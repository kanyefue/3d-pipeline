package at.fhv.sysarch.lab3.pipeline.push;

import at.fhv.sysarch.lab3.obj.Face;
import java.util.function.Predicate;

public class PushFilterStep<T extends Face> implements Pushable<T> {
    private final Pushable<T> successor;
    private final Predicate<T> condition;
    
    public static final float FLUSH_SIGNAL = -67.0f;

    public PushFilterStep(Pushable<T> successor, Predicate<T> condition) {
        this.successor = successor;
        this.condition = condition;
    }

    @Override
    public void write(T payload) {
        if (payload.getV1().getW() == FLUSH_SIGNAL) {
            successor.write(payload);
            return;
        }

        if (condition.test(payload)) {
            successor.write(payload);
        }
    }
}