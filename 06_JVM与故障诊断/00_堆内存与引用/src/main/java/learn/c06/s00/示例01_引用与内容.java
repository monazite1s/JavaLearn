package learn.c06.s00;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.00 / 01　根目录执行 sh 脚本/运行.sh 06 00 01。
// 对照主例 对象引用.java，这次只看“引用与内容”。
/** 两个数组的元素一样，身份就相同吗？ */
public class 示例01_引用与内容 {
    public static void main(String[] args) throws Exception {
        // 先画出两份内容都为 [7, 8] 的数组，a 和 alias 连到同一份，b 指向另外一份。
        // Arrays.equals 沿槽位比内容，== 比对象身份。
        // 用同样的两个数字初始化，恰好能让这两种判断出现不同答案。

        // Arrays.equals 比较内容相同返回 true，而==判断对象引用不同返回 false。
        // 修改 alias[0] 后 a 内容变为 [99,8]，b 仍为 [7,8]。
        int[] a = {7, 8};
        int[] b = {7, 8};
        int[] alias = a;
        System.out.println("内容相同 " + Arrays.equals(a, b));
        System.out.println("同一对象 " + (a == b));
        alias[0] = 99; // 沿共享的引用修改
        System.out.println("原数组 " + Arrays.toString(a) + " 另一份 " + Arrays.toString(b));
    }
}
