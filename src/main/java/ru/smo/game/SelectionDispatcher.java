package ru.smo.game;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class SelectionDispatcher {

    private final Buffer buffer;
    private final List<Device> devices;
    private final EventCalendar calendar;

    private final Deque<Request> currentPacket = new ArrayDeque<>();

    private int packetSource = -1;
    private int activeInPacket = 0;

    public SelectionDispatcher(
            Buffer buffer,
            List<Device> devices,
            EventCalendar calendar
    ) {
        this.buffer = buffer;
        this.devices = devices;
        this.calendar = calendar;
    }

    public void onRequestBuffered(double now) {
        dispatch(now);
    }

    public void onDeviceFree(Device device, double now) {
        activeInPacket--;
        dispatch(now);
    }

    public void onRequestEvicted(Request request) {
        if (currentPacket.remove(request)
                && currentPacket.isEmpty()
                && activeInPacket == 0) {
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

        if (packetSource != -1) {
            currentPacket.addAll(
                    buffer.getRequestsBySource(packetSource)
            );
        }
    }

    private void dispatch(double now) {
        while (true) {
            if (currentPacket.isEmpty()) {
                if (activeInPacket > 0) {
                    return;
                }

                packetSource = -1;

                if (buffer.isEmpty()) {
                    return;
                }

                formPacket();
            }

            Device device = findFreeDevice();

            if (device == null) {
                return;
            }

            Request request = currentPacket.pollFirst();

            if (request == null) {
                return;
            }

            buffer.take(request);

            calendar.record(new Event(
                    now,
                    EventType.REQUEST_SELECTED,
                    request,
                    request.getSourceId(),
                    0
            ));

            device.serve(request, now);
            activeInPacket++;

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

    public int getActiveInPacket() {
        return activeInPacket;
    }

    public boolean hasActivePacket() {
        return packetSource != -1;
    }
}
