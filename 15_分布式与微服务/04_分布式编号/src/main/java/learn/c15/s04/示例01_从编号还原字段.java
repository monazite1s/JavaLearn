package learn.c15.s04;


// 15.04 / 01　根目录执行 sh 脚本/运行.sh 15 04 01。
// 对照主例 分布式编号.java，这次只看“从编号还原字段”。
public class 示例01_从编号还原字段 {
    public static void main(String[] args) throws Exception {
        // 先用纸笔只算最右边十二位。比较连续号码时先分辨它改变的是同毫秒序号还是整个时间段。

        // 最高位保留，其余字段依次占 41、10、12 位。
        // 先从右侧分离序号，再取节点，剩余高位就是本例的相对毫秒数。
        // 改变时间或节点，画出各字段在二进制中的边界。
        var generator = new 分布式编号.Generator(3);
        for (long id : new long[]{generator.next(1), generator.next(1), generator.next(2)}) {
            String bits = String.format("%63s", Long.toBinaryString(id)).replace(' ', '0');
            System.out.printf("%s | %s | %s%n", bits.substring(0, 41), bits.substring(41, 51), bits.substring(51));
            System.out.println(分布式编号.decode(id));
        }
    }
}
