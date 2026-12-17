package learn.common;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** 每次实验启动独立的本地进程，只监听回环地址。关闭时只回收自己创建的进程。 */
public final class 临时缓存服务 implements AutoCloseable {
    public static final String HOST = "127.0.0.1";
    private final String password = UUID.randomUUID().toString();
    private final Path dir;
    private final int port;
    private final Process server;

    public 临时缓存服务() throws IOException, InterruptedException {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName(HOST))) {
            port = socket.getLocalPort();
        }
        dir = Files.createTempDirectory("java-learning-redis-");
        try {
            server = new ProcessBuilder("redis-server", "-")
                    .directory(dir.toFile()).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        } catch (IOException e) {
            Files.deleteIfExists(dir);
            throw new IOException("请检查 redis-server 是否在 PATH 上", e);
        }
        try {
            // 随机口令只从标准输入传递，不出现在命令行或项目文件中。
            String config = """
                    bind %s
                    port %d
                    save ""
                    appendonly no
                    requirepass %s
                    """.formatted(HOST, port, password);
            try (var input = server.getOutputStream()) {
                input.write(config.getBytes(StandardCharsets.UTF_8));
            }
            for (int i = 0; i < 100 && server.isAlive(); i++) {
                try (Socket socket = new Socket(HOST, port)) {
                    if (socket.isConnected()) return;
                } catch (IOException waiting) {
                    Thread.sleep(40);
                }
            }
            throw new IOException("临时 Redis 启动失败，请检查版本或重试");
        } catch (IOException | InterruptedException e) {
            close();
            throw e;
        }
    }

    public int port() { return port; }
    public String password() { return password; }

    @Override
    public void close() throws IOException {
        server.destroy();
        try {
            if (!server.waitFor(3, TimeUnit.SECONDS)) {
                server.destroyForcibly().waitFor(2, TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) {
            server.destroyForcibly();
            Thread.currentThread().interrupt();
        } finally {
            Files.deleteIfExists(dir);
        }
    }
}
