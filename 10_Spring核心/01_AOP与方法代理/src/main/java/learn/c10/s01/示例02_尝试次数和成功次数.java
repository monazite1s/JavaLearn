package learn.c10.s01;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

// 10.01 / 02　根目录执行 sh 脚本/运行.sh 10 01 02。
// 对照主例 方法代理.java，这次只看“尝试次数和成功次数”。
public class 示例02_尝试次数和成功次数 {
    public static void main(String[] args) throws Exception {
        // 统计成功访问要选在正常返回以后，统计尝试可以在调用以前。特意安排一次失败，才能区分这两种口径。

        // 通知在 divide 之前执行，四次尝试全被统计。
        // 除零异常在每轮内部处理，循环仍会继续，只有两次正常返回才计入成功。
        // 多次改变除数，比较前置通知次数和正常返回次数。
        try (var context = new AnnotationConfigApplicationContext(方法代理.class)) {
            var calculator = context.getBean(方法代理.Calculator.class);
            int successes = 0;
            for (int divisor : new int[]{0, 2, 3, 0}) {
                try {
                    System.out.println("商=" + calculator.divide(12, divisor));
                    successes++;
                } catch (ArithmeticException expected) {
                    System.out.println("零不能作除数");
                }
            }
            int attempts = context.getBean(方法代理.Audit.class).attempts.get();
            System.out.printf("尝试=%d，成功=%d，失败=%d%n", attempts, successes, attempts - successes);
        }
    }
}
