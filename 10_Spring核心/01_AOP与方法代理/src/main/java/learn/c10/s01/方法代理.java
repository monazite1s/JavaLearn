package learn.c10.s01;

import org.springframework.context.annotation.*;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import java.util.concurrent.atomic.AtomicInteger;

// 10.01　调用同一个除法方法，为什么直接调用和通过代理调用的计数不同？
// 在项目根目录运行 sh 脚本/运行.sh 10 01。对应断言在 方法代理测试.java。

// 方法确实执行了，为什么切面可能一次也没记到？
// 先把目标对象和代理画成两个方框。目标对象负责除法，代理接收外部调用，检查规则并在合适时机调用额外逻辑。
// 这些可插入行为称为通知，选择哪些方法的表达式称为切点。Audit 把两者放在一起，形成一个切面。

// 启用 @EnableAspectJAutoProxy 后，容器可以把原有计算器包在代理中。
// 把代理想成另一个接收方法调用的对象，它按匹配规则先执行通知，再把工作交给真正的计算器。
@Configuration(proxyBeanMethods = false)
@EnableAspectJAutoProxy
public class 方法代理 {
    public static class Calculator {
        public int divide(int a, int b) {
            return a / b;
        }

        // 从代理调用 half，入口名没有匹配 divide。
        // half 里面的 this 是正在执行方法的目标对象，它再调 this.divide
        // 没有重新穿过外层代理。这就是同类内部调用。排查 @Transactional
        // 或缓存注解时也要先画调用路径，再去看规则本身。
        public int half(int value) {
            // 已进入目标对象，内部调用不会再次经过外层代理。
            return this.divide(value, 2);
        }
    }

    @Aspect
    static class Audit {
        final AtomicInteger attempts = new AtomicInteger();

        // bean(calculator) 限定 Bean，execution(* divide(..))
        // 匹配名为 divide 的方法执行。@Before 先计数再进入目标，所以除零也算尝试。
        // 自己 new 的 Calculator 没经过容器代理，返回值和正常请求一样，计数却不变。
        // 看 @Before 上的表达式。bean(calculator) 限定容器中的对象名，来自下方工厂方法名。
        // execution( divide(..)) 选择名为 divide 的方法，
        // 返回值和参数列表都没有额外限制。两个条件同时成立才匹配，这组选择条件叫切点。
        // 匹配后执行的 count 就是通知，Before 表示在目标方法运行前执行。
        // 只匹配名为 calculator 的 Bean。
        @Before("bean(calculator) && execution(* divide(..))")
        public void count() { attempts.incrementAndGet(); }
    }

    @Bean
    Calculator calculator() { return new Calculator(); }

    @Bean
    Audit audit() { return new Audit(); }

    public static void main(String[] args) throws Exception {
        try (var context = new AnnotationConfigApplicationContext(方法代理.class)) {
            var audit = context.getBean(Audit.class);
            var proxy = context.getBean(Calculator.class);

            // 直接 new 的实例没有经过容器。十二除二得到六，计数没有变化。
            // 同一组操作数，只改变调用入口。
            int direct = new Calculator().divide(12, 2);
            System.out.printf("实验 手工调用=%d，尝试=%d%n", direct, audit.attempts.get());

            // 从容器取得的对象收到 divide 调用，两个条件都满足，先把计数加到一，再算出六。
            int viaProxy = proxy.divide(12, 2);
            System.out.printf("实验 代理调用=%d，尝试=%d%n", viaProxy, audit.attempts.get());
            try {
                // 换成零作除数。加一发生在除法之前，所以即使异常传到调用者，计数也已经变成二。
                // 捕获异常只是为了让下一步继续执行。
                proxy.divide(12, 0);
            } catch (ArithmeticException expected) {
                // 通知在方法执行前已经计数。
                System.out.printf("实验 除以零=%s，尝试=%d%n",
                    expected.getClass().getSimpleName(), audit.attempts.get());
            }

            // 从代理调用 half。这个名字没有命中切点。
            // 进入目标对象后，this.divide 又直接调用自身方法，没有重新经过代理。计算结果仍为六，计数保持二。
            System.out.printf("实验 内部调用=%d，尝试=%d%n", proxy.half(12), audit.attempts.get());
        }
    }

    // 自测　再调用一次 proxy.divide(9, 2)，验证结果是整数 4，计数比之前多一次。
}
