package ru.smo.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulator {

    private final SimulationConfig config;

    private final EventCalendar calendar;
    private final StatisticsCollector statistics;

    private final Buffer buffer;

    private final List<Source> sources;
    private final List<Device> devices;

    private final PlacementDispatcher placementDispatcher;
    private final SelectionDispatcher selectionDispatcher;

    private double currentTime;
    private double previousTime;

    private int stepNumber;

    public Simulator(SimulationConfig config) {
        this.config = config;

        calendar = new EventCalendar();

        statistics = new StatisticsCollector(
                config.getSources()
        );

        buffer = new Buffer(config.getBufferSize());

        sources = new ArrayList<>();
        devices = new ArrayList<>();

        Random random = new Random(config.getSeed());

        for (int i = 1; i <= config.getDevices(); i++) {
            devices.add(new Device(
                    i,
                    config.getServiceMin(),
                    config.getServiceMax(),
                    random.nextLong(),
                    calendar,
                    statistics
            ));
        }

        selectionDispatcher = new SelectionDispatcher(
                buffer,
                devices,
                calendar
        );

        placementDispatcher = new PlacementDispatcher(
                buffer,
                selectionDispatcher,
                statistics,
                calendar
        );

        for (int i = 1; i <= config.getSources(); i++) {
            sources.add(new Source(
                    i,
                    config.getLambda(),
                    random.nextLong(),
                    statistics
            ));
        }

        initialize();
    }

    private void initialize() {
        for (Source source : sources) {
            calendar.add(new Event(
                    source.nextInterval(),
                    EventType.REQUEST_GENERATED,
                    null,
                    source.getId(),
                    0
            ));
        }
    }

    public Event step() {
        Event event = calendar.next();

        if (event == null) {
            return null;
        }

        previousTime = currentTime;
        currentTime = event.getTime();

        stepNumber++;

        Event displayEvent = event;

        switch (event.getType()) {
            case REQUEST_GENERATED -> {
                Request request = handleGeneration(event);

                displayEvent = new Event(
                        currentTime,
                        EventType.REQUEST_GENERATED,
                        request,
                        request.getSourceId(),
                        0
                );
            }

            case SERVICE_FINISHED ->
                    handleServiceFinished(event);

            default -> throw new IllegalStateException(
                    "Неизвестный тип события: " + event.getType()
            );
        }

        checkBalance();
        checkPacket();
        return displayEvent;
    }

    private Request handleGeneration(Event event) {
        Source source = sources.get(event.getSourceId() - 1);

        Request request = source.generate(currentTime);

        calendar.record(new Event(
                currentTime,
                EventType.REQUEST_GENERATED,
                request,
                source.getId(),
                0
        ));

        placementDispatcher.place(request, currentTime);

        if (statistics.totalGenerated() < config.getRequestLimit()) {
            calendar.add(new Event(
                    currentTime + source.nextInterval(),
                    EventType.REQUEST_GENERATED,
                    null,
                    source.getId(),
                    0
            ));
        } else {
            calendar.stopGeneration();
        }

        return request;
    }

    private void handleServiceFinished(Event event) {
        Device device = devices.get(event.getDeviceId() - 1);

        Request completed = device.finish(currentTime);

        selectionDispatcher.onDeviceFree(device, currentTime);

        if (completed.getTServiceEnd() != currentTime) {
            throw new IllegalStateException(
                    "Ошибка времени завершения обслуживания"
            );
        }
    }

    public void run() {
        while (!isFinished()) {
            step();
        }
    }

    public boolean isFinished() {
        return calendar.isEmpty();
    }

    private void checkBalance() {
        int inBuffer = buffer.getOccupiedCount();
        int inDevices = 0;

        for (Device device : devices) {
            if (!device.isFree()) {
                inDevices++;
            }
        }

        int accounted = statistics.totalRefused()
                + statistics.totalServed()
                + inBuffer
                + inDevices;

        if (statistics.totalGenerated() != accounted) {
            throw new IllegalStateException(
                    "Нарушен баланс заявок: сгенерировано "
                            + statistics.totalGenerated()
                            + ", учтено " + accounted
            );
        }
    }

    private void checkPacket() {
        int packetSource = selectionDispatcher.getPacketSource();
        int active = 0;

        List<Request> buffered = buffer.getSnapshot();

        for (Request request : selectionDispatcher.getPacketSnapshot()) {
            if (request.getSourceId() != packetSource
                    || !buffered.contains(request)) {
                throw new IllegalStateException(
                        "Нарушена дисциплина формирования пакета"
                );
            }
        }

        for (Device device : devices) {
            if (!device.isFree()) {
                active++;

                if (device.getCurrentRequest().getSourceId()
                        != packetSource) {
                    throw new IllegalStateException(
                            "Одновременно обслуживаются разные пакеты"
                    );
                }
            }
        }

        if (active != selectionDispatcher.getActiveInPacket()) {
            throw new IllegalStateException(
                    "Нарушен баланс текущего пакета"
            );
        }
    }

    public double getCurrentTime() {
        return currentTime;
    }

    public double getPreviousTime() {
        return previousTime;
    }

    public double getLastInterval() {
        return currentTime - previousTime;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public SimulationConfig getConfig() {
        return config;
    }

    public StatisticsCollector getStatistics() {
        return statistics;
    }

    public Buffer getBuffer() {
        return buffer;
    }

    public List<Source> getSources() {
        return List.copyOf(sources);
    }

    public List<Device> getDevices() {
        return List.copyOf(devices);
    }

    public SelectionDispatcher getSelectionDispatcher() {
        return selectionDispatcher;
    }

    public EventCalendar getCalendar() {
        return calendar;
    }
}
