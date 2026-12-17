package learn.c01.s02;

/** 90 分会落在哪个分支？ */
public class 示例01_条件分支与多路选择 {
    public static void main(String[] args) {
        // 顺序会改变判断结果。90 同时满足优秀与通过，先写 >=60 就截走了本该优秀的分数。
        // 下半段的 switch 是一个表达式，箭头右边给出结果，多个标签用逗号共享同一结果，default
        // 用来覆盖其余整数。

        int score = 90;
        if (score < 0 || score > 100) {
            System.out.println("输入有误");
        } else if (score >= 90) {
            System.out.println("优秀");
        } else if (score >= 60) {
            System.out.println("通过");
        } else {
            System.out.println("待补考");
        }

        // 离散的编号更适合用 switch，多个值可以共用分支。
        int day = 6;
        String type = switch (day) {
            case 1, 2, 3, 4, 5 -> "工作日";
            case 6, 7 -> "周末";
            default -> "无效日期";
        };
        System.out.println(type);
    }
}
