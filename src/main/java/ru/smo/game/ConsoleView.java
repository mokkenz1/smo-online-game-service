package ru.smo.game;

import java.util.List;
import java.util.Locale;

public class ConsoleView {

    public static void showHeader() {
        System.out.println();
        System.out.println("=".repeat(85));
        System.out.println("                 СМО ONLINE GAME SERVICE");
        System.out.println("                       Вариант №15");
        System.out.println("=".repeat(85));
    }

    public static void showStep(Simulator simulator, Event event) {
        showHeader();

        System.out.printf(
                Locale.US,
                "ШАГ №%d | Модельное время: %.6f с%n",
                simulator.getStepNumber(),
                simulator.getCurrentTime()
        );

        System.out.printf(
                Locale.US,
                "Предыдущее время: %.6f с | Интервал: %.6f с%n",
                simulator.getPreviousTime(),
                simulator.getLastInterval()
        );

        System.out.println();
        showEvent(event);
        showBuffer(simulator);
        showDevices(simulator);
        showPacket(simulator);
        showCounters(simulator);
    }

    private static void showEvent(Event event) {
        System.out.println("-".repeat(85));
        System.out.println("ПОСЛЕДНЕЕ СОБЫТИЕ");
        System.out.println("-".repeat(85));

        System.out.println("Тип: " + getEventName(event.getType()));

        if (event.getRequest() != null) {
            Request request = event.getRequest();

            System.out.println("Заявка: " + request);
            System.out.println("Источник: И" + request.getSourceId());
            System.out.println("Действие: " + request.getActionType());

            System.out.printf(
                    Locale.US,
                    "Время генерации: %.6f с%n",
                    request.getTGenerated()
            );

            if (request.getTBuffered() > 0
                    || request.getTGenerated() == 0) {
                System.out.printf(
                        Locale.US,
                        "Время поступления в буфер: %.6f с%n",
                        request.getTBuffered()
                );
            }

            if (request.getTServiceStart() > 0
                    || request.getTGenerated() == 0) {
                System.out.printf(
                        Locale.US,
                        "Начало обслуживания: %.6f с%n",
                        request.getTServiceStart()
                );
            }

            if (request.getTServiceEnd() > 0) {
                System.out.printf(
                        Locale.US,
                        "Завершение обслуживания: %.6f с%n",
                        request.getTServiceEnd()
                );

                System.out.printf(
                        Locale.US,
                        "Время ожидания: %.6f с%n",
                        request.getWaitingTime()
                );

                System.out.printf(
                        Locale.US,
                        "Время обслуживания: %.6f с%n",
                        request.getServiceTime()
                );

                System.out.printf(
                        Locale.US,
                        "Время пребывания: %.6f с%n",
                        request.getSystemTime()
                );
            }
        }

        if (event.getSourceId() > 0) {
            System.out.println("Источник события: И" + event.getSourceId());
        }

        if (event.getDeviceId() > 0) {
            System.out.println("Прибор: П" + event.getDeviceId());
        }
    }

    private static void showBuffer(Simulator simulator) {
        Buffer buffer = simulator.getBuffer();

        List<Request> slots = buffer.getSnapshot();

        System.out.println();
        System.out.println("-".repeat(85));
        System.out.println("БУФЕР");
        System.out.println("-".repeat(85));

        System.out.printf(
                "%-10s %-15s %-15s %-15s %-15s%n",
                "Ячейка",
                "Заявка",
                "Источник",
                "Поступление",
                "Состояние"
        );

        for (int i = 0; i < slots.size(); i++) {
            Request request = slots.get(i);

            if (request == null) {
                System.out.printf(
                        "%-10s %-15s %-15s %-15s %-15s%n",
                        "Б" + (i + 1),
                        "-",
                        "-",
                        "-",
                        "Свободно"
                );
            } else {
                System.out.printf(
                        Locale.US,
                        "%-10s %-15s %-15s %-15.6f %-15s%n",
                        "Б" + (i + 1),
                        request,
                        "И" + request.getSourceId(),
                        request.getTBuffered(),
                        "Занято"
                );
            }
        }

        System.out.println();

        System.out.println(
                "Указатель УБ: Б" + buffer.getPointer()
        );

        System.out.println(
                "Занято: " + buffer.getOccupiedCount()
                        + "/" + buffer.getCapacity()
        );

        System.out.println(
                "Свободно: "
                        + (buffer.getCapacity()
                        - buffer.getOccupiedCount())
                        + "/" + buffer.getCapacity()
        );
    }

