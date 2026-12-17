package learn.c01.s03;

/** 哪一个方法负责计算，哪一个负责输出？ */
public class 示例01_声明调用与返回值 {
    static int area(int width, int height) {
        return width * height;
    }

    static void printArea(int width, int height) {
        // void 方法可以调用有返回值的方法。
        int result = area(width, height);
        System.out.println(width + " × " + height + " = " + result);
    }

    public static void main(String[] args) {
        // area 的结果可以直接接进下一个算式，两个面积可以相加。
        // printArea 把信息送到控制台后没有值可以再传递。
        // 把打印从计算中分离，测试就能直接核对整数，不用抓取终端输出。

        // 有返回值的方法可以继续参与别的表达式。仅负责打印的 void 方法已经完成副作用，
        // 调用者无法把那行输出当成整数参与计算。

        printArea(3, 4);
        int total = area(3, 4) + area(5, 6);
        System.out.println("两块合计 " + total);
    }
}
