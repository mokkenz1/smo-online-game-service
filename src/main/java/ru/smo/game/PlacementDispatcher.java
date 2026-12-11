package ru.smo.game;

public class PlacementDispatcher {

    private final Buffer buffer;
    private final SelectionDispatcher selectionDispatcher;
    private final StatisticsCollector statistics;
    private final EventCalendar calendar;

    public PlacementDispatcher(
            Buffer buffer,
            SelectionDispatcher selectionDispatcher,
            StatisticsCollector statistics,
            EventCalendar calendar
    ) {
        this.buffer = buffer;
        this.selectionDispatcher = selectionDispatcher;
        this.statistics = statistics;
        this.calendar = calendar;
    }

    public void place(Request request, double now) {
        int index = buffer.findFreeSlotFromPointer();

        if (index == -1) {
            index = buffer.findRefuseCandidate();

            Request victim = buffer.evict(index);

            selectionDispatcher.onRequestEvicted(victim);

            statistics.registerRefused(victim);

            calendar.record(new Event(
                    now,
                    EventType.REQUEST_REFUSED,
                    victim,
                    victim.getSourceId(),
                    0
            ));
        }

        buffer.put(request, index, now);

        calendar.record(new Event(
                now,
                EventType.REQUEST_BUFFERED,
                request,
                request.getSourceId(),
                0
        ));

        selectionDispatcher.onRequestBuffered(now);
    }
}
