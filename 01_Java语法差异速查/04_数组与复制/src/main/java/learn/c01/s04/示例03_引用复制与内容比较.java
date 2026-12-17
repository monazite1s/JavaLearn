package learn.c01.s04;

/** 数组内容相同就意味着身份相同吗？ */
public class 示例03_引用复制与内容比较 {
    public static void main(String[] args) {
        // 三个变量只有两份数组。alias 和 original 指向同一份，copy 指向另一份。
        // clone 复制的是当前 int 值，所以刚创建时内容一致但引用不同。
        // 修改一份的首元素为 9 后，另一份的首元素仍为 3。

        int[] original = {3, 1, 2};
        int[] alias = original;
        int[] copy = original.clone();
        System.out.println(original == alias); // true
        System.out.println(original == copy);  // false
        System.out.println(java.util.Arrays.equals(original, copy)); // true

        alias[0] = 9;
        System.out.println(java.util.Arrays.toString(original));
        System.out.println(java.util.Arrays.toString(copy));
    }
}
