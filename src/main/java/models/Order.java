package models;

import java.util.List;

public class Order {
    private String firstName;
    private String lastName;
    private String address;
    private String metroStation;
    private String phone;
    private int rentTime;
    private String deliveryDate;
    private String comment;
    private List<String> color;

    public Order(List<String> color) {
        this.firstName = "Иван";
        this.lastName = "Иванов";
        this.address = "ул. Ленина, д. 1";
        this.metroStation = "1";
        this.phone = "+79811945069";
        this.rentTime = 2;
        this.deliveryDate = "2026-08-30";
        this.comment = "Позвонить за час";
        this.color = color;
    }


    public List<String> getColor() {
        return color;
    }

    public void setColor(List<String> color) {
        this.color = color;

    }
}