package learn.c01.s03;

/** 方法内部改动形参后，外面为何没变？ */
public class 示例02_值传递与局部变量 {
    static int increase(int n) {
        n++;
        System.out.println("方法内部 " + n);
        return n;
    }

    public static void main(String[] args) {
        // 调用点的 n 和方法中的 n 位于不同的栈帧。
        // 第一次把 5 复制进去，方法返回 6 却没有变量接收，外面的 n 仍是 5。
        // 第二次把返回值赋回给它，外面的 n 才变成 6。两次方法内部打印的值相同。

        int n = 5;
        increase(n); // 返回值被丢弃
        System.out.println("第一次调用后 " + n);
        n = increase(n);
        System.out.println("接住结果后 " + n);
    }
}
