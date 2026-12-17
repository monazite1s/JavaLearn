#!/bin/sh
# 用两位数字选择课程。只允许执行项目里真实存在的类。
set -eu
cd "$(dirname "$0")/.."
for n do
    case "$n" in
        [0-9][0-9]) ;;
        *) echo '章号、节号和实验号均使用两位数字。' >&2; exit 2 ;;
    esac
done
whole_chapter=false
case "$#" in
    1) whole_chapter=true; set -- "$1"_*/*_*/pom.xml ;;
    2) set -- "$1"_*/"$2"_*/pom.xml ;;
    3)
        chapter=$1 section=$2 demo=$3
        set -- "$1"_*/"$2"_*/src/main/java/learn/c"$1"/s"$2"/示例"$3"_*.java
        if [ "$#" -ne 1 ] || [ ! -f "$1" ]; then
            echo "没有找到唯一的 示例$demo，请查看小节 README。" >&2
            exit 2
        fi
        file=${1##*/}
        module=${1%/src/main/java/*}
        exec mvn -ntp -am -pl "$module" "-Dlesson.main=learn.c$chapter.s$section.${file%.java}" compile exec:exec
        ;;
    *) echo "用法  sh 脚本/运行.sh 01 [02 [03]]" >&2; exit 2 ;;
esac
modules=''
for pom do
    # 有前端经验时默认跳过分支、循环和浏览器基础。显式给出节号仍可单独运行。
    if [ "$whole_chapter" = true ]; then
        case "$pom" in
            01_*/02_*/pom.xml|09_*/02_*/pom.xml) continue ;;
        esac
    fi
    if [ ! -f "$pom" ]; then
        echo "未找到可运行小节，请检查总目录中的编号和进度。" >&2
        exit 2
    fi
    modules="${modules:+$modules,}${pom%/pom.xml}"
done
exec mvn -ntp -am -pl "$modules" test exec:exec
