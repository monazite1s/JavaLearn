package learn.c05.s00;

import java.util.concurrent.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 线程等待.java 的行为。比较线程对象的身份，再确认短暂等待结束时工作线程仍可存活。
class 线程等待测试 {
    @Test
    void example() throws Exception {
        assertEquals("a", 线程等待.run(" a "));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("", 线程等待.run("   "));
    }

    @Test
    void startChangesExecutor() throws Exception {
        assertSame(Thread.currentThread(), 线程等待.executor(false));
        assertNotSame(Thread.currentThread(), 线程等待.executor(true));
    }

    @Test
    void timedJoinDoesNotCancel() throws Exception {
        assertTrue(线程等待.stillRunning());
    }
}
