package ru.vsu.cs.korovin_m_e.oop;

import java.util.Iterator;

public interface MultiSet<T> extends Iterable<T> {
    boolean add(T element);
    boolean add(T element, int count);
    boolean remove(T element);
    boolean remove(T element, int count);
    int count(T element);
    boolean contains(T element);
    int size();
    boolean isEmpty();
    void clear();
    Iterator<T> iterator();
    int uniqueSize();
}