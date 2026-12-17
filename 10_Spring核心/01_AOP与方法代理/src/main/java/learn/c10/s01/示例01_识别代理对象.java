package learn.c10.s01;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.aop.support.AopUtils;

// 10.01 / 01　根目录执行 sh 脚本/运行.sh 10 01 01。
// 对照主例 方法代理.java，这次只看“识别代理对象”。
public class 示例01_识别代理对象 {
    public static void main(String[] args) throws Exception {
        // 对比业务声明类型与运行时对象类型。具体代理类名可能随版本变化，判断是否有代理优先使用 Spring
        // 的检测方法，再观察真实通知有没有执行。

        // AopUtils.isAopProxy 能区分手工创建的对象与容器返回的代理。
        // 两次都得到商 2，只有经过代理的一次会触发计数。
        // 检查两个计算器的运行时类型，再对比相同调用的计数增量。
        try (var context = new AnnotationConfigApplicationContext(方法代理.class)) {
            var count = context.getBean(方法代理.Audit.class).attempts;
            var managed = context.getBean(方法代理.Calculator.class);
            for (var calculator : new 方法代理.Calculator[]{new 方法代理.Calculator(), managed}) {
                int before = count.get();
                int result = calculator.divide(8, 4);
                System.out.printf("代理=%s，结果=%d，新增记录=%d%n",
                    AopUtils.isAopProxy(calculator), result, count.get() - before);
            }
        }
    }
}
