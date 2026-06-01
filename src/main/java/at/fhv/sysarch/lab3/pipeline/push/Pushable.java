package at.fhv.sysarch.lab3.pipeline.push;

public interface Pushable<T> {
    void write(T payload);
}