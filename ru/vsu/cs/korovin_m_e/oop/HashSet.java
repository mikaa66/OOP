package ru.vsu.cs.korovin_m_e.oop;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class HashSet<T> implements Set<T> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private Node<T>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public HashSet() {
        table = new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    @SuppressWarnings("unchecked")
    public HashSet(int initialCapacity) {
        table = new Node[initialCapacity];
        size = 0;
    }

    private static class Node<T> {
        final T value;
        Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    @Override
    public boolean add(T element) {
        if (element == null) {
            throw new IllegalArgumentException("Null elements are not allowed");
        }

        if (size >= table.length * LOAD_FACTOR) {
            resize();
        }

        int index = getIndex(element);
        Node<T> current = table[index];

        while (current != null) {
            if (current.value.equals(element)) {
                return false;
            }
            current = current.next;
        }

        table[index] = new Node<>(element, table[index]);
        size++;
        return true;
    }

    @Override
    public boolean remove(T element) {
        int index = getIndex(element);
        Node<T> current = table[index];
        Node<T> prev = null;

        while (current != null) {
            if (current.value.equals(element)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }

        return false;
    }

    @Override
    public boolean contains(T element) {
        int index = getIndex(element);
        Node<T> current = table[index];

        while (current != null) {
            if (current.value.equals(element)) {
                return true;
            }
            current = current.next;
        }

        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        table = new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new HashSetIterator();
    }

    private class HashSetIterator implements Iterator<T> {
        private int currentIndex = 0;
        private Node<T> currentNode = null;
        private int visited = 0;

        @Override
        public boolean hasNext() {
            return visited < size;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            while (currentNode == null) {
                currentNode = table[currentIndex++];
            }

            T value = currentNode.value;
            currentNode = currentNode.next;
            visited++;

            return value;
        }
    }

    private int getIndex(T element) {
        return Math.abs(element.hashCode()) % table.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<T>[] oldTable = table;
        table = new Node[table.length * 2];
        size = 0;

        for (Node<T> node : oldTable) {
            Node<T> current = node;
            while (current != null) {
                add(current.value);
                current = current.next;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<T> iterator = iterator();
        while (iterator.hasNext()) {
            sb.append(iterator.next());
            if (iterator.hasNext()) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
