package ru.smo.game;

import java.util.Random;

public class Device {

    private final int id;

    private final double a;
    private final double b;

    private final Random random;

    private final EventCalendar calendar;
    private final StatisticsCollector statistics;

    private Request currentRequest;

    private double busyUntil;
    private double totalBusyTime;

    public Device(
            int id,
            double a,
            double b,
            long seed,
            EventCalendar calendar,
            StatisticsCollector statistics
    ) {
        this.id = id;
        this.a = a;
        this.b = b;
        this.random = new Random(seed);

        this.calendar = calendar;
        this.statistics = statistics;
    }

    public boolean isFree() {
        return currentRequest == null;
    }

    public void serve(Request request, double now) {
        if (!isFree()) {
            throw new IllegalStateException(
                    "Прибор " + id + " уже занят"
            );
        }

        currentRequest = request;

        request.setServiceStart(now);

        double serviceTime = nextServiceTime();

        busyUntil = now + serviceTime;

        calendar.add(new Event(
                busyUntil,
                EventType.SERVICE_FINISHED,
                request,
                request.getSourceId(),
                id
        ));
    }

    public Request finish(double now) {
        if (isFree()) {
            throw new IllegalStateException(
                    "Прибор " + id + " свободен"
            );
        }

        Request completed = currentRequest;

        completed.setServiceEnd(now);

        totalBusyTime += completed.getServiceTime();

        statistics.registerServed(completed);

        currentRequest = null;

        return completed;
    }

    private double nextServiceTime() {
        return a + (b - a) * random.nextDouble();
    }

    public int getId() {
        return id;
    }

    public Request getCurrentRequest() {
        return currentRequest;
    }

    public double getBusyUntil() {
        return busyUntil;
    }

    public double getTotalBusyTime() {
        return totalBusyTime;
    }

    public double getUtilization(double totalTime) {
        if (totalTime <= 0) {
            return 0;
        }

        double busy = totalBusyTime;

        if (!isFree()) {
            busy += totalTime
                    - currentRequest.getTServiceStart();
        }

        return busy / totalTime;
    }
}
