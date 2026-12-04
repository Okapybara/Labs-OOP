package factory_method.impl;

import factory_method.TrainCar;

public class FreightCar implements TrainCar {
    private double maxWeight; // макс грузоподъемность в тоннах
    private double currentWeight; // текущий вес груза
    private String cargoType; // тип груза

    public FreightCar() {
        this.maxWeight = 60.0;
        this.currentWeight = 0.0;
        this.cargoType = "не загружен";
    }

    @Override
    public void transport() {
        System.out.println("Грузовой вагон перевозит: " + cargoType + " (вес: " + currentWeight + " т)");
    }

    @Override
    public String getCarName() {
        return this.getClass().getSimpleName();
    }

    // загрузить
    public void loadCargo(double weight, String type) {
        currentWeight += weight;
        cargoType = type;

        if (currentWeight > maxWeight) {
            System.out.println("Внимание! Перегруз! Текущий вес: " + currentWeight + " т, максимум: " + maxWeight + " т.");
        }
        else System.out.println("Загружено " + weight + " т груза (" + type + ").");
    }

    // разгрузить
    public void unloadCargo() {
        System.out.println("Груз (" + cargoType + ") успешно разгружен.");
        currentWeight = 0.0;
        cargoType = "не загружен";
    }

    // проверить перегруз
    public boolean checkOverload() {
        return currentWeight > maxWeight;
    }


    public double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public String getCargoType() {
        return cargoType;
    }

    public void setCargoType(String cargoType) {
        this.cargoType = cargoType;
    }
}
