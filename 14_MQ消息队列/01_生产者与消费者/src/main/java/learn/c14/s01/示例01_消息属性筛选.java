package learn.c14.s01;

import jakarta.jms.*;

// 14.01 / 01　根目录执行 sh 脚本/运行.sh 14 01 01。
// 对照主例 消息收发.java，这次只看“消息属性筛选”。
/** 如何让消费者只接收指定地区的订单？ */
public class 示例01_消息属性筛选 {
    public static void main(String[] args) throws Exception {
        // 对照消息属性和两个消费条件。消息正文中恰好出现 east 一词，不会自动给它生成名为 region
        // 的属性。

        // 消息上的 region 属性和正文分别设置。
        // 消费者通过选择器匹配 east 或 west，代理依据属性筛选，无需先读出订单正文再判断地区。
        try (var connection = 消息收发.factory().createConnection();
             var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             var sender = session.createProducer(session.createQueue("orders"));
             var east = session.createConsumer(session.createQueue("orders"), "region = 'east'");
             var west = session.createConsumer(session.createQueue("orders"), "region = 'west'")) {
            connection.start();
            for (String region : new String[]{"west", "east"}) {
                var message = session.createTextMessage("订单-" + region);
                message.setStringProperty("region", region); // 筛选器读取属性，不解析正文
                sender.send(message);
            }
            System.out.println("东区=" + 消息收发.receive(east, 3000));
            System.out.println("西区=" + 消息收发.receive(west, 3000));
        }
    }
}
