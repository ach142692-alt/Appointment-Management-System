package com.example.entity;

import java.math.BigDecimal;

public class OrderserDetail {

    /**主键ID */
    private Integer id;
    /**服务ID */
    private Integer servicesId;
    /**服务数量 */
    private Integer num;
    /**订单ID */
    private Integer orderId;
    /**服务图片 */
    private String servicesImg;
    /**服务名称 */
    private String servicesName;
    /**服务单价 */
    private BigDecimal servicesPrice;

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

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getServicesImg() {
        return servicesImg;
    }

    public void setServicesImg(String servicesImg) {
        this.servicesImg = servicesImg;
    }

    public String getServicesName() {
        return servicesName;
    }

    public void setServicesName(String servicesName) {
        this.servicesName = servicesName;
    }

    public BigDecimal getServicesPrice() {
        return servicesPrice;
    }

    public void setServicesPrice(BigDecimal servicesPrice) {
        this.servicesPrice = servicesPrice;
    }
}
