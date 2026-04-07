package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name="device_category")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@JsonInclude(JsonInclude.Include.NON_NULL) // 添加这个注解
public class device_category {

    @Id
    @Column(name="category_id")
    @GeneratedValue(strategy=IDENTITY)
    private Long category_id;

    @Column(name="category_name")
    private String category_name;

    @Column(name="description")
    private String description;

    public device_category(){}

    public Long getCategory_id() {
        return category_id != null ? category_id : 0L;
    }

    public void setCategory_id(long category_id) {
        this.category_id = category_id;
    }

    public String getCategory_name() {
        return category_name;
    }

    public void setCategory_name(String category_name) {
        this.category_name = category_name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @JsonIgnore
    @OneToMany(mappedBy = "deviceCategory",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private List<device>devices=new ArrayList<>();

    public List<device> getDevices() {
        return devices;
    }

    public void setDevices(List<device> devices){
        this.devices=devices;
    }
}
