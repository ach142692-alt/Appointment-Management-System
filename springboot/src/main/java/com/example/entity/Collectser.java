package com.example.entity;

import java.math.BigDecimal;

public class Collectser {

    /**ID */
    private Integer id;
    /**服务ID */
    private Integer servicesId;
    private String servicesName;
    private String servicesImg;
    private BigDecimal servicesPrice;
    /**用户ID */
    private Integer userId;
    private String userName;
    /**收藏时间 */
    private String time;

    public BigDecimal getServicesPrice() {
        return servicesPrice;
    }

    public void setServicesPrice(BigDecimal servicesPrice) {
        this.servicesPrice = servicesPrice;
    }

    public String getServicesName() {
        return servicesName;
    }

    public String getServicesImg() {
        return servicesImg;
    }

    public void setServicesImg(String servicesImg) {
        this.servicesImg = servicesImg;
    }

    public void setServicesName(String servicesName) {
        this.servicesName = servicesName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getServicesId() {
        return servicesId;
    }

    public void setServicesId(Integer servicesId) {
        this.servicesId = servicesId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}

