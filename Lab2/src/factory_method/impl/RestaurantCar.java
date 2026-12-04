package factory_method.impl;

import factory_method.TrainCar;

public class RestaurantCar implements TrainCar {
    private int seatCount; // кол-во мест
    private String cuisineType; // тип кухни - европейская, русская и тд
    private double averageCheck; // средний чек

    public RestaurantCar() {
        this.seatCount = 30;
        this.cuisineType = "европейская";
        this.averageCheck = 800.0;
    }

    @Override
    public void transport() {
        System.out.println("Вагон-ресторан (" + cuisineType + " кухня) обслуживает пассажиров. Средний чек: " + averageCheck + " руб.");
    }

    @Override
    public String getCarName() {
        return this.getClass().getSimpleName();
    }

    // обслужить клиента
    public void serveClient() {
        if (seatCount > 0) {
            seatCount--;
            System.out.println("Клиент обслужен. Свободных мест осталось: " + seatCount);
        }
        else System.out.println("Все места в ресторане заняты!");
    }

    // приготовить блюдо
    public void cookDish(String dishName) {
        System.out.println("Приготовлено блюдо: " + dishName + " (" + cuisineType + " кухня)");
    }

    // рассчитать счёт
    public double calculateBill(int dishesOrdered) {
        return dishesOrdered * averageCheck;
    }


    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    public double getAverageCheck() {
        return averageCheck;
    }

    public void setAverageCheck(double averageCheck) {
        this.averageCheck = averageCheck;
    }
}
