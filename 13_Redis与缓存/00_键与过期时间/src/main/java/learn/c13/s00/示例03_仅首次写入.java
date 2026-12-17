package learn.c13.s00;

import static learn.c13.s00.键的生命周期.*;

// 13.00 / 03　根目录执行 sh 脚本/运行.sh 13 00 03。
// 本节的共用定义在 键的生命周期.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_仅首次写入 {
    public static void main(String[] args) throws Exception {
        // 交换甲和乙的先后顺序，若总是第一个写入者成功，才说明决定结果的是原子条件，而非某个特定读者名。

        // NX 要求键不存在时才写入。第一次写入返回 OK，第二次条件不满足，Lettuce 返回 null。
        // 交换甲乙顺序，保留的读者随之变化。检查和写入由服务端在同一条命令完成。
        // 每一组在全新的实验实例里进行，交换两人的顺序。
        for (String first : new String[]{"甲", "乙"}) {
            String second = first.equals("甲") ? "乙" : "甲";
            WriteResult result = reserve(first, second);
            System.out.println("03 先到=" + first + " 第一次=" + result.first()
                    + " 第二次=" + result.second() + " 保留=" + result.value());
        }
    }
}
