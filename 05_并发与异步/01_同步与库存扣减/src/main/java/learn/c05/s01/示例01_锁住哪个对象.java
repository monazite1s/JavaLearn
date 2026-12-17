package learn.c05.s01;

import java.util.*;
import java.util.concurrent.*;

// 05.01 / 01　根目录执行 sh 脚本/运行.sh 05 01 01。
// 对照主例 库存扣减.java，这次只看“锁住哪个对象”。
/** 两个对象的实例锁相同吗？ */
public class 示例01_锁住哪个对象 {
    public static void main(String[] args) throws Exception {
        // 持有左对象的锁时，当前线程还可以进入同一对象的同步方法。锁可以重入。
        // 另一个对象有自己的锁，右边依然是 false。
        库存扣减 left = new 库存扣减();
        库存扣减 right = new 库存扣减();
        // left 和 right 即使字段值完全相同，也有各自的监视器。锁比较的是对象身份。
        // 同一线程再次调用 left.buy 可以重入自己已经持有的锁。
        synchronized (left) {
            System.out.println("持有左锁 " + Thread.holdsLock(left));
            System.out.println("持有右锁 " + Thread.holdsLock(right));
            // 同一线程可以再次进入同一个对象的同步方法。
            System.out.println("重入购买 " + left.buy());
        }
        System.out.println("离开后持有左锁 " + Thread.holdsLock(left));
    }
}
