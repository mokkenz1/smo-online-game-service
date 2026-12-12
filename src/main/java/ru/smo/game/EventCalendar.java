package ru.smo.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class EventCalendar {

    private final PriorityQueue<Event> events;
    private final List<Event> log;

    public EventCalendar() {
        Comparator<Event> comparator =
                Comparator.comparingDouble(Event::getTime)
                        .thenComparingInt(event ->
                                event.getType() == EventType.SERVICE_FINISHED
                                        ? 0 : 1
                        )
                        .thenComparingInt(Event::getSourceId)
                        .thenComparingInt(Event::getDeviceId);

        events = new PriorityQueue<>(comparator);
        log = new ArrayList<>();
    }

    public void add(Event event) {
        events.add(event);
    }

    public void record(Event event) {
        log.add(event);
    }

    public Event next() {
        Event event = events.poll();

        if (event != null) {
            log.add(event);
        }

        return event;
    }

    public void stopGeneration() {
        events.removeIf(
                event -> event.getType() == EventType.REQUEST_GENERATED
        );
    }

    public boolean isEmpty() {
        return events.isEmpty();
    }

    public List<Event> getLog() {
        return List.copyOf(log);
    }

    public List<Event> getSnapshot() {
        List<Event> snapshot = new ArrayList<>(events);

        snapshot.sort(
                Comparator.comparingDouble(Event::getTime)
                        .thenComparingInt(event ->
                                event.getType() == EventType.SERVICE_FINISHED
                                        ? 0 : 1
                        )
                        .thenComparingInt(Event::getSourceId)
                        .thenComparingInt(Event::getDeviceId)
        );

        return snapshot;
    }
}
