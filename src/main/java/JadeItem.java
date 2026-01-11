package main.java;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 玉器拍品类
public class JadeItem {
    private Integer id;             // 拍品ID
    private String name;            // 拍品名称
    private Double currentPrice;    // 当前价格（起拍价）
    private List<Bid> bidHistory = new ArrayList<>(); // 出价记录（初始化避免空指针）

    // 构造方法
    public JadeItem(Integer id, String name, Double currentPrice) {
        this.id = id;
        this.name = name;
        this.currentPrice = currentPrice;
    }

    // 核心方法：找到最高出价记录
    public Bid getHighestBidder() {
        // 1. 处理空列表：直接返回null，避免空指针（健壮性）
        if (bidHistory == null || bidHistory.isEmpty()) {
            return null;
        }

        // 2. 方式1：传统for循环（新手友好）
        Bid highestBid = bidHistory.get(0); // 初始化最高出价为第一条
        for (Bid bid : bidHistory) {
            // 注意：要处理price为null的情况（避免NPE）
            if (bid.getPrice() != null && bid.getPrice() > highestBid.getPrice()) {
                highestBid = bid;
            }
        }
        return highestBid;

        // 2. 方式2：Java 8 Stream（简洁，毕设加分）
        /*
        return bidHistory.stream()
                .filter(bid -> bid.getPrice() != null) // 过滤价格为空的无效出价
                .max((b1, b2) -> b1.getPrice().compareTo(b2.getPrice())) // 按价格找最大值
                .orElse(null); // 无元素时返回null
        */
    }
    // 给JadeItem类新增placeBid方法
    // 加价幅度（可封装为常量，便于维护）
    private static final double MIN_INCREMENT = 100.0;

    /**
     * 用户出价方法
     * @param user 出价人
     * @param offerPrice 出价金额
     * @throws BidException 出价无效时抛出
     */
    public synchronized void placeBid(User user, Double offerPrice) throws BidException {
        // 1. 前置校验：价格不能为空
        if (offerPrice == null) {
            throw new BidException("出价金额不能为空！");
        }

        // 2. 获取当前最高价（处理无出价的情况：用起拍价作为基准）
        Double currentHighestPrice = this.currentPrice; // 初始为起拍价
        Bid highestBid = getHighestBidder();
        if (highestBid != null && highestBid.getPrice() != null) {
            currentHighestPrice = highestBid.getPrice();
        }

        // 3. 校验出价是否≥当前最高价+最小加价幅度
        if (offerPrice < (currentHighestPrice + MIN_INCREMENT)) {
            throw new BidException(
                    String.format("出价过低！当前最高价%.2f，最小加价幅度%.2f，最低需出价%.2f",
                            currentHighestPrice, MIN_INCREMENT, currentHighestPrice + MIN_INCREMENT)
            );
        }

        // 4. 校验通过：更新当前价格+添加出价记录
        this.currentPrice = offerPrice; // 更新当前价格为最新出价
        this.bidHistory.add(new Bid(user, offerPrice, LocalDateTime.now()));
        System.out.println("出价成功！用户" + user.getUsername() + "出价" + offerPrice + "元");
    }
    // 辅助方法：添加出价记录（供测试用）
    public void addBid(Bid bid) {
        this.bidHistory.add(bid);
    }

    // getter/setter（简化，仅保留必要的）
    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public static void main(String[] args) {
        // 1. 初始化拍品（核心：synchronized修饰placeBid方法）
        JadeItem jade = new JadeItem(1, "和田玉摆件", 1000.0);

        // 2. 批量定义测试数据：模拟多用户同时出价（重点：多个用户出价相同金额）
        // 格式：{用户名称, 出价金额, 场景描述} → 先存字符串，避免提前创建User对象
        Object[][] testData = {
                {"买家A", 1100.0, "买家A出价1100元（首次出价，符合要求）"},
                {"买家B", 1100.0, "买家B出价1100元（和A同时出价，应失败）"},
                {"买家C", 1200.0, "买家C出价1200元（在1100基础上加价，应成功）"},
                {"买家D", 1200.0, "买家D出价1200元（和C同时出价，应失败）"},
                {"买家E", 1300.0, "买家E出价1300元（在1200基础上加价，应成功）"}
        };

        // 3. 循环创建线程，模拟多用户同时出价
        for (Object[] data : testData) {
            String userName = (String) data[0];    // 用户名
            Double price = (Double) data[1];       // 出价金额
            String desc = (String) data[2];        // 场景描述

            // 创建线程：每个用户的出价操作在独立线程中执行
            Thread bidThread = new Thread(() -> {
                User user = new User(userName); // 在线程内创建User对象
                System.out.println("\n===== " + desc + " =====");
                try {
                    // 调用加了synchronized的placeBid方法
                    jade.placeBid(user, price);
                    System.out.println( Thread.currentThread().getName() + " → "
                            + user.getUsername() + " 出价" + price + "元成功！当前最高价：" + jade.getCurrentPrice() + "元");
                } catch (BidException e) {
                    System.out.println(  Thread.currentThread().getName() + " → "
                            + user.getUsername() + " 出价失败：" + e.getMessage());
                }
            }, "出价线程-" + userName); // 给线程命名，便于识别

            // 启动线程（模拟“同时出价”）
            bidThread.start();

        }

        // 等待所有线程执行完毕，再输出最终结果
        try {
            Thread.sleep(1000); // 等待1秒，确保所有线程执行完成
            System.out.println("\n===== 所有出价完成，最终状态 =====");
            Bid highestBid = jade.getHighestBidder();
            if (highestBid != null) {
                System.out.println("最终最高出价：" + highestBid.getPrice() + "元，出价人：" + highestBid.getBidder().getUsername());
            } else {
                System.out.println("暂无有效出价");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
