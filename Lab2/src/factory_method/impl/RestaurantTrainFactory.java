package factory_method.impl;

import factory_method.TrainComposition;
import factory_method.TrainCar;

public class RestaurantTrainFactory extends TrainComposition{
    private String menuVersion; // версия меню
    private int staffCount; // количество персонала
    private String workingHours; // часы работы

    @Override
    public TrainCar createCar() {
        return new RestaurantCar();
    }

    // открыть ресторан
    public void openRestaurant() {
        System.out.println("Вагон-ресторан открыт. Версия меню: " + menuVersion);
    }

    // вывести меню
    public void printMenu() {
        System.out.println("Меню доступно с " + workingHours + ". Персонал: " + staffCount + " чел.");
    }

    // закрыть ресторан
    public void closeRestaurant() {
        System.out.println("Вагон-ресторан закрыт на санитарный час.");
    }

    public String getMenuVersion() {
        return menuVersion;
    }

    public void setMenuVersion(String menuVersion) {
        this.menuVersion = menuVersion;
    }

    public int getStaffCount() {
        return staffCount;
    }

    public void setStaffCount(int staffCount) {
        this.staffCount = staffCount;
    }

    public String getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(String workingHours) {
        this.workingHours = workingHours;
    }
}
