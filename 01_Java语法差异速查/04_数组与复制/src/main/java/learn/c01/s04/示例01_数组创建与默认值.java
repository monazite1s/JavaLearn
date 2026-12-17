package learn.c01.s04;

/** new int[3] 和 new int[]{3} 分别有几个元素？ */
public class 示例01_数组创建与默认值 {
    public static void main(String[] args) {
        // new int[3] 的 3 是长度，三个槽位都先放 0。
        // 花括号里的 3 是唯一一个元素，因此长度为 1。
        // 引用类型的数组先得到 null 槽位，创建数组并没有顺便给每一格创建实际对象。

        int[] slots = new int[3];
        int[] literal = {3};
        System.out.println(java.util.Arrays.toString(slots));
        System.out.println(java.util.Arrays.toString(literal));
        System.out.println("长度 " + slots.length + " 与 " + literal.length);

        // 引用类型数组的槽位默认是 null。先放入文本，再调用它的方法。
        String[] names = new String[2];
        System.out.println(names[0]);
        names[0] = "小明";
        System.out.println(names[0].length());
    }
}
