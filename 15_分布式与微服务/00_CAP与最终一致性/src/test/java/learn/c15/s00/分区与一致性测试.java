package learn.c15.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static learn.c15.s00.分区与一致性.ReadPolicy.*;

// 对照 分区与一致性.java 的行为。区分缺少结果与明确的零库存，再确认迟到的旧快照无法覆盖新版本。
class 分区与一致性测试 {
    @Test
    void staleReadOrUnavailableDuringPartition() {
        var pair = new 分区与一致性.Replicas();
        pair.write(9);
        assertTrue(pair.readB(REQUIRE_FRESH, false).isEmpty());
        assertEquals(10, pair.readB(ALLOW_STALE, false).getAsInt());
        assertEquals(9, pair.readB(REQUIRE_FRESH, true).getAsInt());
    }

    @Test
    void oldDeliveryCannotRevertANewerSnapshot() {
        var pair = new 分区与一致性.Replicas();
        var delayed = pair.write(9);
        pair.deliver(pair.write(8));
        pair.deliver(delayed);
        assertEquals(8, pair.readB(ALLOW_STALE, false).getAsInt());
    }

    @Test
    void zeroStockIsDifferentFromUnavailable() {
        var pair = new 分区与一致性.Replicas();
        pair.write(0);
        assertTrue(pair.readB(REQUIRE_FRESH, false).isEmpty());
        assertEquals(0, pair.readB(REQUIRE_FRESH, true).getAsInt());
        assertEquals(0, pair.readB(ALLOW_STALE, false).getAsInt());
    }
}
