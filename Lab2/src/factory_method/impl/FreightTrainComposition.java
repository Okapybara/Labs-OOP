package factory_method.impl;

import factory_method.TrainCar;
import factory_method.TrainComposition;

public class FreightTrainComposition extends TrainComposition {
    private String cargoDestination; // пункт назначения груза
    private double totalCargoWeight; // общий вес груза
    private String driverName; // имя машиниста

    public TrainCar createCar() {
        return new FreightCar();
    }

    // назначить машиниста
    public void assignDriver(String name) {
        this.driverName = name;
        System.out.println("Машинист назначен: " + driverName);
    }

    // расчет топлива
    public double calculateFuel() {
        return totalCargoWeight * 0.5;
    }

    // распечатать ведомость
    public void printManifest() {
        System.out.println("Грузовая ведомость: " + cargoDestination + ", вес: " + totalCargoWeight + " т");
    }


    public String getCargoDestination() {
        return cargoDestination;
    }

    public void setCargoDestination(String cargoDestination) {
        this.cargoDestination = cargoDestination;
    }

    public double getTotalCargoWeight() {
        return totalCargoWeight;
    }

    public void setTotalCargoWeight(double totalCargoWeight) {
        this.totalCargoWeight = totalCargoWeight;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }
}
