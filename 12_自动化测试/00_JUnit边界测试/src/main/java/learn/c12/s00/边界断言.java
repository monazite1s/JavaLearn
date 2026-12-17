package learn.c12.s00;

// 12.00　每页两条，输入 Integer.MAX_VALUE 时，为什么先加再除会得到负数？
// 在项目根目录运行 sh 脚本/运行.sh 12 00。对应断言在 边界断言测试.java。

// JUnit 怎样判断程序是对的？
// main 适合展示计算过程，测试则把需求写成可重复验证的断言。@Test 让测试引擎发现方法。
// assertEquals 的第一个参数是预期值，第二个是被测代码的结果。
// 预期值应来自手算或独立规则，不能再调用一次同一个有问题的方法。
//
// 异常也能成为契约。把可能失败的调用放进 assertThrows 接收的 Lambda，JUnit
// 才能观察异常类型。容量等于 0 应由参数检查抛 IllegalArgumentException。
// 若检查被删，除零也会失败，却是错误的异常类型。最大整数样本再验证中间运算没有溢出。

public class 边界断言 {
    // 空列表需要零页。这是一条业务约定，有些系统会为了界面展示强制返回一页。
    // 这里用单独的断言保留约定，发生需求变化时可以精确定位。
    static int pages(int count, int size) {
        // 对容量为零或负数、总条数为负数的情况，约定抛出参数异常。
        // assertThrows 接受一段延迟执行的代码，让测试框架在执行过程中捕获并核对异常。
        // 假如先除以零才检查参数，实际抛出的是算术异常，这个测试就会失败。
        if (count < 0 || size <= 0) throw new IllegalArgumentException("invalid page arguments");
        // 直接计算余数，避免 count + size - 1 溢出。
        return count / size + (count % size == 0 ? 0 : 1);
    }

    public static void main(String[] args) throws Exception {
        // 每页 10 条时，19 和 20 都应返回 2，21 应返回 3。
        // 这三个数分别卡在刚满之前、正好满、刚溢出。只挑一个普通样本无法发现漏算余页或整页多算的错误。
        // 空列表另有 0 页的业务约定。
        // 边界实验固定容量为十，输入十九、二十和二十一。先填满第一页，剩下九、十、十一条，所以还需要一、一、两页。
        // assertEquals 把预期放在前面，把实际调用放在后面，测试失败时两个数字会按这个含义展示。
        // 固定每页容量，只改变总数，观察跨过边界时的变化。
        for (int count : new int[]{0, 1, 19, 20, 21}) {
            System.out.printf("实验 条数=%d，整页=%d，剩余=%d，需要页数=%d%n",
                count, count / 10, count % 10, pages(count, 10));
        }

        // 输入整数最大值，容量为二。常见的向上取整公式会先给总数加一，这一步已经超出 int 能表示的范围。
        // 用明确的常量核对这个特殊输入，避免断言本身也溢出。
        // 先用 long 计算对照值，避免期望值本身发生溢出。
        int limit = Integer.MAX_VALUE;
        System.out.printf("实验 最大整数 对照=%d，实际=%d%n", (limit + 1L) / 2, pages(limit, 2));
        try {
            pages(1, 0);
        } catch (IllegalArgumentException expected) {
            System.out.println("实验 非法容量=" + expected.getClass().getSimpleName());
        }
    }

    // 自测　把容量换成七，先手算十三、十四、十五三组预期，再写成独立测试。应分别得到 2、2、3。
}
