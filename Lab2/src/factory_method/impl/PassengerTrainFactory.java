package factory_method.impl;

import factory_method.TrainComposition;
import factory_method.TrainCar;

public class PassengerTrainFactory extends TrainComposition {
    private String departureStation; // станция отправления
    private int passengersBoarded; // все пассажиры
    private double ticketPrice; // цена билета

    @Override
    public TrainCar createCar() {
        return new PassengerCar();
    }

    // объявить о посадке
    public void announceBoarding() {
        System.out.println("Объявлена посадка на поезд №" + getTrainNumber() + " со станции " + departureStation);
    }

    // посадить пассажиров
    public void boardPassengers(int count) {
        passengersBoarded += count;
        System.out.println("Село пассажиров: " + count + ", всего: " + passengersBoarded);
    }

    // общая выручка
    public double calculateTotalRevenue() {
        return passengersBoarded * ticketPrice;
    }


    public String getDepartureStation() {
        return departureStation;
    }

    public void setDepartureStation(String departureStation) {
        this.departureStation = departureStation;
    }

    public int getPassengersBoarded() {
        return passengersBoarded;
    }

    public void setPassengersBoarded(int passengersBoarded) {
        this.passengersBoarded = passengersBoarded;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
