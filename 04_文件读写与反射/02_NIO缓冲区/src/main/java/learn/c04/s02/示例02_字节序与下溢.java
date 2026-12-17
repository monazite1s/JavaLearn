package learn.c04.s02;

import java.nio.*;
import static learn.c04.s02.缓冲区读写.*;

// 04.02 / 02　根目录执行 sh 脚本/运行.sh 04 02 02。
// 本节的共用定义在 缓冲区读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_字节序与下溢 {
    public static void main(String[] args) {
        // 0x01020304 的四个字节各不相同，反向解释后能一眼看到 0x04030201。
        // 全为零的样本根本测不出大小端差异。

        // 按默认大端序写入十六进制 01 02 03 04。
        // 改用小端序读取时，低地址字节被解释为低位，得到另一个整数。getInt(0) 不推进位置。
        // 不带参数的 getInt() 会消耗四个字节。剩余不足时继续读将触发下溢异常。
        // 02 相同的四个字节，按不同字节序解释。
        ByteBuffer packet = encode(0x01020304);
        System.out.println("02 大端=" + packet.getInt(0));
        packet.order(ByteOrder.LITTLE_ENDIAN);
        System.out.println("02 小端=" + packet.getInt(0) + " 位置=" + packet.position());
        packet.getInt();
        try {
            packet.getInt();
        } catch (BufferUnderflowException e) {
            System.out.println("02 再读失败 " + e.getClass().getSimpleName());
        }
    }
}
