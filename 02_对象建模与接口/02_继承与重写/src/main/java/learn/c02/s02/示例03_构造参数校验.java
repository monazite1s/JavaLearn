package learn.c02.s02;
import static learn.c02.s02.票价继承.*;

// 02.02 / 03　根目录执行 sh 脚本/运行.sh 02 02 03。
// 本节的共用定义在 票价继承.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_构造参数校验 {
    public static void main(String[] args) {
        // 跟到父类 Ticket 的构造器。传入的 -1 让原价检查失败，在执行任何学生折扣之前就抛出异常。
        // 若把同样约束只写在某个售票页面，其他入口仍可能创建非法对象。

        // 负数原价通过子类传给父类，父类抛出异常，控制流跳到 catch。此时没有学生票被交付。
        // 无需在两个构造方法重复同一份校验。
        // 03 构造校验仍由父类完成。
        try {
            new StudentTicket("日场", -1);
        } catch (IllegalArgumentException e) {
            System.out.println("03 拒绝出票 " + e.getMessage());
        }
    }
}
