package learn.c01.s04;

/** 只复制最外层数组，里面的行还共享吗？ */
public class 示例04_二维数组与浅复制 {
    public static void main(String[] args) {
        // 分两层数对象。外层 rooms 和 shallow 已经不同，两个下标 0 里存的却是同一行引用。
        // 沿 shallow[0] 将首项写成 99，原第一行也成了 [99, 2]。
        // 若改为替换整个 shallow[0]，原第一行却不会换掉。

        int[][] rooms = {{1, 2}, {3, 4, 5}};
        int[][] shallow = rooms.clone();
        System.out.println(rooms == shallow);        // false
        System.out.println(rooms[0] == shallow[0]);  // true
        // 若需要真正隔离每一行，可以先 clone 外层，再逐个执行 shallow[i] =
        // rooms[i].clone()。本例每一行均非 null。
        shallow[0][0] = 99;
        System.out.println(java.util.Arrays.deepToString(rooms));

        // 各行可能有不同长度，所以按照每一行自己的 length 遍历。
        for (int[] row : rooms) {
            int total = 0;
            for (int n : row) total += n;
            System.out.println("本行 " + row.length + " 个座位，编号和 " + total);
        }
    }
}
