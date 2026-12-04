package factory_method;

import factory_method.impl.DefaultTrainComposition;
import factory_method.impl.PassengerTrainFactory;
import factory_method.impl.RestaurantTrainFactory;

import factory_method.impl.FreightCar;
import factory_method.impl.PassengerCar;
import factory_method.impl.RestaurantCar;

public class LocalMain {
    public static void main(String[] args) {
        // паттерн
        // грузовой поезд
        TrainComposition defaultTrain = new DefaultTrainComposition();
        defaultTrain.setTrainNumber("ГР-101");
        defaultTrain.setRoute("Москва — Санкт-Петербург");
        defaultTrain.planJourney();

        System.out.println();

        // пассажирский поезд
        TrainComposition passengerTrain = new PassengerTrainFactory();
        passengerTrain.setTrainNumber("ПС-202");
        passengerTrain.setRoute("Москва — Казань");
        passengerTrain.planJourney();

        System.out.println();

        // поезд с вагонами-ресторанами
        TrainComposition restaurantTrain = new RestaurantTrainFactory();
        restaurantTrain.setTrainNumber("РС-303");
        restaurantTrain.setRoute("Санкт-Петербург — Сочи");
        restaurantTrain.planJourney();

        System.out.println();


        // демонстрация методов вагонов
        System.out.println("Демонстрация методов грузового вагона:");
        FreightCar freightCar = new FreightCar();
        freightCar.loadCargo(50.0, "уголь");
        freightCar.loadCargo(20.0, "зерно");
        System.out.println("Есть перегруз? " + freightCar.checkOverload());
        freightCar.unloadCargo();
        System.out.println();

        System.out.println("Демонстрация методов пассажирского вагона:");
        PassengerCar passengerCar = new PassengerCar();
        passengerCar.boardPassenger();
        passengerCar.announceStop("Казань");
        System.out.println("Выручка от 10 билетов: " + passengerCar.calculateRevenue(10) + " руб.");
        System.out.println();

        System.out.println("Демонстрация методов вагона-ресторана:");
        RestaurantCar restaurantCar = new RestaurantCar();
        restaurantCar.serveClient();
        restaurantCar.cookDish("борщ");
        System.out.println("Счёт за 3 блюда: " + restaurantCar.calculateBill(3) + " руб.");
        System.out.println();

        // геттеры сеттеры
        System.out.println("Демонстрация геттеров/сеттеров:");
        System.out.println("Номер поезда: " + defaultTrain.getTrainNumber());
        System.out.println("Маршрут: " + defaultTrain.getRoute());
        System.out.println("Информация: " + defaultTrain.getTrainInfo());
        System.out.println();

        System.out.println("Изменяем маршрут грузового поезда...");
        defaultTrain.setRoute("Москва — Владивосток");
        System.out.println("Новый маршрут: " + defaultTrain.getRoute());

        System.out.println();

        // фабрики
        System.out.println("Демонстрация методов фабрик:");

        DefaultTrainComposition cargoFactory = new DefaultTrainComposition();
        cargoFactory.setTrainNumber("ГР-500");
        cargoFactory.setCargoDestination("Склад №5");
        cargoFactory.setTotalCargoWeight(120.0);
        cargoFactory.assignDriver("Иванов И.И.");
        cargoFactory.printManifest();
        System.out.println("Расход топлива: " + cargoFactory.calculateFuel() + " л");
        System.out.println();

        PassengerTrainFactory passengerFactory = new PassengerTrainFactory();
        passengerFactory.setTrainNumber("ПС-777");
        passengerFactory.setDepartureStation("Казанский вокзал");
        passengerFactory.setTicketPrice(2500.0);
        passengerFactory.announceBoarding();
        passengerFactory.boardPassengers(30);
        System.out.println("Общая выручка: " + passengerFactory.calculateTotalRevenue() + " руб.");
        System.out.println();

        RestaurantTrainFactory restaurantFactory = new RestaurantTrainFactory();
        restaurantFactory.setTrainNumber("РС-888");
        restaurantFactory.setMenuVersion("Летнее 2026");
        restaurantFactory.setStaffCount(5);
        restaurantFactory.setWorkingHours("08:00 до 22:00");
        restaurantFactory.openRestaurant();
        restaurantFactory.printMenu();
        restaurantFactory.closeRestaurant();
        System.out.println();
    }
}
