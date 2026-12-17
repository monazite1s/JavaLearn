package learn.c01.s01;

/** 14 除以 6 能得到几种不同结果？ */
public class 示例01_除法与余数 {
    public static void main(String[] args) {
        // 先用 6 × 2 + 2 = 14 验证商和余数。转型放在整除外面时，浮点数接到的是截断后的 2。
        // 把转型移到除号左边，才有机会保存约 2.333 的小数部分。

        int books = 14;
        int size = 6;
        System.out.println(books / size);          // 整数商
        System.out.println(books % size);          // 余数
        System.out.println((double) (books / size)); // 整数商再转换
        System.out.println((double) books / size); // 先转换再除
        // 反向核对商与余数能否还原被除数。
        System.out.println((books / size) * size + books % size);
    }
}
