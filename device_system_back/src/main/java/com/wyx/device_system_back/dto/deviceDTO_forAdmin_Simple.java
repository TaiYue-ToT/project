package com.wyx.device_system_back.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class deviceDTO_forAdmin_Simple {
    private String device_id;
    private String device_name;
    private long category_id;
    private long manufacturer_id;
    private String model;
    private String specification;
    private String status;
    private String location;
    private LocalDate purchase_date;
    private long warranty_period;
    private LocalDate created_time;
    private LocalDate updated_time;
    private BigDecimal price;
    public String getDevice_name() {
        return device_name;
    }

    public void setDevice_name(String device_name) {
        this.device_name = device_name;
    }

    public long getCategory_id() {
        return category_id;
    }

    public void setCategory_id(long category_id) {
        this.category_id = category_id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSpecification() {
        return specification;
    }

    public void setSpecification(String specification) {
        this.specification = specification;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public long getManufacturer_id() {
        return manufacturer_id;
    }

    public void setManufacturer_id(long manufacturer_id) {
        this.manufacturer_id = manufacturer_id;
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public LocalDate getPurchase_date() {
        return purchase_date;
    }

    public void setPurchase_date(LocalDate purchase_date) {
        this.purchase_date = purchase_date;
    }

    public long getWarranty_period() {
        return warranty_period;
    }

    public void setWarranty_period(long warranty_period) {
        this.warranty_period = warranty_period;
    }

    public LocalDate getCreated_time() {
        return created_time;
    }

    public void setCreated_time(LocalDate created_time) {
        this.created_time = created_time;
    }

    public LocalDate getUpdated_time() {
        return updated_time;
    }

    public void setUpdated_time(LocalDate updated_time) {
        this.updated_time = updated_time;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
