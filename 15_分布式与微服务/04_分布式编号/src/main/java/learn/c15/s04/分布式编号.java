package learn.c15.s04;

// 15.04　两个独立进程都用节点 1 生成编号，同一毫秒内会发生什么？
// 在项目根目录运行 sh 脚本/运行.sh 15 04。对应断言在 分布式编号测试.java。

// 怎样把时间、节点号和同毫秒序号装进一个 long？
// 把 64 位整数画成四段。最高符号位保持 0。
// 接着 41 位留给相对毫秒，10 位留给节点，最后 12 位留给序号。
// 二进制左移 22 位等于给节点和序号让出低位。每段提前限制范围，按位或才不会互相覆盖。
//
// synchronized 只保护这一份生成器对象。
// 若两份生成器拿到相同节点号、时间和起始序号，就能造出相同 ID。部署要保证节点分配与重启策略。
// 对于浏览器，超过 Number 安全整数范围的编号应按字符串传递，精度损失会让两个本来不同的 ID
// 看起来相同。

public class 分布式编号 {
    // Java 的 long 有六十四位。本例最高位始终保持为零，剩下六十三位从高到低分给时间、节点、序列。
    // 时间使用四十一位，记录相对于自定起点的毫秒数。节点使用十位，可取零至一千零二十三。
    // 最后十二位是节点在同一毫秒内的序号，包含零，所以总共能用四千零九十六次。
    static class Generator {
        private final int node;
        private long last = -1;
        private int sequence;

        Generator(int node) {
            if (node < 0 || node >= 1024) throw new IllegalArgumentException("节点号超出范围");
            this.node = node;
        }

        // next 使用 synchronized，使同一个生成器上的检查时间和分配序号成为一次受保护的操作。
        // 不同实例各自拥有自己的锁。第二个编号示例创建两个独立对象，给它们相同节点号和相同时间。
        // 各发三次，集合去重后只有三个值。换成不同节点号才有六个值。
        // 进程重启后如果忘记上次发号状态，也可能遇到类似问题。
        synchronized long next(long millis) {
            if (millis < 0 || millis >= (1L << 41)) throw new IllegalArgumentException("时间超出范围");
            if (millis < last) throw new IllegalStateException("时钟回退");
            // 同一节点同一毫秒能使用序号 0 到 4095，共 4096 个。
            // 第 4097 个请求再重复用 0 就会撞号，因此这里直接拒绝。
            // 时间前进时序号可重置，时间回退时拒绝生成。还原时低 12 位与 4095 做按位与，右移 12
            // 位后再用 1023 取节点。
            if (millis == last) {
                if (sequence == 4095) throw new IllegalStateException("当前毫秒序号耗尽");
                sequence++;
            } else {
                last = millis;
                sequence = 0;
            }
            // 符号位保持为 0，时间、节点和序号分别占 41、10、12 位。
            return (millis << 22) | ((long) node << 12) | sequence;
        }
    }

    record Parts(long millis, int node, int sequence) {}

    // 再读 decode。取序号时只保留低十二位，掩码为 4095。
    // 取节点号时先右移十二位，再用 1023 保留十位。若只右移却忘记掩码，时间字段也会混进节点号。
    // 第一个编号示例把二进制按边界切开，适合核对这一步。
    static Parts decode(long id) {
        // 从最低位开始读，先移走不需要的位，再用掩码保留字段宽度。
        return new Parts(id >>> 22, (int) ((id >>> 12) & 1023L), (int) (id & 4095L));
    }

    public static void main(String[] args) {
        var first = new Generator(1);
        var second = new Generator(2);
        for (long id : new long[]{first.next(1), first.next(1), second.next(1), first.next(2)}) {
            System.out.printf("实验 ID=%d，拆分=%s%n", id, decode(id));
        }
        try {
            first.next(1);
        } catch (IllegalStateException expected) {
            System.out.println("实验 拒绝生成=" + expected.getMessage());
        }
    }

    // 自测　使用节点 1023，固定毫秒为三，生成两次。解码结果的时间和节点都应相同，序号分别为 0、1。
}
