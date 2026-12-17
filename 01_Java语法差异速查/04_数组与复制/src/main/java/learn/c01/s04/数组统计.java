package learn.c01.s04;

import java.util.Arrays;

// 01.04  如何给成绩排名，同时保证按学号拿到的还是原成绩？
// 在项目根目录运行 sh 脚本/运行.sh 01 04。

// 怎样判断排序有没有改动别人的数据？
// 先画出变量指向哪个对象。int[] a 存着数组引用。
// b = a 只复制引用，b[0] = 0 会改到 a 所指数组。
// b = a.clone() 才会得到另一组槽位。
// 数组长度一旦创建就固定，没有 JS Array 的 push，按需增长的结构见 03.05。

public class 数组统计 {
    public static void main(String[] args) {
        // 01. 数组下标与学号一一对应。排完序再找人，就会丢失原来位置。
        int[] scores = {85, 59, 60, 92};
        System.out.println("原成绩 " + Arrays.toString(scores));
        System.out.println("通过人数 " + passed(scores));
        System.out.println("首次出现 60 的位置 " + indexOf(scores, 60));

        // 排序前先复制。Arrays.sort 会调整接收到的数组元素位置，原成绩第一个人是 85 分，
        // 若不复制，排序后第一个位置就变成 59 分。
        // 只检查排好序的结果无法发现输入也被改掉，测试要同时保留原始次序。
        // 02. 留一份副本给排序使用，验证原始数据仍按学号排列。
        int[] ranked = sortedCopy(scores);
        System.out.println("由低到高 " + Arrays.toString(ranked));
        System.out.println("第一位同学 " + scores[0]);

        // 二维数组是装着行引用的数组。clone 外层只复制行引用，
        // 替换一整行和改这一行里的第一个数会产生不同影响。要隔离每个整数，需为每行再复制一次。
        // 比较内容要用 Arrays.equals，多层结构则看 deepEquals。
        // 注意 classes[0] 与 scores 指向同一个 int[]。只复制外层数组，行仍然共享。
        // 03. 用不同长度的两行模拟两个班级，分别统计。
        int[][] classes = {scores, {60, 49}};
        for (int i = 0; i < classes.length; i++) {
            System.out.println("班级 " + (i + 1) + " 通过 " + passed(classes[i]));
        }
    }

    static int passed(int[] scores) {
        int count = 0;
        for (int score : scores) {
            if (score >= 60) count++;
        }
        return count;
    }

    static int indexOf(int[] scores, int target) {
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] == target) return i;
        }
        return -1;
    }

    static int[] sortedCopy(int[] scores) {
        // 如果写 int[] copy = scores，两个变量会指向同一数组。
        // 排序后 scores[0] 会从 85 变成 59。
        // Arrays.copyOf 对这个 int[] 逐项复制数值，分离的数组可以安全排序。
        int[] copy = Arrays.copyOf(scores, scores.length);
        // 在此断点观察 copy[0]，单步后由 85 变成 59，而 scores[0] 保持 85。
        // JS 的 sort 返回该数组，Java Arrays.sort 原地修改且返回 void。
        Arrays.sort(copy);
        return copy;
    }

    // 自测　把 classes[0][0] 改成 0，观察 scores[0] 也变成 0。将第一行换成 scores.clone() 后再对照。
}
