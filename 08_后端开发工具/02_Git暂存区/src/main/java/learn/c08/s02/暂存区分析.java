package learn.c08.s02;

import java.util.*;

// 08.02　为什么不能对 Git 短格式的整行调用 strip()？
// 在项目根目录运行 sh 脚本/运行.sh 08 02。对应断言在 暂存区分析测试.java。

// git add 之后继续编辑，下一次提交是哪一版？
// 先记三份内容。HEAD 通常指向当前分支最近一次提交，暂存区保存准备交给下一次提交的快照，
// 工作区是编辑器正在改的文件。add 会把那一刻的内容送进暂存区，后续编辑不会自动同步过去。
//
// 普通短状态的第一列比较暂存区和 HEAD，第二列比较工作区和暂存区。
// AM 表示新文件已经暂存，之后又在工作区修改。
// 若暂存时只有 one，后来写了 two，普通 git commit 仍只拿走已暂存的那份。
//
// git diff 默认看未暂存差异，git diff --cached 看已经准备提交的差异。
// 两个空格的位置有含义，不要先 strip 整行。
// 示例只解析课程给出的短状态，处理重命名、冲突和特殊文件名时须遵守完整格式。

// 工作区保存实际文件，暂存区记录准备提交的内容。
// 普通短格式中第一列比较暂存区与当前提交，第二列比较工作区与暂存区。
// 初始仓库还没有提交，暂存的新文件显示 A。未跟踪文件用特殊组合 ?? 表示。
/** 刚刚执行过 git add，为什么同一个文件还显示有未暂存修改？ */
public class 暂存区分析 {
    // 未跟踪。默认案例先显示 ??。
    // 要验证这一点，运行文件末尾的临时 Git 仓库实验。
    // 每次 show 都会把 Git 的实际输出传给 Java。
    // 1. 短格式前两列是状态，第三个字符才是分隔空格。
    static String state(String line) {
        if (line.length() < 4 || line.charAt(2) != ' ') return "格式不完整";
        return switch (line.substring(0, 2)) {
            case "??" -> "未跟踪";
            case "A " -> "已暂存新增";
            case "AM" -> "已暂存新增，工作区又修改";
            case " M" -> "只有工作区修改";
            case "M " -> "修改已暂存";
            default -> "其他状态";
        };
    }

    // 首次暂存。git add 将第一行内容写入暂存区，第一列为 A，第二列为空格。程序用方括号把空格包起来。
    // 2. 保留名称内的空格。本课只处理普通单路径记录。
    static String path(String line) {
        if (line.length() < 4 || line.charAt(2) != ' ') throw new IllegalArgumentException(line);
        return line.substring(3);
    }

    // 再次编辑。增加第二行后显示 AM。第一份 diff 只增加 two，第二份只增加 one。
    // 这说明下一次提交将包含暂存时的版本。退出子 shell 自动清理本次临时目录。
    // 3. 只统计第二列为 M 的记录，未跟踪文件另算。
    static long modified(List<String> lines) {
        return lines.stream().filter(s -> s.length() >= 4 && s.charAt(1) == 'M').count();
    }

    public static void main(String[] args) throws Exception {
        List<String> samples = args.length > 0 ? Arrays.asList(args)
            : List.of("?? note.txt", "A  note.txt", "AM note.txt");
        int step = 1;
        for (String line : samples) {
            System.out.println("实验" + step++ + " [" + line.substring(0, 2) + "] "
                + path(line) + " → " + state(line));
        }
        System.out.println("工作区修改记录数=" + modified(samples));
    }

    // 对整行调用 trim 会丢掉开头有意义的空格。
    // 脚本只处理单个普通路径的记录，重命名、冲突以及特殊字符路径需要更完整的解析。
    // 不要将这个演示当成通用 Git 客户端。
    // 命令行对照实验。先运行文件顶部的课程命令，再从项目根目录执行下面的命令。
    // 这里创建单独的临时仓库，只操作临时文件，退出子 shell 时清理。
    //
    // (
    //   set -eu
    //   unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_COMMON_DIR
    //   classes="$PWD/08_后端开发工具/02_Git暂存区/target/classes"
    //   lab=$(mktemp -d)
    //   trap 'rm -rf -- "$lab"' EXIT
    //   cd "$lab"
    //   git init -q
    //   show() {
    //     java -cp "$classes" learn.c08.s02.暂存区分析 "$(git status --porcelain=v1 -- note.txt)"
    //   }
    //   echo one > note.txt
    //   show
    //   git add note.txt
    //   show
    //   echo two >> note.txt
    //   show
    //   git diff -- note.txt
    //   git diff --cached -- note.txt
    // )

    // 自测　在末尾括号前再次执行 git add note.txt 和 show。可先留意第二列。
    // 验收时状态恢复到 A 后一个空格。
}
