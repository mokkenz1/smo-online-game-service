package ru.smo.game;

public class Request {

    private final int id;
    private final int sourceId;
    private final ActionType actionType;

    private final double tGenerated;

    private double tBuffered;
    private double tServiceStart;
    private double tServiceEnd;

    public Request(
            int id,
            int sourceId,
            ActionType actionType,
            double tGenerated
    ) {
        this.id = id;
        this.sourceId = sourceId;
        this.actionType = actionType;
        this.tGenerated = tGenerated;
    }

    public int getId() {
        return id;
    }

    public int getSourceId() {
        return sourceId;
    }

    public int getPriority() {
        return sourceId;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public double getTGenerated() {
        return tGenerated;
    }

    public double getTBuffered() {
        return tBuffered;
    }

    public double getTServiceStart() {
        return tServiceStart;
    }

    public double getTServiceEnd() {
        return tServiceEnd;
    }

    public void setBuffered(double time) {
        this.tBuffered = time;
    }

    public void setServiceStart(double time) {
        this.tServiceStart = time;
    }

    public void setServiceEnd(double time) {
        this.tServiceEnd = time;
    }

    public double getWaitingTime() {
        return tServiceStart - tGenerated;
    }

    public double getBufferWaitingTime() {
        return tServiceStart - tBuffered;
    }

    public double getServiceTime() {
        return tServiceEnd - tServiceStart;
    }

    public double getSystemTime() {
        return tServiceEnd - tGenerated;
    }

    @Override
    public String toString() {
        return sourceId + "." + id;
    }
}
