package ru.vsu.cs.korovin_m_e.oop;

import java.util.Iterator;

public interface Set<T> extends Iterable<T> {
    boolean add(T element);
    boolean remove(T element);
    boolean contains(T element);
    int size();
    boolean isEmpty();
    void clear();
    Iterator<T> iterator();
}