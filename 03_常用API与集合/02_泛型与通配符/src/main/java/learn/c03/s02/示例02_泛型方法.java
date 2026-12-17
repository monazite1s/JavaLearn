package learn.c03.s02;

import java.util.List;
import java.util.ArrayList;
import static learn.c03.s02.泛型复制.*;

// 03.02 / 02　根目录执行 sh 脚本/运行.sh 03 02 02。
// 本节的共用定义在 泛型复制.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_泛型方法 {
    public static void main(String[] args) {
        // firstOr 用同一个 T 关联数组元素、默认值和返回值。数组长度为零时没有第一个位置。
        // 长度为一但内容是 null 时，位置存在，因此仍然返回 null。观察边界差异。
        // 02 由数组和默认值推断 T。
        System.out.println("02 非空=" + firstOr(new String[]{"甲", "乙"}, "缺省"));
        System.out.println("02 空数组=" + firstOr(new Integer[]{}, 7));
        System.out.println("02 首项为空引用=" + firstOr(new String[]{null}, "缺省"));
    }
}
