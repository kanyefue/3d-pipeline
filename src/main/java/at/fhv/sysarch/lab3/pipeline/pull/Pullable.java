package at.fhv.sysarch.lab3.pipeline.pull;

public interface Pullable<T> {
    boolean hasNext();
    T pull();
}