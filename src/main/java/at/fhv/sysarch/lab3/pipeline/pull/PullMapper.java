package at.fhv.sysarch.lab3.pipeline.pull;

import java.util.function.Function;

public class PullMapper<I, O> implements Pullable<O> {
    private final Pullable<I> source;
    private final Function<I, O> mappingFunction;

    public PullMapper(Pullable<I> source, Function<I, O> mappingFunction) {
        this.source = source;
        this.mappingFunction = mappingFunction;
    }

    @Override
    public boolean hasNext() {
        return source.hasNext();
    }

    @Override
    public O pull() {
        return mappingFunction.apply(source.pull());
    }
}