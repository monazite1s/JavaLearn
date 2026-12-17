package learn.c14.s01;

import jakarta.jms.*;
import org.apache.activemq.ActiveMQConnectionFactory;
import java.util.UUID;

// 14.01　发到订单队列的消息会被退货队列的消费者收到吗？
// 在项目根目录运行 sh 脚本/运行.sh 14 01。对应断言在 消息收发测试.java。

// 两个程序都说发过和收过，为什么还可能对不上？
// 连接工厂决定连接哪个代理，Connection 建立通道，Session 管理发送和接收的会话状态，
// Destination 表示目的地。先看双方是否连到同一代理、同一目的地，再看是否调用 start
// 允许接收。这里工厂给内嵌代理取独立名字，分开新建两份工厂可能连到两个不同实验。
//
// 同名 Queue 上的消费者竞争任务。正常的一次投递只交给其中一位，但确认之前失败仍可能重投。
// Topic 则按订阅分发，每份符合条件的订阅各有机会接收。非持久订阅还要关心订阅建立的时刻。
// 实验里的 region 是供选择器检查的消息属性，不需要先解析正文。

// Connection 负责与代理通信，Session 提供创建消息、目的地和收发端的上下文。
// 消息投递要通过 connection.start() 启动。
// 使用同步接收时，receive 的正数参数是最大等待毫秒数。
// 返回 null 意味着本次等待没有拿到消息，原因可能是没有发送、目的地不匹配或者投递尚未开始。
/** 生产者已经发送订单，消费者却收到 null，应该先检查什么？ */
public class 消息收发 {
    static ActiveMQConnectionFactory factory() {
        // 每次实验一个独立代理。最后一个连接关闭时自动停止，不监听 TCP 端口。
        String name = "lesson-" + UUID.randomUUID();
        return new ActiveMQConnectionFactory("vm://" + name +
            "?broker.persistent=false&broker.useJmx=false&broker.useShutdownHook=false");
    }

    // receive(正数) 在时限内没有收到合适消息就返回 null，无法证明从来没有发送过。
    // receive(0) 会无限等，想立即尝试用 receiveNoWait。
    // 非事务会话的同步自动确认与 receive 成功返回有关，不会等你之后的数据库逻辑全部成功，
    // 所以可靠消费还要单独设计。
    // 建立基线。发送「订单 A」，收到完全相同的文字。再发送长度为零的字符串，输出 []，说明拿到了消息。
    // 传入 null 时案例刻意跳过发送，等待结束才得到 null。
    // 1. 同步接收必须设时限。先判断是否拿到消息，再取正文。
    static String receive(MessageConsumer consumer, long timeout) throws JMSException {
        if (timeout <= 0) throw new IllegalArgumentException("必须限制等待时间");
        Message message = consumer.receive(timeout);
        return message == null ? null : message.getBody(String.class);
    }

    static String exchange(String input) throws JMSException {
        try (Connection connection = factory().createConnection();
             Session sender = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             Session reader = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             MessageProducer producer = sender.createProducer(sender.createQueue("orders"));
             MessageConsumer consumer = reader.createConsumer(reader.createQueue("orders"))) {
            connection.start();
            if (input != null) producer.send(sender.createTextMessage(input));
            return receive(consumer, input == null ? 150 : 3000);
        }
    }

    // 排查路由。订单 B 只发给 orders。消费者先到 returns 等待 150 毫秒，结果为空。
    // 随后到 orders 读取，仍能拿到订单 B。错误目的地上的等待没有消耗正确队列的内容。
    // 2. 在同一连接上对照两个目的地，排除不同代理的影响。
    record Route(String wrongQueue, String correctQueue, String afterAck) {}

    static Route route(String body) throws JMSException {
        try (Connection connection = factory().createConnection();
             Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             MessageProducer sender = session.createProducer(session.createQueue("orders"));
             MessageConsumer wrong = session.createConsumer(session.createQueue("returns"));
             MessageConsumer right = session.createConsumer(session.createQueue("orders"))) {
            connection.start();
            sender.send(session.createTextMessage(body));
            String missed = receive(wrong, 150);
            String matched = receive(right, 3000);

            // 核对确认。本例使用同步自动确认。成功返回消息时，代理已经可以把这次消费当作完成。
            // 没有新消息进入时，再次读取超时返回 null。下一节将把确认推迟到业务写入之后。
            // 3. 同步 receive 已自动确认，后面的业务代码无法撤销此确认。
            return new Route(missed, matched, receive(right, 150));
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("实验1 正常收发=" + exchange("订单 A"));
        System.out.println("  空正文=[" + exchange("") + "] 没有发送=" + exchange(null));
        Route result = route("订单 B");
        System.out.println("实验2 退货队列=" + result.wrongQueue() + " 订单队列=" + result.correctQueue());
        System.out.println("实验3 确认后再取=" + result.afterAck());
    }

    // JMS 的 receive(0) 会无限等待，不能把 0 当成立即返回。
    // 需要立即检查时使用 receiveNoWait。
    // 多次调用 factory 会生成不同的代理名，即使队列同名也不会互通。
    // 进程内代理关闭后数据消失，不能据此判断重启后的持久化行为。
    // 自测　给退货队列单独发送「退货 C」。可先在同一个会话内创建第二个生产者。
    // 验收时两个消费者分别拿到退货 C 和订单 B。
}
