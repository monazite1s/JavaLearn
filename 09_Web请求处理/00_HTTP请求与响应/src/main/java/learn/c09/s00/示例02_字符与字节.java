package learn.c09.s00;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

// 09.00 / 02　根目录执行 sh 脚本/运行.sh 09 00 02。
// 对照主例 请求与响应.java，这次只看“字符与字节”。
public class 示例02_字符与字节 {
    public static void main(String[] args) throws Exception {
        // 对同一正文做两次独立核算。先按 Unicode 码点逐个转成 UTF-8 字节再累加，
        // 最后整段编码一次，两者都应得到 13。若改用 char 拆分表情符号，可能切开它的一对代理码元。

        // 中文“你”用 UTF-8 编码得到 e4 bd a0。
        // 两个汉字和全角逗号共占九个字节，再加 HTTP 的四个 ASCII 字节，一共十三个。
        // 把正文转为十六进制，观察每个符号实际占用的字节。
        String body = 请求与响应.request("/").body();
        int total = 0;
        for (int point : body.codePoints().toArray()) {
            String symbol = Character.toString(point);
            byte[] encoded = symbol.getBytes(StandardCharsets.UTF_8);
            total += encoded.length;
            System.out.println(symbol + " → " + HexFormat.ofDelimiter(" ").formatHex(encoded));
        }
        System.out.println("逐个累加=" + total + "，整段编码=" + body.getBytes(StandardCharsets.UTF_8).length);
    }
}
