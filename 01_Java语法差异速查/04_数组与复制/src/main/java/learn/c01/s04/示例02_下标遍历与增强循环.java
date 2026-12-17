package learn.c01.s04;

/** 为何增强循环里的加分没有写回数组？ */
public class 示例02_下标遍历与增强循环 {
    public static void main(String[] args) {
        // 原始 58 在循环变量中暂时变成 60，即使打印出来也不能证明写回成功。先在循环结束后打印整个数组。
        // 再对照按下标赋值，只有第二种做法能让后续读者看到 60。

        // 增强 for 把当前 int 值复制给循环变量。对它加二只改了副本。
        // 若要修改原数组，需要通过下标写回相应槽位。

        int[] scores = {58, 79, 94};
        for (int score : scores) {
            score += 2;
            System.out.println("循环变量 " + score);
        }
        System.out.println("原数组 " + java.util.Arrays.toString(scores));

        // 使用下标定位并替换原来的元素。
        for (int i = 0; i < scores.length; i++) {
            scores[i] += 2;
        }
        System.out.println("写回后 " + java.util.Arrays.toString(scores));
    }
}
