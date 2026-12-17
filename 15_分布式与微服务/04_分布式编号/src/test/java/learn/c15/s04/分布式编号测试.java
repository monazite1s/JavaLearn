package learn.c15.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 分布式编号.java 的行为。
// 检查各字段的边界与解码结果，再让时钟回退或序号耗尽，确认生成器明确拒绝。
class 分布式编号测试 {
    @Test
    void nodeAndSequenceOccupySeparateBits() {
        var g = new 分布式编号.Generator(1);
        assertEquals(4198400L, g.next(1));
        assertEquals(4198401L, g.next(1));
        assertEquals(4202496L, new 分布式编号.Generator(2).next(1));
    }

    @Test
    void rejectsClockRegressionAndOverflow() {
        var g = new 分布式编号.Generator(0);
        for (int i = 0; i < 4096; i++) assertEquals(i, g.next(0));
        assertThrows(IllegalStateException.class, () -> g.next(0));
        assertEquals(1L << 22, g.next(1));
        assertThrows(IllegalStateException.class, () -> g.next(0));
        assertThrows(IllegalArgumentException.class, () -> g.next(1L << 41));
        assertThrows(IllegalArgumentException.class, () -> new 分布式编号.Generator(1024));
    }

    @Test
    void decodesFieldBoundariesAndShowsNodeCollision() {
        var g = new 分布式编号.Generator(1023);
        long lastTime = (1L << 41) - 1;
        assertEquals(new 分布式编号.Parts(lastTime, 1023, 0), 分布式编号.decode(g.next(lastTime)));
        assertEquals(new 分布式编号.Parts(lastTime, 1023, 1), 分布式编号.decode(g.next(lastTime)));
        assertEquals(new 分布式编号.Generator(3).next(7), new 分布式编号.Generator(3).next(7));
    }
}
