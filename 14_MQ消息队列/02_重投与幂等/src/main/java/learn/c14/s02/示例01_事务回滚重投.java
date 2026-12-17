package learn.c14.s02;

import jakarta.jms.*;

// 14.02 / 01　根目录执行 sh 脚本/运行.sh 14 02 01。
// 对照主例 幂等入账.java，这次只看“事务回滚重投”。
/** 回滚的是发送事务还是消费事务？ */
public class 示例01_事务回滚重投 {
    public static void main(String[] args) throws Exception {
        // 先区分两个 rollback 发生的位置。在发送事务里撤销，消费者没有这条已提交的消息可读。
        // 撤销消费则让原消息重新取得投递机会。用消息编号与重投标志一起验证，避免把新发的一条误认为重投。

        // 发送事务回滚后，该消息没有进入队列。另一次先提交发送，再回滚接收，原消息可以重新投递，消息编号保持一致。
        var factory = 幂等入账.factory();
        factory.getRedeliveryPolicy().setInitialRedeliveryDelay(0);
        try (var connection = factory.createConnection();
             var session = connection.createSession(true, Session.SESSION_TRANSACTED);
             var producer = session.createProducer(session.createQueue("audit"));
             var consumer = session.createConsumer(session.createQueue("audit"))) {
            connection.start();
            producer.send(session.createTextMessage("撤销发送"));
            session.rollback();
            System.out.println("撤销发送后队列为空=" + (consumer.receive(150) == null));
            producer.send(session.createTextMessage("已提交"));
            session.commit();
            Message first = 幂等入账.next(consumer);
            session.rollback(); // 只撤销消费
            Message again = 幂等入账.next(consumer);
            System.out.println("消息编号相同=" + first.getJMSMessageID().equals(again.getJMSMessageID()));
            System.out.println("再次投递=" + again.getJMSRedelivered());
            session.commit();
        }
    }
}
