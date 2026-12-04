package factory_method;

import factory_method.impl.FreightCar;

public abstract class TrainComposition {
    private String trainNumber; // номер поезда
    private String route; // маршрут
    private int carCount; // кол-во вагонов

    public TrainCar createCar() {
        return new FreightCar();
    }

    public void planJourney() {
        System.out.println("Формирование поезда №" + trainNumber);
        System.out.println("Маршрут: " + route);
        System.out.println("Проверка вагонов...");

        carCount = 0;
        int numberOfCars = 3;
        System.out.println("Добавляем " + numberOfCars + " вагона в состав...");

        for (int i = 1; i <= numberOfCars; i++) {
            TrainCar car = createCar();
            addCarToTrain();
            System.out.println("Вагон #" + i + ": " + car.getCarName());
            car.transport();
        }

        System.out.println("Сборка состава завершена. Всего вагонов: " + carCount);
        System.out.println("Отправление...");
    }

    // добавить вагон
    public void addCarToTrain() {
        carCount++;
        System.out.println("Вагон добавлен в состав. Всего вагонов: " + carCount);
    }

    // получить информацию о поезде
    public String getTrainInfo() {
        return "Поезд №" + trainNumber + ", маршрут: " + route + ", вагонов: " + carCount;
    }

    // пересобрать состав
    public void rebuildTrain(int count) {
        carCount = 0;
        this.carCount = count;
        System.out.println("Состав пересобран. Новое количество вагонов: " + count);
    }

    public String getTrainNumber() {
        return trainNumber;
    }


    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public int getCarCount() {
        return carCount;
    }

    public void setCarCount(int carCount) {
        this.carCount = carCount;
    }
}