    private static void showDevices(Simulator simulator) {
        System.out.println();
        System.out.println("-".repeat(85));
        System.out.println("ПРИБОРЫ");
        System.out.println("-".repeat(85));

        System.out.printf(
                "%-10s %-15s %-15s %-15s %-15s%n",
                "Прибор",
                "Состояние",
                "Заявка",
                "Начало",
                "Завершение"
        );

        for (Device device : simulator.getDevices()) {
            Request request = device.getCurrentRequest();

            if (request == null) {
                System.out.printf(
                        "%-10s %-15s %-15s %-15s %-15s%n",
                        "П" + device.getId(),
                        "Свободен",
                        "-",
                        "-",
                        "-"
                );
            } else {
                System.out.printf(
                        Locale.US,
                        "%-10s %-15s %-15s %-15.6f %-15.6f%n",
                        "П" + device.getId(),
                        "Занят",
                        request,
                        request.getTServiceStart(),
                        device.getBusyUntil()
                );

                System.out.printf(
                        Locale.US,
                        "           Ожидание заявки: %.6f с | "
                                + "Время обслуживания: %.6f с%n",
                        request.getBufferWaitingTime(),
                        device.getBusyUntil()
                                - request.getTServiceStart()
                );
            }
        }

        long busy = simulator.getDevices()
                .stream()
                .filter(device -> !device.isFree())
                .count();

        System.out.println();
        System.out.println(
                "Занято приборов: " + busy
                        + "/" + simulator.getDevices().size()
        );

        System.out.println(
                "Свободно приборов: "
                        + (simulator.getDevices().size() - busy)
                        + "/" + simulator.getDevices().size()
        );
    }

    private static void showPacket(Simulator simulator) {
        SelectionDispatcher dispatcher =
                simulator.getSelectionDispatcher();

        System.out.println();
        System.out.println("-".repeat(85));
        System.out.println("ПАКЕТНАЯ ОБРАБОТКА");
        System.out.println("-".repeat(85));

        if (!dispatcher.hasActivePacket()) {
            System.out.println("Активного пакета нет");
            return;
        }

        System.out.println(
                "Источник пакета: И" + dispatcher.getPacketSource()
        );

        System.out.println(
                "Ожидают передачи на прибор: "
                        + dispatcher.getPacketSnapshot()
        );

        System.out.println(
                "Обслуживаются в текущем пакете: "
                        + dispatcher.getActiveInPacket()
        );
    }

    private static void showCounters(Simulator simulator) {
        StatisticsCollector stats = simulator.getStatistics();

        System.out.println();
        System.out.println("-".repeat(85));
        System.out.println("ТЕКУЩАЯ СТАТИСТИКА");
        System.out.println("-".repeat(85));

        System.out.println(
                "Сгенерировано: " + stats.totalGenerated()
        );

        System.out.println(
                "Обслужено: " + stats.totalServed()
        );

        System.out.println(
                "Отказано: " + stats.totalRefused()
        );

        System.out.printf(
                Locale.US,
                "Процент отказов: %.2f%%%n",
                stats.totalRefusalProbability() * 100
        );
    }

