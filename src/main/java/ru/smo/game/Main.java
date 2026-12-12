package ru.smo.game;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final SimulationConfig config =
            SimulationConfig.defaults();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            ConsoleView.showHeader();

            System.out.println("1. Пошаговый режим");
            System.out.println("2. Автоматический режим");
            System.out.println("0. Выход");

            System.out.print("\nВыберите режим: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> stepMode();
                case "2" -> automaticMode();
                case "0" -> running = false;
                default -> System.out.println(
                        "Некорректный пункт меню"
                );
            }
        }

        System.out.println("\nПрограмма завершена.");
    }

    private static void stepMode() {
        Simulator simulator = new Simulator(config);

        ConsoleView.showHeader();

        System.out.println("ПОШАГОВЫЙ РЕЖИМ");
        System.out.println(
                "Количество заявок: " + config.getRequestLimit()
        );

        System.out.println();
        System.out.println("Enter — следующий шаг");
        System.out.println("a — завершить автоматически");
        System.out.println("q — вернуться в меню");

        while (!simulator.isFinished()) {
            System.out.print("\n> ");

            String command = scanner.nextLine().trim();

            if (command.equalsIgnoreCase("q")) {
                return;
            }

            if (command.equalsIgnoreCase("a")) {
                simulator.run();
                break;
            }

            if (!command.isEmpty()) {
                System.out.println("Используйте Enter, a или q.");
                continue;
            }

            Event event = simulator.step();

            if (event != null) {
                ConsoleView.showStep(simulator, event);
            }
        }

        System.out.println("\nМОДЕЛИРОВАНИЕ ЗАВЕРШЕНО");

        ConsoleView.showSummary(simulator);

        System.out.println("\nНажмите Enter для возврата в меню.");
        scanner.nextLine();
    }

    private static void automaticMode() {
        Simulator simulator = new Simulator(config);

        System.out.println("\nАвтоматическое моделирование запущено...");

        simulator.run();

        ConsoleView.showSummary(simulator);

        System.out.println("\nНажмите Enter для возврата в меню.");
        scanner.nextLine();
    }
}
