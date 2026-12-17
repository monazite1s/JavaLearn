package learn.c08.s00;

import java.util.*;

// 08.00　把条件断点放在第三次累加之前，这时 i 和 total 分别是多少？
// 在项目根目录运行 sh 脚本/运行.sh 08 00。对应断言在 断点调试测试.java。

// 怎样从结果偏小定位到第一处偏差？
// 先选能复现的最小输入。上限为 1 时预期是 1，错误实现直接返回 0。
// 把断点只打在循环体里会一次都停不住。先停在方法入口确认 n，再观察第一次条件判断，
// 就能分清“没执行到”和“执行后算错了”。
//
// Step Over 在当前层推进，Step Into 进入下一次调用。
// 调用栈中当前帧显示本次调用的参数和局部值，上一个帧告诉你是谁传进来。
// 断点通常停在语句执行前，看更新后的 total 要单步走过那行。
//
// trace 为每轮留下 i、before、after。
// 正确的相邻记录应满足上一步 after 等于下一步 before。
// 若所有出现的记录都正确，只少最后一条，就该检查进入条件和提前退出。
// 已有异常被 catch 吃掉时，用异常断点可以停在最初抛出的位置。

// 行断点在相应语句执行之前暂停。Variables 显示当前栈帧中可查看的变量，
// Step Over 执行当前语句并停到下一处，Resume 让程序继续运行到下一个断点或退出。
// 用条件断点跳过无需观察的轮次，可以直接定位首次出现差异的位置。
/** 求和结果应该是 10，怎样用断点找到少掉的那一轮？ */
public class 断点调试 {
    // 先复现。终端首先输出 6，说明只加了 1、2、3。
    // 用 IntelliJ IDEA 打开根 pom.xml，按 Maven 项目加载并选择 JDK 17。
    // 打开本节源文件，确认包名为 learn.c08.s00。
    // 1. 故意遗漏右端点，供调试器对比。
    static int missingLast(int n) {
        int total = 0;
        for (int i = 1; i < n; i++) total += i;
        return total;
    }

    // 观察执行。在 trace 内的 total += i 左边栏单击设置断点，编辑断点条件为 i == 3。
    // 点击 main 旁的运行图标选择 Debug。
    // 在 Variables 里核对 i 为 3，before 和 total 都为 3。
    // 执行一次 Step Over，此时 total 为 6。对照控制台第三条 Step 记录。
    // 2. 记录每轮执行前后的局部变量，和 Variables 对照。
    record Step(int i, int before, int after) {}

    static List<Step> trace(int n) {
        var steps = new ArrayList<Step>();
        int total = 0;
        for (int i = 1; i <= n; i++) {
            int before = total;
            total += i; // 条件断点 i == 3
            steps.add(new Step(i, before, total));
        }
        return steps;
    }

    // 核对修复。
    // Resume 后第四轮把 6 加到 10，最终 sum(4) 输出 10，sum(0) 输出 0。
    // 右键运行本节 断点调试测试，确认边界和中间值都通过。
    // 3. 去掉诊断数据，保留经过验证的循环边界。
    static int sum(int n) {
        int total = 0;
        for (int i = 1; i <= n; i++) {
            total += i;
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("实验1 漏掉末项=" + missingLast(4));
        System.out.println("实验2 逐轮核对");
        trace(4).forEach(System.out::println);
        System.out.println("实验3 修正后=" + sum(4) + " 空区间=" + sum(0));
    }

    // 两处正确循环都有同样的累加行。在 sum 里打断点看不到 before，这是局部变量作用域造成的。
    // 暂停时先看调用栈顶部的方法名。若断点没有命中，检查是否选择了普通运行，以及断点条件是否超出输入范围。
    // 自测　将断点条件改成 i == 4。可先记录执行前后两次 total。验收时数值依次为 6 和 10。
}
