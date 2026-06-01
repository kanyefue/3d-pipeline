package at.fhv.sysarch.lab3.pipeline.push;

import java.util.function.Function;

public class PushMapper<I, O> implements Pushable<I> {
    private final Pushable<O> successor;
    private final Function<I, O> mappingFunction;

    public PushMapper(Pushable<O> successor, Function<I, O> mappingFunction) {
        this.successor = successor;
        this.mappingFunction = mappingFunction;
    }

    @Override
    public void write(I payload) {
        O mappedData = mappingFunction.apply(payload);
        successor.write(mappedData);
    }
}