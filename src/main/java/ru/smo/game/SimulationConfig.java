package ru.smo.game;

public class SimulationConfig {

    private final int sources;
    private final double lambda;
    private final int devices;
    private final double serviceMin;
    private final double serviceMax;
    private final int bufferSize;
    private final int requestLimit;
    private final long seed;

    public SimulationConfig(
            int sources,
            double lambda,
            int devices,
            double serviceMin,
            double serviceMax,
            int bufferSize,
            int requestLimit,
            long seed
    ) {
        if (sources < 1 || devices < 1 || bufferSize < 1
                || requestLimit < 1) {
            throw new IllegalArgumentException(
                    "Количество элементов должно быть положительным"
            );
        }

        if (!Double.isFinite(lambda)
                || !Double.isFinite(serviceMin)
                || !Double.isFinite(serviceMax)
                || lambda <= 0
                || serviceMin <= 0
                || serviceMax < serviceMin) {
            throw new IllegalArgumentException(
                    "Некорректные временные параметры"
            );
        }

        this.sources = sources;
        this.lambda = lambda;
        this.devices = devices;
        this.serviceMin = serviceMin;
        this.serviceMax = serviceMax;
        this.bufferSize = bufferSize;
        this.requestLimit = requestLimit;
        this.seed = seed;
    }

    public static SimulationConfig defaults() {
        return new SimulationConfig(
                1,
                5.0,
                3,
                0.05,
                0.15,
                10,
                1000,
                42
        );
    }

    public int getSources() {
        return sources;
    }

    public double getLambda() {
        return lambda;
    }

    public int getDevices() {
        return devices;
    }

    public double getServiceMin() {
        return serviceMin;
    }

    public double getServiceMax() {
        return serviceMax;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    public int getRequestLimit() {
        return requestLimit;
    }

    public long getSeed() {
        return seed;
    }
}
