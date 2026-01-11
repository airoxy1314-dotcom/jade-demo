package main.java;

import java.time.LocalDateTime;

// 出价类
class Bid {
    private User bidder;    // 出价人
    private Double price;   // 出价金额
    private LocalDateTime time; // 出价时间

    // 构造方法
    public Bid(User bidder, Double price, LocalDateTime time) {
        this.bidder = bidder;
        this.price = price;
        this.time = time;
    }

    // getter方法（必须，否则无法获取属性）
    public User getBidder() {
        return bidder;
    }

    public Double getPrice() {
        return price;
    }

    public LocalDateTime getTime() {
        return time;
    }
}