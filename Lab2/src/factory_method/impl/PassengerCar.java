package factory_method.impl;

import factory_method.TrainCar;

public class PassengerCar implements TrainCar {
    private int capacity; // вместимость
    private String comfortClass; // эконом, стандарт и тд
    private double ticketPrice; // цена билета

    public PassengerCar() {
        this.capacity = 54;
        this.comfortClass = "стандарт";
        this.ticketPrice = 1500.0;
    }

    @Override
    public void transport() {
        System.out.println("Пассажирский вагон (" + comfortClass + ") перевозит пассажиров. Цена билета: " + ticketPrice + " руб.");
    }

    @Override
    public String getCarName() {
        return this.getClass().getSimpleName();
    }

    // посадить пассажира
    public void boardPassenger() {
        if (capacity > 0) {
            capacity--;
            System.out.println("Пассажир посажен. Свободных мест осталось: " + capacity);
        }
        else System.out.println("Мест в вагоне нет!");
    }

    // объявить след остановку
    public void announceStop(String stationName) {
        System.out.println("Следующая остановка: " + stationName);
    }

    // рассчитать выручку
    public double calculateRevenue(int ticketsSold) {
        return ticketsSold * ticketPrice;
    }


    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getComfortClass() {
        return comfortClass;
    }

    public void setComfortClass(String comfortClass) {
        this.comfortClass = comfortClass;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
