package learn.c03.s03;

import java.util.ArrayList;
import java.util.List;

// 03.03 / 01　根目录执行 sh 脚本/运行.sh 03 03 01。
public class 示例01_列表删除 {
    public static void main(String[] args) {
        // List.of 创建不可修改的清单。用 new ArrayList<>(original) 复制列表结构，
        // 接着 remove(1) 按下标删除水，并返回被删元素。
        // remove("茶") 按值删除第一个匹配项，返回是否成功。对比原清单，验证结构变化没有传回去。
        // 换成 List<Integer> 时尤其容易认错。remove(1) 删除下标 1 的元素，
        // 要按值删掉第一个 1，传入 Integer.valueOf(1) 才能匹配 remove(Object)。
        List<String> original = List.of("茶", "水", "茶", "奶");
        List<String> cart = new ArrayList<>(original);
        System.out.println("01 原清单=" + original);
        System.out.println("01 下标1删掉=" + cart.remove(1) + " 剩余=" + cart);
        System.out.println("01 删除首个茶=" + cart.remove("茶") + " 剩余=" + cart);
        System.out.println("01 原清单未变=" + original);
    }
}
