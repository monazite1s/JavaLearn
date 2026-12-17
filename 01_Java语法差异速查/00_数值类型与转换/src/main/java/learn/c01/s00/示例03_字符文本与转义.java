package learn.c01.s00;

/** 字符相加为何会得到数字？ */
public class 示例03_字符文本与转义 {
    public static void main(String[] args) {
        // A 和 B 分别对应 65 和 66。相加时先提升到 int 得到 131，用空串起头则会拼出 AB。
        // 同一段文本里，反斜杠和 n 在源码中占两个位置，实际字符串里的换行符只占一个码元。

        char first = 'A';
        char second = 'B';
        System.out.println((int) first);       // 65
        System.out.println(first + second);    // 65 + 66
        System.out.println("" + first + second); // 先转为字符串再拼接

        String label = "Java";
        System.out.println(label + " 的长度 " + label.length());
        System.out.println("第一行\n第二行");
        System.out.println("📚".length()); // 这个符号由两个 UTF-16 代码单元组成
    }
}
