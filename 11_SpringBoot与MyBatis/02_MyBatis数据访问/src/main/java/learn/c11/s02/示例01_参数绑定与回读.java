package learn.c11.s02;


// 11.02 / 01　根目录执行 sh 脚本/运行.sh 11 02 01。
// 对照主例 图书映射.java，这次只看“参数绑定与回读”。
public class 示例01_参数绑定与回读 {
    public static void main(String[] args) throws Exception {
        // 先确认 INSERT 返回影响行数，再用同一编号 SELECT。
        // 只有回读后的文本一致，才能验证绑定含有单引号的书名时没有丢字符。

        // MyBatis 将井号占位符绑定为参数，书名里的单引号作为数据传递。
        // 读回后和原文比较，确认标点也被完整保留。
        // 写入带单引号的书名，检验读回的文本是否完整。
        try (var app = 图书映射.start()) {
            var mapper = 图书映射.prepare(app);
            String title = "Ada's Java";
            System.out.println("插入前=" + mapper.find(2));
            int rows = mapper.insert(2, title);
            String stored = mapper.find(2);
            System.out.printf("新增=%d，读回=%s，原文相同=%s%n", rows, stored, title.equals(stored));
        }
    }
}
