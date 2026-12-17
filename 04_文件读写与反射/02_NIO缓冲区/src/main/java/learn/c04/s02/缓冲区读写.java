package learn.c04.s02;

import java.nio.*;

// 04.02　写入 42 之后 position 为 4，为什么还要调用 flip 才能从头读？
// 在项目根目录运行 sh 脚本/运行.sh 04 02。对应断言在 缓冲区读写测试.java。

// flip、clear 和 compact 究竟改了什么？
// 一个 ByteBuffer 同时保存存储区和游标。
// capacity 是总容量，limit 是第一个不允许读写的位置，position
// 是下次相对读写的位置。remaining 等于 limit 减 position。
// ByteBuffer 里的单位是字节，一次 putInt 会推进四格。
//
// clear 同样让上限回到容量，却把位置归零，下一次写会盖掉残片。它不会负责把旧内存擦成零。
// 另一个独立问题是多字节整数的字节序，默认大端把高位放在前面。
// 协议两端约定不同，即便长度正确，数字也会读错。

// ByteBuffer 是一段带有读写位置的字节空间。
// capacity 是容量，limit 是当前不可越过的上界，position 是下一次相对读写的起点。
// 三者始终满足 0 ≤ position ≤ limit ≤ capacity，
// remaining 等于 limit 减去 position。
public class 缓冲区读写 {
    // 写完忘记 flip，接下来可能读到尚未写入的尾部。读完一部分就 clear，会丢掉未读数据的边界。
    // 先问自己下轮是否需要旧内容，保留部分内容用 compact，准备从头覆盖才用 clear。
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_读写边界.main(args);
        示例02_字节序与下溢.main(args);
        // 写入六字节后，position=6、limit=8。
        // flip 把刚才写到的地方设为新上限，再回到开头，得到 0 和 6。
        // 读完第一条 int 剩下两个字节，若立刻再读四个会下溢。
        // compact 把这两个字节移到前面，位置改成 2，上限恢复为 8，允许接着补齐。
        示例03_保留未读字节.main(args);
    }

    // 同一个缓冲区可以先写再读，使用者负责切换。写入时 remaining 表示还有多少空间可写。
    // flip 把旧 position 设为新 limit，然后把 position 归零。
    // 此后 remaining 表示有多少字节可以读取。没有名为“读模式”的独立开关，行为取决于你设置的边界。
    static ByteBuffer encode(int id) {
        ByteBuffer bytes = ByteBuffer.allocate(8);
        bytes.putInt(id);
        return bytes.flip();
    }

    static String state(ByteBuffer buffer) {
        return "位置=" + buffer.position() + " 上限=" + buffer.limit()
                + " 容量=" + buffer.capacity() + " 剩余=" + buffer.remaining();
    }

    // 自测　依次写入 12、34 后 flip。
    // 每次读取前记录 remaining，应依次为 8、4，读完为 0。尝试第三次读取并验证异常类型。
}
