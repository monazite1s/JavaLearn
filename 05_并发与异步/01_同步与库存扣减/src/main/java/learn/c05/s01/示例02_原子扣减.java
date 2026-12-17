package learn.c05.s01;

import java.util.*;
import java.util.concurrent.*;

// 05.01 / 02　根目录执行 sh 脚本/运行.sh 05 01 02。
// 对照主例 库存扣减.java，这次只看“原子扣减”。
/** 只有一个库存数字时能否用条件更新？ */
public class 示例02_原子扣减 {
    public static void main(String[] args) throws Exception {
        // compareAndSet 验证当前值与快照一致才更新，第一人成功将值减一使剩余为 0，
        // 第二人因当前值已变与快照不符验证失败返回 false。
        var stock = new java.util.concurrent.atomic.AtomicInteger(1);
        int snapshot = stock.get();
        // 模拟两人持有同一份快照，写入前同时验证预期值。
        boolean a = stock.compareAndSet(snapshot, snapshot - 1);
        // 第二次用的仍是快照 1。compareAndSet(1, 0) 在一个原子步骤内检查与替换。
        // 实际值已经是 0，所以返回 false。若是一般数量扣减，失败后要重读最新值、重新判断是否还有库存，
        // 不能只改预期值盲目重试。
        boolean b = stock.compareAndSet(snapshot, snapshot - 1);
        System.out.println("第一人 " + a + " 第二人 " + b);
        System.out.println("剩余 " + stock.get());
    }
}
