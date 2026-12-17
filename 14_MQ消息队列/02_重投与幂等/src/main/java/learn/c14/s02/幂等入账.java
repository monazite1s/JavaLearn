package learn.c14.s02;

import jakarta.jms.*;
import java.lang.IllegalStateException;
import org.apache.activemq.ActiveMQConnectionFactory;
import java.util.UUID;
import java.sql.DriverManager;
import java.sql.SQLException;

// 14.02　数据库已经入账，消息还没有确认时失败，怎样让重投不多记一笔？
// 在项目根目录运行 sh 脚本/运行.sh 14 02。对应断言在 幂等入账测试.java。

// 数据库已经 commit，为什么消息还能回来？
// 把 db 和 session 分两栏画。db.commit 确认 H2 账本的修改，
// session.commit 确认当前 JMS 事务。
// 首次 session.commit 用于发送，下一笔 JMS 事务才负责消费。
// 两条资源没有共享一个本地事务，回滚 JMS 无法撤销已经提交的数据库变化。

// JMS 事务会话通过 commit 完成消费，通过 rollback 让代理有机会重新投递。
// 数据库连接拥有独立的事务边界。先提交业务，再确认消息，两个动作之间仍存在失败的可能。
// 幂等处理要求重复执行同一个业务事件不会重复产生业务结果。本例直接把业务事件编号作为入账记录主键。
/** 账本已经提交，消息确认前却失败，重投后会多入账一次吗？ */
public class 幂等入账 {
    static ActiveMQConnectionFactory factory() {
        // 每次实验一个独立代理。最后一个连接关闭时自动停止，不监听 TCP 端口。
        String name = "lesson-" + UUID.randomUUID();
        return new ActiveMQConnectionFactory("vm://" + name +
            "?broker.persistent=false&broker.useJmx=false&broker.useShutdownHook=false");
    }

    record Result(boolean redelivered, int total) {}

    // 正常路径。发送后先独立提交发送事务。
    // 消费者第一次收到消息时重投标志为 false，插入成功，合计变为 50。
    // 随后确认消费，最终结果为 Result[redelivered=false, total=50]。
    // 1. 事件编号是主键。只要编号保持稳定，数据库就能拒绝重复插入。
    static void setup(java.sql.Connection db) throws SQLException {
        try (var sql = db.createStatement()) {
            sql.execute("CREATE TABLE ledger (event_id VARCHAR(40) PRIMARY KEY, amount INT NOT NULL)");
        }
        db.setAutoCommit(false);
    }

    static boolean post(java.sql.Connection db, String id, int amount) throws SQLException {
        try (var insert = db.prepareStatement("INSERT INTO ledger VALUES (?, ?)")) {
            insert.setString(1, id);
            insert.setInt(2, amount);
            insert.executeUpdate();
            db.commit();
            return true;
        } catch (SQLException error) {
            db.rollback();
            // 本例只定义一个唯一约束。H2 的其他 SQL 错误不能当作重复成功。
            // 只有本例已知的唯一键冲突才进入回读核对。数据库不可用、SQL 拼写错误等不能被伪装成“早就处理过了”。
            if (!"23505".equals(error.getSQLState())) throw error;
        }

        // 模拟故障。新一轮重新建库，首次入账仍为 50。只回滚消息会话，再次收到同一事件时重投标志为 true。
        // H2 拒绝重复主键，程序回滚该次插入并核对原金额，发现内容一致，打印本次新增为 false。
        // 最终合计仍为 50。
        // 2. 相同编号还要比对业务内容，避免悄悄吞掉金额冲突。
        try (var find = db.prepareStatement("SELECT amount FROM ledger WHERE event_id = ?")) {
            find.setString(1, id);
            try (var row = find.executeQuery()) {
                if (!row.next() || row.getInt(1) != amount) {
                    throw new IllegalStateException("事件内容冲突 " + id);
                }
            }
        } finally {
            db.rollback(); // 结束只读核对事务
        }
        return false;
    }

