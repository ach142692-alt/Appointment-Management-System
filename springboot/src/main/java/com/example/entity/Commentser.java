package com.example.entity;

public class Commentser {

    /** 主键ID */
    private Integer id;
    /** 评分 */
    private Double score;
    /** 评价内容 */
    private String content;
    /** 评价人 */
    private Integer userId;
    private String userName;
    private String userAvatar;
    /** 时间 */
    private String time;
    /** 服务订单ID */
    private Integer orderId;
    private String orderNo;
    /** 服务ID */
    private Integer servicesId;
    private String servicesName;
    private String servicesImg;

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getServicesId() {
        return servicesId;
    }

    public void setServicesId(Integer servicesId) {
        this.servicesId = servicesId;
    }

    public String getServicesName() {
        return servicesName;
    }

    public void setServicesName(String servicesName) {
        this.servicesName = servicesName;
    }

    public String getServicesImg() {
        return servicesImg;
    }

    public void setServicesImg(String servicesImg) {
        this.servicesImg = servicesImg;
    }
}