package learn.c11.s03;

import jakarta.validation.Validation;

// 11.03 / 01　根目录执行 sh 脚本/运行.sh 11 03 01。
// 对照主例 请求校验.java，这次只看“字段约束的边界”。
public class 示例01_字段约束的边界 {
    public static void main(String[] args) throws Exception {
        // Validator 处理的是已经创建好的 Form。
        // 若客户端送来不能解析的 JSON，在这个实验范围之外，必须从 HTTP 入口复现。

        // NotBlank 拒绝 null、空串和全空白文本。带空格的 Ada 仍含可见字符，能够通过约束。
        // 通过校验并不会替你移除两端空格。
        // 不发 HTTP 请求，直接用校验器检查空值、空白和两端带空格的姓名。
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (String name : new String[]{null, "", "  ", " Ada "}) {
                var form = new 请求校验.Form(name);
                var failures = validator.validate(form);
                System.out.printf("输入=[%s]，违规数量=%d%n", name, failures.size());
                failures.forEach(error -> System.out.println("出错字段=" + error.getPropertyPath()));
            }
        }
    }
}
