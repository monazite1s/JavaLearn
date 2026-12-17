package learn.c09.s01;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// 09.01 / 01　根目录执行 sh 脚本/运行.sh 09 01 01。
// 对照主例 请求参数.java，这次只看“查询值编码”。
public class 示例01_查询值编码 {
    public static void main(String[] args) throws Exception {
        // 只给 A+B&C 这个值做编码。若对整个地址一起编码，斜线、问号和等号也会失去原来的分隔作用。

        // 按表单规则编码参数值时，字面加号会被编码为 %2B，空格可以写成加号。
        // 只编码参数值，否则连分隔不同参数的符号也会被当作数据。
        // 对比原样拼接和只编码参数值，观察加号如何保留下来。
        String value = "A+B&C";
        String encoded = URLEncoder.encode(value, StandardCharsets.UTF_8);
        for (String parameter : new String[]{value, encoded}) {
            // 未编码的 & 会被解析成下一个参数的分隔符。
            var response = 请求参数.request("?name=" + parameter);
            System.out.printf("发送 %s，读到 %s%n", parameter, response.body());
        }
    }
}
