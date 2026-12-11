package ru.smo.game;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class SelectionDispatcher {

    private final Buffer buffer;
    private final List<Device> devices;
    private final StatisticsCollector statistics;
    private final EventCalendar calendar;

    private final Deque<Request> currentPacket;

    private int packetSource = -1;

    public SelectionDispatcher(
            Buffer buffer,
            List<Device> devices,
            StatisticsCollector statistics,
            EventCalendar calendar
    ) {
        this.buffer = buffer;
        this.devices = devices;
        this.statistics = statistics;
        this.calendar = calendar;

        this.currentPacket = new ArrayDeque<>();
    }

    public void onRequestBuffered(double now) {
        dispatch(now);
    }

    public void onDeviceFree(Device device, double now) {
        dispatch(now);
    }

    public void onRequestEvicted(Request request) {
        currentPacket.remove(request);

        if (currentPacket.isEmpty()) {
            packetSource = -1;
        }
    }

    private Device findFreeDevice() {
        for (Device device : devices) {
            if (device.isFree()) {
                return device;
            }
        }

        return null;
    }

    private void formPacket() {
        packetSource = buffer.getHighestPrioritySource();

        if (packetSource == -1) {
            return;
        }

        currentPacket.addAll(
                buffer.getRequestsBySource(packetSource)
        );
    }

    private Request selectRequest() {
        return currentPacket.pollFirst();
    }

    private void dispatch(double now) {
        while (true) {
            Device device = findFreeDevice();

            if (device == null) {
                return;
            }

            if (currentPacket.isEmpty()) {
                packetSource = -1;

                if (buffer.isEmpty()) {
                    return;
                }

                formPacket();
            }

            Request request = selectRequest();

            if (request == null) {
                return;
            }

            buffer.take(request);

            statistics.registerWaiting(request);

            calendar.record(new Event(
                    now,
                    EventType.REQUEST_SELECTED,
                    request,
                    request.getSourceId(),
                    0
            ));

            device.serve(request, now);

            calendar.record(new Event(
                    now,
                    EventType.REQUEST_SENT_TO_DEVICE,
                    request,
                    request.getSourceId(),
                    device.getId()
            ));
        }
    }

    public int getPacketSource() {
        return packetSource;
    }

    public List<Request> getPacketSnapshot() {
        return List.copyOf(currentPacket);
    }

    public boolean hasActivePacket() {
        return !currentPacket.isEmpty();
    }
}
