package ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import model.Patient;

public class CustomTriageMinHeap {
    private Patient[] heap;
    private int size;
    private final Comparator<Patient> comparator;

    public CustomTriageMinHeap(Comparator<Patient> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        this.comparator = comparator;
        this.heap = new Patient[16];
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void insert(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (size + 1 == heap.length) {
            resize(heap.length * 2);
        }
        size++;
        heap[size] = patient;
        swim(size);
    }

    public Patient peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Triage heap is empty.");
        }
        return heap[1];
    }

    public Patient extractMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Triage heap is empty.");
        }
        Patient min = heap[1];
        swap(1, size);
        heap[size] = null;
        size--;
        if (size > 0 && size <= (heap.length - 1) / 4 && heap.length > 16) {
            resize(Math.max(16, heap.length / 2));
        }
        if (!isEmpty()) {
            sink(1);
        }
        return min;
    }

    public List<Patient> toSortedList() {
        CustomTriageMinHeap copy = new CustomTriageMinHeap(comparator);
        for (int i = 1; i <= size; i++) {
            copy.insert(heap[i]);
        }
        List<Patient> ordered = new ArrayList<>(size);
        while (!copy.isEmpty()) {
            ordered.add(copy.extractMin());
        }
        return ordered;
    }

    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            swap(k, k / 2);
            k = k / 2;
        }
    }

    private void sink(int k) {
        while (2 * k <= size) {
            int j = 2 * k;
            if (j < size && greater(j, j + 1)) {
                j++;
            }
            if (!greater(k, j)) {
                break;
            }
            swap(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return comparator.compare(heap[i], heap[j]) > 0;
    }

    private void swap(int i, int j) {
        Patient temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize(int capacity) {
        Patient[] copy = new Patient[capacity];
        for (int i = 1; i <= size; i++) {
            copy[i] = heap[i];
        }
        heap = copy;
    }
}