    public static void showSummary(Simulator simulator) {
        StatisticsCollector stats = simulator.getStatistics();

        showHeader();

        System.out.println("ИТОГОВАЯ СТАТИСТИКА");
        System.out.println("=".repeat(85));

        System.out.println(
                "Количество источников: "
                        + simulator.getConfig().getSources()
        );

        System.out.println(
                "Количество приборов: "
                        + simulator.getConfig().getDevices()
        );

        System.out.println(
                "Размер буфера: "
                        + simulator.getConfig().getBufferSize()
        );

        System.out.println();
        System.out.println("ОБЩИЕ ПОКАЗАТЕЛИ");

        System.out.println(
                "Всего сгенерировано: " + stats.totalGenerated()
        );

        System.out.println(
                "Успешно обслужено: " + stats.totalServed()
        );

        System.out.println(
                "Отказано: " + stats.totalRefused()
        );

        System.out.printf(
                Locale.US,
                "Вероятность отказа: %.6f%n",
                stats.totalRefusalProbability()
        );

        System.out.printf(
                Locale.US,
                "Процент отказов: %.2f%%%n",
                stats.totalRefusalProbability() * 100
        );

        System.out.println();
        System.out.println("ХАРАКТЕРИСТИКИ ИСТОЧНИКОВ");

        System.out.printf(
                "%-8s %-10s %-10s %-10s %-12s %-12s %-12s %-12s %-12s%n",
                "Источник",
                "Nген",
                "Nобсл",
                "Nотк",
                "Pотк, %",
                "Tож, с",
                "Tобсл, с",
                "Tпреб, с",
                "Dож"
        );

        for (int i = 1; i <= stats.getSourcesCount(); i++) {
            System.out.printf(
                    Locale.US,
                    "%-8s %-10d %-10d %-10d %-12.3f "
                            + "%-12.6f %-12.6f %-12.6f %-12.7f%n",
                    "И" + i,
                    stats.getGenerated(i),
                    stats.getServed(i),
                    stats.getRefused(i),
                    stats.getRefusalProbability(i) * 100,
                    stats.getAvgWaiting(i),
                    stats.getAvgService(i),
                    stats.getAvgTimeInSystem(i),
                    stats.getWaitingVariance(i)
            );
        }

        System.out.println();
        System.out.println("ДИСПЕРСИЯ ВРЕМЕНИ ОБСЛУЖИВАНИЯ");

        for (int i = 1; i <= stats.getSourcesCount(); i++) {
            System.out.printf(
                    Locale.US,
                    "И%d: %.8f с²%n",
                    i,
                    stats.getServiceVariance(i)
            );
        }

        System.out.println();
        System.out.println("ХАРАКТЕРИСТИКИ ПРИБОРОВ");

        System.out.printf(
                "%-10s %-20s %-20s%n",
                "Прибор",
                "Время занятости",
                "Kисп, %"
        );

        for (Device device : simulator.getDevices()) {
            double busyTime = device.getTotalBusyTime();

            double utilization = device.getUtilization(
                    simulator.getCurrentTime()
            );

            System.out.printf(
                    Locale.US,
                    "%-10s %-20.6f %-20.3f%n",
                    "П" + device.getId(),
                    busyTime,
                    utilization * 100
            );
        }

        System.out.println();
        System.out.println("ОБЩИЕ ВРЕМЕННЫЕ ХАРАКТЕРИСТИКИ");

        System.out.printf(
                Locale.US,
                "Среднее время ожидания: %.6f с%n",
                stats.getTotalAvgWaiting()
        );

        System.out.printf(
                Locale.US,
                "Среднее время обслуживания: %.6f с%n",
                stats.getTotalAvgService()
        );

        System.out.printf(
                Locale.US,
                "Среднее время пребывания: %.6f с%n",
                stats.getTotalAvgSystemTime()
        );

        double totalUtilization = 0;

        for (Device device : simulator.getDevices()) {
            totalUtilization += device.getUtilization(
                    simulator.getCurrentTime()
            );
        }

        totalUtilization /= simulator.getDevices().size();

        System.out.printf(
                Locale.US,
                "Средняя загрузка приборов: %.3f%%%n",
                totalUtilization * 100
        );

        System.out.printf(
                Locale.US,
                "Общее время моделирования: %.6f с%n",
                simulator.getCurrentTime()
        );

        System.out.println(
                "Количество обработанных событий: "
                        + simulator.getStepNumber()
        );

        System.out.println("=".repeat(85));
    }

    private static String getEventName(EventType type) {
        return switch (type) {
            case REQUEST_GENERATED -> "Генерация заявки";
            case REQUEST_BUFFERED -> "Размещение в буфере";
            case REQUEST_REFUSED -> "Отказ заявки";
            case REQUEST_SELECTED -> "Выбор заявки из буфера";
            case REQUEST_SENT_TO_DEVICE -> "Передача на прибор";
            case SERVICE_FINISHED -> "Завершение обслуживания";
        };
    }
}