    static int total(java.sql.Connection db) throws SQLException {
        try (var sql = db.createStatement();
             var rows = sql.executeQuery("SELECT COALESCE(SUM(amount), 0) FROM ledger")) {
            rows.next();
            return rows.getInt(1);
        }
    }

    static void credit(java.sql.Connection db, Message message) throws Exception {
        // JMSRedelivered 能帮助诊断一次投递经历，不能替代业务事件编号。
        // 即使生产者重新发送成一条全新的消息，只要它表达同一笔业务，仍要使用稳定的编号。
        // 这里用 H2 的 SQLState 23505 识别唯一性冲突，换数据库时应核实驱动和约束，
        // 不能吞掉所有 SQL 异常。
        String id = message.getStringProperty("eventId");
        boolean added = post(db, id, message.getIntProperty("amount"));
        System.out.println("  事件=" + id + " 重投=" + message.getJMSRedelivered()
            + " 本次新增=" + added + " 合计=" + total(db));
    }

    static Message next(MessageConsumer consumer) throws JMSException {
        Message message = consumer.receive(4000);
        if (message == null) throw new JMSException("等待投递超时");
        return message;
    }

    // 拒绝冲突。使用相同编号提交金额 80，原记录金额为 50。程序明确报告冲突并保留 50。
    // 测试还验证另一笔独立编号即便金额相同也可以入账。
    // 3. 分别控制数据库和消息事务，重现两次提交之间的故障。
    static Result run(boolean failBeforeAck) throws Exception {
        var source = factory();
        source.getRedeliveryPolicy().setInitialRedeliveryDelay(0);
        try (var db = DriverManager.getConnection("jdbc:h2:mem:");
             Connection connection = source.createConnection();
             Session session = connection.createSession(true, Session.SESSION_TRANSACTED);
             MessageProducer producer = session.createProducer(session.createQueue("credits"));
             MessageConsumer consumer = session.createConsumer(session.createQueue("credits"))) {
            setup(db);
            connection.start();
            Message event = session.createMessage();
            event.setStringProperty("eventId", "payment-7");
            event.setIntProperty("amount", 50);
            producer.send(event);
            session.commit(); // 先提交发送，下一笔 JMS 事务只负责消费

            // 让 payment-7 带着 50 到达。第一次插入账本成功，余额合计为 50。
            // 此刻模拟确认之前失败，JMS 回滚后再次投递。
            // 消费者再次插入，事件编号的主键约束挡住第二行，回滚失败写入后还要查旧金额。
            // 相同编号且金额相同才是安全的重复，同号不同金额必须暴露冲突。
            Message delivery = next(consumer);
            credit(db, delivery);
            if (failBeforeAck) {
                session.rollback(); // 只撤销消费，无法撤销 JDBC 已提交的入账
                delivery = next(consumer);
                credit(db, delivery);
            }
            session.commit();
            return new Result(delivery.getJMSRedelivered(), total(db));
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("实验1 正常消费");
        System.out.println(run(false));
        System.out.println("实验2 入账后回滚消息会话");
        System.out.println(run(true));
        System.out.println("实验3 同一编号出现不同金额");
        try (var db = DriverManager.getConnection("jdbc:h2:mem:")) {
            setup(db);
            post(db, "payment-7", 50);
            try {
                post(db, "payment-7", 80);
            } catch (IllegalStateException conflict) {
                System.out.println("  " + conflict.getMessage() + " 保留金额=" + total(db));
            }
        }
    }

    // 重投标志适合诊断，不能替代稳定的业务编号。两次独立发送也可能包含同一个事件。
    // 这里只处理 H2 特定的唯一约束错误，其他错误继续抛出。
    // 非持久代理和内存数据库只能演示进程内行为，没有验证断电恢复、跨服务事务或外部调用去重。
    // 自测　给同一事件连续调用 post 三次。可先记录每次返回值。
    // 验收时依次得到 true、false、false，合计只增加 50。
}
