package learn.c01.s02;

/** 固定列数和用行号限制列数，有什么区别？ */
public class 示例05_嵌套循环画图形 {
    public static void main(String[] args) {
        // 这段是选读。把一颗星看成一次工作，固定四列需要 4×4=16 次，列数随行数增长时需要
        // 1+2+3+4=10 次。扩展到 n 行，第二种仍是二次量级，不能因为总量少了近一半就认作线性。

        // 一行结束后才换行。四行都打印四颗星。
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 4; col++) {
                System.out.print("*");
            }
            System.out.println();
        }

        System.out.println("改变内层边界");
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= row; col++) {
                System.out.print("*");
            }
            System.out.println();
        }
    }
}
