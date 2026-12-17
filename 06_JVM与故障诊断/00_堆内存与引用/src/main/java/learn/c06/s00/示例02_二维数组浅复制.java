package learn.c06.s00;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.00 / 02　根目录执行 sh 脚本/运行.sh 06 00 02。
// 对照主例 对象引用.java，这次只看“二维数组浅复制”。
/** 复制外层数组后，里面的行还共用吗？ */
public class 示例02_二维数组浅复制 {
    public static void main(String[] args) throws Exception {
        // 只复制外层数组时，两个堆对象的第一个槽仍保存同一行的引用。
        // 把整行替换与把行里的数字加一分开试，观察改动能否沿共享路径传播。

        // 二维数组的元素也是引用。clone 创建了新外层数组，却把每个内部数组的引用复制过去，
        // 所以改动第一行中的 9 会同时出现在两份输出里。
        int[][] original = {{1}, {2}};
        int[][] copy = original.clone();
        System.out.println("外层相同 " + (copy == original));
        System.out.println("首行相同 " + (copy[0] == original[0]));
        copy[0][0] = 9;
        copy[1] = new int[]{8}; // 替换一整行只改外层引用
        System.out.println("原数组 " + Arrays.deepToString(original));
        System.out.println("副本 " + Arrays.deepToString(copy));
    }
}
