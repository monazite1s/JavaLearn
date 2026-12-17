package learn.c06.s02;

import java.lang.ref.WeakReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 弱引用回收.java 的行为。先检查清除后的读取结果和队列，再单独验证入队与取出。
class 弱引用回收测试 {
    @Test
    void example() throws Exception {
        assertEquals("ok", 弱引用回收.read(new WeakReference<>("ok")));
    }

    @Test
    void boundary() throws Exception {
        var ref = new WeakReference<>("ok");
        ref.clear();
        assertEquals("miss", 弱引用回收.read(ref));
    }

    @Test
    void clearingAndQueueingAreSeparateActions() {
        var queue = new java.lang.ref.ReferenceQueue<String>();
        String owner = new String("keep");
        var ref = new WeakReference<>(owner, queue);
        assertTrue(弱引用回收.clearAndCheck(ref, owner));
        assertNull(queue.poll());
        assertTrue(弱引用回收.notifyOnce(ref, queue));
        assertFalse(ref.enqueue());
        java.lang.ref.Reference.reachabilityFence(owner);
    }
}
