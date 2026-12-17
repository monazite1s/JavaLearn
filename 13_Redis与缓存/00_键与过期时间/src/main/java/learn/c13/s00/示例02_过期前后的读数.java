package learn.c13.s00;

import static learn.c13.s00.键的生命周期.*;

// 13.00 / 02　根目录执行 sh 脚本/运行.sh 13 00 02。
// 本节的共用定义在 键的生命周期.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_过期前后的读数 {
    public static void main(String[] args) throws Exception {
        // 先标出读取剩余时间和主动过期的顺序。不能把 -2 当成“刚过了 60 秒”的证据。

        // inspect 先检查期限参数，再启动实验。
        // 用同一条 SET 写入值与期限，可以避免分两条命令时客户端中途退出、旧值长期残留。
        // 这里主动执行 EXPIRE 0 立即失效，得到空值和 -2。
        // 这个实验验证失效后的观察结果，没有等待自然到期。
        // inspect 先取值，随后 EXPIRE 0，最后再次读取同一个键。
        for (int seconds : new int[]{60, 120}) {
            Snapshot state = inspect(seconds);
            boolean valid = state.secondsLeft() > 0 && state.secondsLeft() <= seconds;
            System.out.println("02 期限=" + seconds + " 标题=" + state.title() + " 剩余时间合理=" + valid);
            System.out.println("02 过期后值=" + state.afterExpiry() + " TTL=" + state.missingTtl());
        }
    }
}
