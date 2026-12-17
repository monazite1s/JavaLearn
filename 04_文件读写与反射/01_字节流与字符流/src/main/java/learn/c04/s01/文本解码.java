package learn.c04.s01;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

// 04.01　把“IO流”的 UTF-8 字节每三个读一次，为什么中间会切开一个字？
// 在项目根目录运行 sh 脚本/运行.sh 04 01。对应断言在 文本解码测试.java。

// 为什么一段合法的 UTF-8 文本也能读出乱码？
// InputStream 的边界是字节，Reader 的边界是字符。
// IO流 这三个字符在 UTF-8 中是 49 4F E6 B5 81 五个十六进制字节。
// 前三个字节单独交给 new String，只能看见完整的 I、O 和一个残缺的起始字节 E6。
// 下一批 B5 81 也无法自行还原汉字。
//
// 解码需要保存跨批次的状态。InputStreamReader 包住原始流，
// 用同一个解码器接着读取多字节字符。浏览器里分片调用 TextDecoder
// 时也需要思考是否保留后续解码状态。若只是复制图片等二进制内容，不要先把字节绕成文本。

// InputStream 读原始字节，OutputStream 写原始字节。
// 复制文件时只关心字节是否原样到达，图片和文字都可以按同一种方式复制。
// 若要理解其中的文字，就需要确定字符集，并用 Reader 将字节连续解码为字符。
public class 文本解码 {
    public static void main(String[] args) throws IOException {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_字符与字节.main(args);
        示例02_缓冲区有效范围.main(args);
        示例03_连续解码.main(args);
    }

    // read(buffer) 返回实际读取数量。使用非空缓冲区时，读到末尾会返回 -1。
    // 每一轮只处理下标从 0 到 n 之前的区域。
    // 缓冲区是反复使用的工作空间，长度只表明一次最多能放多少，不能告诉你这轮读到了多少。
    static byte[] copy(byte[] data) throws IOException {
        try (var in = new ByteArrayInputStream(data);
             var out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[3];
            int count;
            // read(buffer) 返回本次实际填入的数量，读到末尾是 -1。
            // 长度为 3 的数组再次接收 2 个字节后，第 3 个槽仍可能是上次的旧值。
            // write(buffer, 0, count) 只转发有效区域。
            // try 括号中的资源即使异常离开也会按创建的逆序关闭。
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count); // 只写本轮实际读到的区域
            }
            return out.toByteArray();
        }
    }

    // 把 n 小于缓冲区容量当成结束条件，会漏掉后来可能到达的数据。流可以提前返回部分内容，还要继续读到 -1。
    // 也要区分单字节 read() 的返回值和数组里的 byte，数组元素 -1 可以是合法的原始数据。
    static String decode(byte[] data) throws IOException {
        try (var reader = new InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8)) {
            StringBuilder result = new StringBuilder();
            char[] buffer = new char[2];
            int n;
            while ((n = reader.read(buffer)) != -1) {
                result.append(buffer, 0, n);
            }
            return result.toString();
        }
    }

    // 自测　让 copy 接收容量参数，分别传 1、2、5 和 8，断言复制后的字节完全一致。
    // 容量为零时主动抛出参数异常，避免循环无法前进。
}
