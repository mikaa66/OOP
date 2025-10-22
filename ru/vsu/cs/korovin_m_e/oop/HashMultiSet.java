package ru.vsu.cs.korovin_m_e.oop;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class HashMultiSet<T> implements MultiSet<T> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private MultiSetNode<T>[] table;
    private int elementCount;
    private int totalCount;

    @SuppressWarnings("unchecked")
    public HashMultiSet() {
        table = new MultiSetNode[DEFAULT_CAPACITY];
        elementCount = 0;
        totalCount = 0;
    }

    private static class MultiSetNode<T> {
        final T value;
        int count;
        MultiSetNode<T> next;

        MultiSetNode(T value, int count, MultiSetNode<T> next) {
            this.value = value;
            this.count = count;
            this.next = next;
        }
    }

    @Override
    public boolean add(T element) {
        return add(element, 1);
    }

    @Override
    public boolean add(T element, int count) {
        if (element == null) {
            throw new IllegalArgumentException("Null elements are not allowed");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }

        if (elementCount >= table.length * LOAD_FACTOR) {
            resize();
        }

        int index = getIndex(element);
        MultiSetNode<T> current = table[index];

        while (current != null) {
            if (current.value.equals(element)) {
                current.count += count;
                totalCount += count;
                return true;
            }
            current = current.next;
        }

        table[index] = new MultiSetNode<>(element, count, table[index]);
        elementCount++;
        totalCount += count;
        return true;
    }

    @Override
    public boolean remove(T element) {
        return remove(element, 1);
    }

    @Override
    public boolean remove(T element, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }

        int index = getIndex(element);
        MultiSetNode<T> current = table[index];
        MultiSetNode<T> prev = null;

        while (current != null) {
            if (current.value.equals(element)) {
                if (count >= current.count) {
                    if (prev == null) {
                        table[index] = current.next;
                    } else {
                        prev.next = current.next;
                    }
                    totalCount -= current.count;
                    elementCount--;
                } else {
                    current.count -= count;
                    totalCount -= count;
                }
                return true;
            }
            prev = current;
            current = current.next;
        }

        return false;
    }

    @Override
    public int count(T element) {
        int index = getIndex(element);
        MultiSetNode<T> current = table[index];

        while (current != null) {
            if (current.value.equals(element)) {
                return current.count;
            }
            current = current.next;
        }

        return 0;
    }

    @Override
    public boolean contains(T element) {
        return count(element) > 0;
    }

    @Override
    public int size() {
        return totalCount;
    }

    @Override
    public int uniqueSize() {
        return elementCount;
    }

    @Override
    public boolean isEmpty() {
        return totalCount == 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        table = new MultiSetNode[DEFAULT_CAPACITY];
        elementCount = 0;
        totalCount = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new HashMultiSetIterator();
    }

    private class HashMultiSetIterator implements Iterator<T> {
        private int currentIndex = 0;
        private MultiSetNode<T> currentNode = null;
        private int currentElementCount = 0;
        private int visitedTotal = 0;

        @Override
        public boolean hasNext() {
            return visitedTotal < totalCount;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            while (currentNode == null || currentElementCount >= currentNode.count) {
                if (currentNode != null) {
                    currentIndex++;
                }
                currentNode = table[currentIndex];
                currentElementCount = 0;

                while (currentNode == null && currentIndex < table.length - 1) {
                    currentIndex++;
                    currentNode = table[currentIndex];
                }
            }

            T value = currentNode.value;
            currentElementCount++;
            visitedTotal++;

            return value;
        }
    }

    private int getIndex(T element) {
        return Math.abs(element.hashCode()) % table.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        MultiSetNode<T>[] oldTable = table;
        table = new MultiSetNode[table.length * 2];
        elementCount = 0;
        totalCount = 0;

        for (MultiSetNode<T> node : oldTable) {
            MultiSetNode<T> current = node;
            while (current != null) {
                add(current.value, current.count);
                current = current.next;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (int i = 0; i < table.length; i++) {
            MultiSetNode<T> current = table[i];
            while (current != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(current.value);
                if (current.count > 1) {
                    sb.append("(x").append(current.count).append(")");
                }
                first = false;
                current = current.next;
            }
        }

        sb.append("]");
        return sb.toString();
    }
}