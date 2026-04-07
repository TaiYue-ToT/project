package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name="device")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class device {
    @Id
    @Column(name="device_id")
    private String device_id;

    @Column(name="device_name")
    private String device_name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private device_category deviceCategory;

    @Column(name="model")
    private String model;

    @Column(name = "specification")
    private String specification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id")
    private manufacturer Manufacturer;

    @Column(name = "purchase_date")
    private LocalDate purchase_date;

    @Column(name = "price")
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private EquipmentStatus status=EquipmentStatus.IN_STOCK;

    @Column(name = "location")
    private String location;

    @Column(name = "warranty_period")
    private long warranty_period;

    @Column(name = "created_time")
    private LocalDate created_time;

    @Column(name = "updated_time")
    private LocalDate updated_time;

    public device() {
        this.status = EquipmentStatus.IN_STOCK;
        this.created_time = LocalDate.now();
        this.updated_time = LocalDate.now();
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public String getDevice_name() {
        return device_name;
    }

    public void setDevice_name(String device_name) {
        this.device_name = device_name;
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

    public LocalDate getPurchase_date() {
        return purchase_date;
    }

    public void setPurchase_date(LocalDate purchase_date) {
        this.purchase_date = purchase_date;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public device_category getDeviceCategory() {
        return deviceCategory;
    }

    public void setDeviceCategory(device_category deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    public manufacturer getManufacturer() {
        return Manufacturer;
    }

    public void setManufacturer(manufacturer manufacturer) {
        Manufacturer = manufacturer;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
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

    public void setCreated_time(LocalDate create_time) {
        this.created_time = created_time;
    }

    public LocalDate getUpdated_time() {
        return updated_time;
    }

    public void setUpdated_time(LocalDate updated_time) {
        this.updated_time = updated_time;
    }
    @OneToMany(mappedBy = "deviceId", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<BorrowRecord> borrowRecords;

    public List<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }

    public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
        this.borrowRecords = borrowRecords;
    }
}
