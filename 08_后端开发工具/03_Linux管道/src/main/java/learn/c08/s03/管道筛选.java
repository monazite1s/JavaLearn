package learn.c08.s03;

import java.io.*;
import java.util.*;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;

// 08.03　怎样只统计日志级别为 ERROR 的行，排除正文里的相同单词？
// 在项目根目录运行 sh 脚本/运行.sh 08 03。对应断言在 管道筛选测试.java。

// 一个管道为什么会一直等，最后又只打印一个数？
// 标准输入是进程接收的字节流，标准输出交付结果，标准错误可单独记录诊断。
// Shell 的管道把前一个进程的标准输出连接到后一个进程的标准输入。双方无需把所有数据先存成一个文件。
//
// ERROR timeout 是错误记录，INFO ERROR retried 只是消息里提到错误。
// 采用宽泛 contains 会把两者都算入。
// 若日后日志行首改为时间戳，现有规则就需要按真实字段重新解析，不能继续套用当前前缀。

// 管道将左侧命令的标准输出连接到右侧进程的标准输入。生产者结束并关闭输出后，消费者才能读到流的末尾。
// 这里使用 UTF-8 解码字节，按行识别记录，再按固定前缀过滤。
// 程序把最终数字单独写到标准输出，便于继续接入其他命令。
/** 日志里包含 ERROR 的行都应该计入错误总数吗？ */
public class 管道筛选 {
    // 比较规则。三行都包含关键词，所以宽松搜索得到 3。
    // 只有第一行和最后一行以 ERROR 加空格开头，严格计数是 2。
    // 1. 明确日志格式，级别必须在行首，后面有一个空格。
    static boolean isError(String line) {
        return line.startsWith("ERROR ");
    }

    // 验证输入。将同一份数据组合成字节流，最后一条记录没有额外换行。
    // 读到输入结束时仍能收齐最后一行，因此第三步输出 2。
    // 2. 终止操作 count 消耗整条流，下一次统计要新建流。
    static long errors(Stream<String> lines) {
        return lines.filter(管道筛选::isError).count();
    }

    // InputStreamReader 按 UTF-8 把字节转成字符，
    // BufferedReader.lines 按需要提供每行文本。
    // filter 检查行首，count 必须看到整个输入结束才能给出最终总数。
    // 交互时只按回车只是结束一行，输入流仍开着。最后一行即使没换行，遇到文件结尾也能被读到。
    // 把文件末尾的 sample_logs 接到这里，比较 Java 与 grep 对同一批输入的统计。
    // 先看上游原文，再分别交给 Java 和 grep，后两者都应输出 2。
    // 3. 流式读取标准输入，不把整份日志装进集合。
    static long countInput(InputStream input) {
        var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        return errors(reader.lines()); // 生命周期由输入的提供方管理
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            if (!args[0].equals("stdin")) throw new IllegalArgumentException("仅支持 stdin");
            System.out.println(countInput(System.in)); // 管道模式只输出数字
            return;
        }
        var sample = List.of("ERROR timeout", "INFO ERROR retried", "ERROR disk");
        System.out.println("实验1 包含关键词=" + sample.stream().filter(s -> s.contains("ERROR")).count());
        System.out.println("实验2 级别匹配=" + errors(sample.stream()));
        var bytes = String.join("\n", sample).getBytes(StandardCharsets.UTF_8);
        System.out.println("实验3 模拟管道=" + countInput(new ByteArrayInputStream(bytes)));
    }

    // grep 表达式里的 ^ 限定行首，尾部空格避免把 ERRORS 也当成 ERROR。
    // 单独运行带 stdin 参数的程序时，它会等待输入结束。在交互终端可在空行按 Ctrl+D 表示结束。
    // 若添加调试日志，应写到标准错误流以免影响下游计数。
    // 命令行对照实验。先运行文件顶部的课程命令，再从项目根目录执行下面的命令。
    //
    // sample_logs() {
    //   printf '%s\n' 'ERROR timeout' 'INFO ERROR retried' 'ERROR disk'
    // }
    // sample_logs
    // sample_logs | java -cp 08_后端开发工具/03_Linux管道/target/classes learn.c08.s03.管道筛选 stdin
    // sample_logs | grep -c '^ERROR '
    // unset -f sample_logs

    // 自测　在函数中追加一行 INFO ERROR y 和一行 ERRORS x。可先重新运行两条管道。
    // 验收时两者仍为 2，宽松搜索则会增加。
}
