package ru.smo.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Buffer {

    private final Request[] slots;
    private final int capacity;
    private int pointer;

    public Buffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException(
                    "Размер буфера должен быть положительным"
            );
        }

        this.capacity = capacity;
        this.slots = new Request[capacity];
        this.pointer = 0;
    }

    public int findFreeSlotFromPointer() {
        for (int i = 0; i < capacity; i++) {
            int index = (pointer + i) % capacity;

            if (slots[index] == null) {
                return index;
            }
        }

        return -1;
    }

    public void put(Request request, int index, double now) {
        if (index < 0 || index >= capacity || slots[index] != null) {
            throw new IllegalStateException(
                    "Невозможно разместить заявку в буфере"
            );
        }

        slots[index] = request;
        request.setBuffered(now);

        pointer = (index + 1) % capacity;
    }

    public int findRefuseCandidate() {
        int candidate = -1;

        for (int i = 0; i < capacity; i++) {
            Request current = slots[i];

            if (current == null) {
                continue;
            }

            if (candidate == -1) {
                candidate = i;
                continue;
            }

            Request previous = slots[candidate];

            if (current.getPriority() > previous.getPriority()
                    || (current.getPriority() == previous.getPriority()
                    && current.getTGenerated()
                    < previous.getTGenerated())) {
                candidate = i;
            }
        }

        return candidate;
    }

    public Request evict(int index) {
        if (index < 0 || index >= capacity
                || slots[index] == null) {
            throw new IllegalArgumentException(
                    "Некорректная ячейка буфера"
            );
        }

        Request request = slots[index];
        slots[index] = null;

        return request;
    }

    public void take(Request request) {
        for (int i = 0; i < capacity; i++) {
            if (slots[i] == request) {
                slots[i] = null;
                return;
            }
        }

        throw new IllegalStateException(
                "Заявка не найдена в буфере"
        );
    }

    public int getHighestPrioritySource() {
        int sourceId = -1;

        for (Request request : slots) {
            if (request != null
                    && (sourceId == -1
                    || request.getPriority() < sourceId)) {
                sourceId = request.getSourceId();
            }
        }

        return sourceId;
    }

    public List<Request> getRequestsBySource(int sourceId) {
        List<Request> requests = new ArrayList<>();

        for (Request request : slots) {
            if (request != null
                    && request.getSourceId() == sourceId) {
                requests.add(request);
            }
        }

        requests.sort(
                Comparator.comparingDouble(Request::getTGenerated)
                        .thenComparingInt(Request::getId)
        );

        return requests;
    }

    public boolean isEmpty() {
        for (Request request : slots) {
            if (request != null) {
                return false;
            }
        }

        return true;
    }

    public int getPointer() {
        return pointer + 1;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedCount() {
        int count = 0;

        for (Request request : slots) {
            if (request != null) {
                count++;
            }
        }

        return count;
    }

    public List<Request> getSnapshot() {
        List<Request> result = new ArrayList<>();

        for (Request request : slots) {
            result.add(request);
        }

        return result;
    }
}
