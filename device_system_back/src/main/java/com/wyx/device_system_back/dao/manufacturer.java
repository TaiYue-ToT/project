package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name="manufacturer")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class manufacturer {
    @Id
    @Column(name="manufacturer_id")
    @GeneratedValue(strategy = IDENTITY)
    private Long manufacturer_id;

    @Column(name="manufacturer_name")
    private String manufacturer_name;

    @Column(name="contact_person")
    private String contact_person;

    @Column(name="contact_phone")
    private String contact_phone;

    @Column(name="address")
    private String address;

    public manufacturer(){}

    public Long getManufacturer_id() {
        return manufacturer_id;
    }

   public void setManufacturer_id(Long manufacturer_id) {
       this.manufacturer_id = manufacturer_id;
    }

    public String getManufacturer_name() {
        return manufacturer_name;
    }

    public void setManufacturer_name(String manufacturer_name) {
        this.manufacturer_name = manufacturer_name;
    }


    public String getContact_phone() {
        return contact_phone;
    }

    public void setContact_phone(String contact_phone) {
        this.contact_phone = contact_phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContact_person() {
        return contact_person;
    }

    public void setContact_person(String contact_person) {
        this.contact_person = contact_person;
    }

    @JsonIgnore
    @OneToMany(mappedBy = "Manufacturer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<device> devices = new ArrayList<>();

    public List<device> getDevices() {
        return devices;
    }

    public void setDevices(List<device> devices){
        this.devices=devices;
    }
}
