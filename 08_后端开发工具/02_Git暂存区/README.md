# Git 暂存区

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [暂存区分析.java](src/main/java/learn/c08/s02/暂存区分析.java)，再对照 [暂存区分析测试.java](src/test/java/learn/c08/s02/暂存区分析测试.java)。在项目根目录执行 `sh 脚本/运行.sh 08 02`。

**刚刚执行过 git add，为什么同一个文件还显示有未暂存修改？**

## 前置知识与核心概念

先会用终端创建临时目录和查看文件内容。本节需要 Git，所有操作都发生在新建的空仓库，不需要配置提交身份。我们只观察一个文本文件从未跟踪、首次暂存到再次编辑的状态变化，不执行提交或推送。

工作区保存实际文件，暂存区记录准备提交的内容。普通短格式中第一列比较暂存区与当前提交，第二列比较工作区与暂存区。初始仓库还没有提交，暂存的新文件显示 A。未跟踪文件用特殊组合 ?? 表示。

## git add 之后继续编辑，下一次提交是哪一版？

先记三份内容。HEAD 通常指向当前分支最近一次提交，暂存区保存准备交给下一次提交的快照，工作区是编辑器正在改的文件。add 会把那一刻的内容送进暂存区，后续编辑不会自动同步过去。

普通短状态的第一列比较暂存区和 HEAD，第二列比较工作区和暂存区。AM 表示新文件已经暂存，之后又在工作区修改。若暂存时只有 one，后来写了 two，普通 git commit 仍只拿走已暂存的那份。

git diff 默认看未暂存差异，git diff --cached 看已经准备提交的差异。两个空格的位置有含义，不要先 strip 整行。示例只解析课程给出的短状态，处理重命名、冲突和特殊文件名时须遵守完整格式。

## 代码结构

打开 [暂存区分析.java](src/main/java/learn/c08/s02/暂存区分析.java)，从 state 查看前两列的组合，path 取出第三个字符之后的路径，modified 只统计工作区修改标志。默认参数按时间顺序模拟三次观察，传入命令行参数时直接读取对应记录。

[暂存区分析测试.java](src/test/java/learn/c08/s02/暂存区分析测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_状态列拆分.java](src/main/java/learn/c08/s02/示例01_状态列拆分.java)　为什么不能对短格式整行去空格？
2. [示例02_比较暂存内容.java](src/main/java/learn/c08/s02/示例02_比较暂存内容.java)　文件追加一行后，工作区多了哪些内容？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -pl 08_后端开发工具/02_Git暂存区 compile exec:exec -Dlesson.main=learn.c08.s02.示例01_状态列拆分
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 08_后端开发工具/02_Git暂存区 test exec:exec
~~~

1. **未跟踪。** 默认案例先显示 ??。为了亲自验证，先完成上面的编译，再从项目根目录把下面整个子 shell 作为一个单元运行。每次 show 都会把 Git 的实际输出传给 Java。
2. **首次暂存。** git add 将第一行内容写入暂存区，第一列为 A，第二列为空格。程序用方括号把空格包起来。

~~~sh
(
  set -eu
  unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_COMMON_DIR
  classes="$PWD/08_后端开发工具/02_Git暂存区/target/classes"
  lab=$(mktemp -d)
  trap 'rm -rf -- "$lab"' EXIT
  cd "$lab"
  git init -q
  show() {
    java -cp "$classes" learn.c08.s02.暂存区分析 "$(git status --porcelain=v1 -- note.txt)"
  }
  echo one > note.txt
  show
  git add note.txt
  show
  echo two >> note.txt
  show
  git diff -- note.txt
  git diff --cached -- note.txt
)
~~~

3. **再次编辑。** 增加第二行后显示 AM。第一份 diff 只增加 two，第二份只增加 one。这说明下一次提交将包含暂存时的版本。退出子 shell 自动清理本次临时目录。

## 易错点与反例

对整行调用 trim 会丢掉开头有意义的空格。脚本只处理单个普通路径的记录，重命名、冲突以及特殊字符路径需要更完整的解析。不要将这个演示当成通用 Git 客户端。

## 递进练习

1. 在末尾括号前再次执行 git add note.txt 和 show。提示：留意第二列。验收时状态恢复到 A 后一个空格。
2. 再次暂存后分别运行两份 diff。提示：检查带加号的内容。验收时普通 diff 无输出，缓存差异里有 one 和 two 两行。

[官方参考 · Git 暂存区](https://git-scm.com/docs/git-status)
