package ru.smo.game;

public class AutomaticMode {

    private static final double T = 1.643;
    private static final double DELTA = 0.1;

    private static final int INITIAL_REQUESTS = 100;
    private static final int MAX_REQUESTS = 1000000;
    private static final int MAX_ITERATIONS = 20;

    public static void run(SimulationConfig baseConfig) {
        int n = INITIAL_REQUESTS;

        double previousP = -1;

        Simulator simulator = null;

        boolean converged = false;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            SimulationConfig config = new SimulationConfig(
                    baseConfig.getSources(),
                    baseConfig.getLambda(),
                    baseConfig.getDevices(),
                    baseConfig.getServiceMin(),
                    baseConfig.getServiceMax(),
                    baseConfig.getBufferSize(),
                    n,
                    baseConfig.getSeed()
            );

            simulator = new Simulator(config);
            simulator.run();

            double p = simulator.getStatistics()
                    .totalRefusalProbability();

            if (p == 0) {
                if (n >= MAX_REQUESTS) {
                    break;
                }

                previousP = -1;
                n = Math.min(n * 10, MAX_REQUESTS);

                continue;
            }

            double required = Math.ceil(
                    T * T * (1 - p)
                            / (p * DELTA * DELTA)
            );

            if (previousP > 0) {
                double difference =
                        Math.abs(p - previousP) / previousP;

                if (difference < DELTA && n >= required) {
                    converged = true;
                    break;
                }
            }

            if (n >= MAX_REQUESTS) {
                break;
            }

            previousP = p;

            n = (int) Math.min(
                    MAX_REQUESTS,
                    Math.max(n, required)
            );
        }

        ConsoleView.showSummary(simulator);

        System.out.println();

        System.out.printf(
                "Расчётное количество заявок: %d%n",
                simulator.getStatistics().totalGenerated()
        );

        System.out.println(
                "Заданная относительная точность: 10%"
        );

        System.out.println(
                "Доверительная вероятность: 90%"
        );

        System.out.println(
                converged
                        ? "Критерий сходимости выполнен"
                        : "Критерий сходимости не подтверждён"
        );
    }
}
