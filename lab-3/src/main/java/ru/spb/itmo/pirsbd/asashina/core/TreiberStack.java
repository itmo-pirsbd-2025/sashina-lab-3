package ru.spb.itmo.pirsbd.asashina.core;

import java.util.concurrent.atomic.AtomicStampedReference;

public class TreiberStack<T> {

    private final AtomicStampedReference<Node<T>> top = new AtomicStampedReference<>(null, 0);

    public void push(T value) {
        var newNode = new Node<>(value);
        var stamp = new int[1];
        Node<T> currentTop;
        do {
            currentTop = top.get(stamp);
            newNode.setNext(currentTop);
        } while (!top.compareAndSet(currentTop, newNode, stamp[0], stamp[0] + 1));
    }

    public T pop() {
        var stamp = new int[1];
        Node<T> currentTop;
        Node<T> newTop;
        do {
            currentTop = top.get(stamp);
            if (currentTop == null) {
                return null;
            }
            newTop = currentTop.getNext();
        } while (!top.compareAndSet(currentTop, newTop, stamp[0], stamp[0] + 1));
        return currentTop.getValue();
    }

    public boolean isEmpty() {
        var stamp = new int[1];
        return top.get(stamp) == null;
    }

    public T peek() {
        var stamp = new int[1];
        var currentTop = top.get(stamp);
        return currentTop != null
                ? currentTop.getValue()
                : null;
    }

}
