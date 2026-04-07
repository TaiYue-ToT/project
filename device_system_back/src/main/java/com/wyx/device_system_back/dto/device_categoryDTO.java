package com.wyx.device_system_back.dto;
//设备分类提交对象
public class device_categoryDTO {
    private String category_name;
    private String description;

    public device_categoryDTO(){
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
}
