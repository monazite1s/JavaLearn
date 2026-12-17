package learn.c14.s01;

import jakarta.jms.*;

// 14.01 / 02　根目录执行 sh 脚本/运行.sh 14 01 02。
// 对照主例 消息收发.java，这次只看“主题订阅”。
/** 同一条通知能让两个订阅者都收到吗？ */
public class 示例02_主题订阅 {
    public static void main(String[] args) throws Exception {
        // 先建立订阅，再发布消息。队列竞争与多个独立主题订阅的区别，要看每个订阅收到几次，不能只统计总发送次数。

        // 两个消费者在发送前各自建立一个主题订阅，所以两边都能收到今日上新。
        // 若是同一队列的竞争消费者，一次正常投递只交给其中一方。
        try (var connection = 消息收发.factory().createConnection();
             var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
            Topic news = session.createTopic("news");
            // 先建立两个非持久订阅，再发布一次。
            try (var first = session.createConsumer(news);
                 var second = session.createConsumer(news);
                 var publisher = session.createProducer(news)) {
                connection.start();
                publisher.send(session.createTextMessage("今日上新"));
                System.out.println("订阅一=" + 消息收发.receive(first, 3000));
                System.out.println("订阅二=" + 消息收发.receive(second, 3000));
            }
        }
    }
}
