package ru.smo.game;

public class StatisticsCollector {

    private final int[] generated;
    private final int[] refused;
    private final int[] served;

    private final double[] sumWaiting;
    private final double[] sumWaitingSquared;

    private final double[] sumService;
    private final double[] sumServiceSquared;

    private final double[] sumSystem;

    private final int[] waitingCount;

    public StatisticsCollector(int sources) {
        int size = sources + 1;

        generated = new int[size];
        refused = new int[size];
        served = new int[size];

        sumWaiting = new double[size];
        sumWaitingSquared = new double[size];

        sumService = new double[size];
        sumServiceSquared = new double[size];

        sumSystem = new double[size];

        waitingCount = new int[size];
    }

    public void registerGenerated(Request request) {
        generated[request.getSourceId()]++;
    }

    public void registerRefused(Request request) {
        refused[request.getSourceId()]++;
    }

    public void registerWaiting(Request request) {
        int id = request.getSourceId();

        double waiting = request.getWaitingTime();

        sumWaiting[id] += waiting;
        sumWaitingSquared[id] += waiting * waiting;

        waitingCount[id]++;
    }

    public void registerServed(Request request) {
        int id = request.getSourceId();

        served[id]++;

        double service = request.getServiceTime();
        double system = request.getSystemTime();

        sumService[id] += service;
        sumServiceSquared[id] += service * service;

        sumSystem[id] += system;
    }

    public int getGenerated(int sourceId) {
        return generated[sourceId];
    }

    public int getRefused(int sourceId) {
        return refused[sourceId];
    }

    public int getServed(int sourceId) {
        return served[sourceId];
    }

    public int getSourcesCount() {
        return generated.length - 1;
    }

    public double getRefusalProbability(int sourceId) {
        if (generated[sourceId] == 0) {
            return 0;
        }

        return (double) refused[sourceId]
                / generated[sourceId];
    }

    public double getAvgWaiting(int sourceId) {
        if (waitingCount[sourceId] == 0) {
            return 0;
        }

        return sumWaiting[sourceId]
                / waitingCount[sourceId];
    }

    public double getAvgService(int sourceId) {
        if (served[sourceId] == 0) {
            return 0;
        }

        return sumService[sourceId]
                / served[sourceId];
    }

    public double getAvgTimeInSystem(int sourceId) {
        if (served[sourceId] == 0) {
            return 0;
        }

        return sumSystem[sourceId]
                / served[sourceId];
    }

    public double getWaitingVariance(int sourceId) {
        int count = waitingCount[sourceId];

        if (count == 0) {
            return 0;
        }

        double mean = getAvgWaiting(sourceId);

        return Math.max(
                0,
                sumWaitingSquared[sourceId] / count
                        - mean * mean
        );
    }

    public double getServiceVariance(int sourceId) {
        int count = served[sourceId];

        if (count == 0) {
            return 0;
        }

        double mean = getAvgService(sourceId);

        return Math.max(
                0,
                sumServiceSquared[sourceId] / count
                        - mean * mean
        );
    }

    public int totalGenerated() {
        return sum(generated);
    }

    public int totalRefused() {
        return sum(refused);
    }

    public int totalServed() {
        return sum(served);
    }

    public double totalRefusalProbability() {
        if (totalGenerated() == 0) {
            return 0;
        }

        return (double) totalRefused() / totalGenerated();
    }

    public double getTotalAvgWaiting() {
        double sum = 0;
        int count = 0;

        for (int i = 1; i < generated.length; i++) {
            sum += sumWaiting[i];
            count += waitingCount[i];
        }

        return count == 0 ? 0 : sum / count;
    }

    public double getTotalAvgService() {
        double sum = 0;

        for (double value : sumService) {
            sum += value;
        }

        return totalServed() == 0
                ? 0
                : sum / totalServed();
    }

    public double getTotalAvgSystemTime() {
        double sum = 0;

        for (double value : sumSystem) {
            sum += value;
        }

        return totalServed() == 0
                ? 0
                : sum / totalServed();
    }

    private int sum(int[] values) {
        int result = 0;

        for (int i = 1; i < values.length; i++) {
            result += values[i];
        }

        return result;
    }
}
