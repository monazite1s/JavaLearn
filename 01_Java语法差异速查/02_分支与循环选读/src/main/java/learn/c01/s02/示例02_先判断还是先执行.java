package learn.c01.s02;

/** 初始条件不成立时，循环体执行几次？ */
public class 示例02_先判断还是先执行 {
    public static void main(String[] args) {
        // 输入特意放在边界 0。若接口要求至少查询一次最新状态，再判断是否重试，先执行的版本能表达这条约定。
        // 若额度已经用尽就禁止任何访问，应该先检查条件。两种写法在这里分别发起 1 次和 0 次动作。

        int left = 0;
        int attempts = 0;
        while (left > 0) {
            attempts++;
            left--;
        }
        System.out.println("while 执行 " + attempts + " 次");

        // 比如第一次查询要先发出请求，收到结果后才知道要不要再查。
        attempts = 0;
        do {
            attempts++;
            System.out.println("第 " + attempts + " 次查询，剩余 " + left);
        } while (left > 0);
        System.out.println("do-while 执行 " + attempts + " 次");
    }
}
