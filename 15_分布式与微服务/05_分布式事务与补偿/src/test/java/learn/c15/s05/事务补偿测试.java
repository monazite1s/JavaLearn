package learn.c15.s05;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 事务补偿.java 的行为。检查批准与拒付两条路径，再统计重复释放的实际影响行数。
class 事务补偿测试 {
    @Test
    void successfulPaymentKeepsReservation() throws Exception {
        assertEquals(new 事务补偿.Outcome(true, true, 0), 事务补偿.order(true));
    }

    @Test
    void declinedPaymentReleasesReservationExactlyOnce() throws Exception {
        assertEquals(new 事务补偿.Outcome(false, false, 1), 事务补偿.order(false));
    }

    @Test
    void rollbackCannotCancelCommittedReservation() throws Exception {
        try (var stock = java.sql.DriverManager.getConnection("jdbc:h2:mem:")) {
            事务补偿.prepareStock(stock);
            事务补偿.reserve(stock);
            stock.rollback();
            assertTrue(事务补偿.held(stock));
            assertEquals(1, 事务补偿.release(stock));
            assertEquals(0, 事务补偿.release(stock));
            assertFalse(事务补偿.held(stock));
        }
    }
}
