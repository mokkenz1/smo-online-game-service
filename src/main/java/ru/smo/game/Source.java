package ru.smo.game;

import java.util.Random;

public class Source {

    private final int id;
    private final double lambda;

    private final Random random;

    private int requestCounter = 0;

    private final StatisticsCollector statistics;

    public Source(
            int id,
            double lambda,
            long seed,
            StatisticsCollector statistics
    ) {
        this.id = id;
        this.lambda = lambda;
        this.random = new Random(seed);
        this.statistics = statistics;
    }

    public Request generate(double now) {
        requestCounter++;

        ActionType[] types = ActionType.values();

        ActionType actionType =
                types[random.nextInt(types.length)];

        Request request = new Request(
                requestCounter,
                id,
                actionType,
                now
        );

        statistics.registerGenerated(request);

        return request;
    }

    public double nextInterval() {
        double r;

        do {
            r = random.nextDouble();
        } while (r == 0.0);

        return -Math.log(r) / lambda;
    }

    public int getId() {
        return id;
    }

    public int getRequestCounter() {
        return requestCounter;
    }
}
