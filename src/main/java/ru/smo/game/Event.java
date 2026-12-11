package ru.smo.game;

public class Event {

    private final double time;
    private final EventType type;
    private final Request request;

    private final int sourceId;
    private final int deviceId;

    public Event(
            double time,
            EventType type,
            Request request,
            int sourceId,
            int deviceId
    ) {
        this.time = time;
        this.type = type;
        this.request = request;
        this.sourceId = sourceId;
        this.deviceId = deviceId;
    }

    public double getTime() {
        return time;
    }

    public EventType getType() {
        return type;
    }

    public Request getRequest() {
        return request;
    }

    public int getSourceId() {
        return sourceId;
    }

    public int getDeviceId() {
        return deviceId;
    }
}
