package learn.c08.s02;

import java.util.*;
import java.io.*;

// 08.02 / 02　根目录执行 sh 脚本/运行.sh 08 02 02。
// 对照主例 暂存区分析.java，这次只看“比较暂存内容”。
/** 文件追加一行后，工作区多了哪些内容？ */
public class 示例02_比较暂存内容 {
    public static void main(String[] args) throws Exception {
        // 首次暂存 [one]，工作区再追加 two。
        // 若两份内容只用一个引用表示，追加后暂存区也会跟着变，无法模拟 Git 的快照行为。
        // 这里用独立列表展示再次暂存才会改变下一次提交内容。

        // 暂存区保留的是上一次加入的内容快照。工作区后来加上 two，暂存内容仍是 one。
        // 再次暂存后两份内容才重新一致。
        // 对应讲义中只追加行的例子，通用 diff 还需处理删除和重排。
        List<String> staged = List.of("one");
        List<String> working = new ArrayList<>(staged);
        working.add("two");
        System.out.println("首次暂存 " + staged);
        System.out.println("工作区新增 " + working.subList(staged.size(), working.size()));
        staged = List.copyOf(working);
        System.out.println("再次暂存 " + staged);
    }
}
