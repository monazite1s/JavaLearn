#!/usr/bin/env python3
"""在任意目录运行，仅读取项目。--reports 还会核对完整构建留下的测试报告。"""
import argparse
import re
from collections import Counter
from pathlib import Path
from urllib.parse import unquote, urlsplit
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parent.parent


def pom(folder):
    return ElementTree.parse(folder / "pom.xml").getroot()


def main():
    parser = argparse.ArgumentParser(description="核对课程导航、模块和 Java 入口")
    parser.add_argument("--reports", action="store_true", help="还要求各小节的测试报告齐全且全部通过")
    args = parser.parse_args()
    issues = []
    modules = set()
    lessons = 0
    tests = 0
    links = 0
    entries = 0
    lesson_counts = Counter()
    test_counts = Counter()
    examples = 0

    def check(ok, file, message):
        if not ok:
            issues.append(f"{file.relative_to(ROOT)}　{message}")

    def visit(folder):
        nonlocal lessons, tests, entries, examples
        if folder in modules:
            issues.append(f"{folder.name} 重复登记")
            return
        modules.add(folder)
        project = pom(folder)
        for module in project.findall("./{*}modules/{*}module"):
            child = (folder / module.text).resolve()
            if ROOT not in child.parents or not (child / "pom.xml").is_file():
                issues.append(f"{folder.name} 找不到有效子模块 {module.text}")
                continue
            visit(child)

        # 聚合项目和公共库无需 main。小节使用“章/节”两级编号目录。
        if len(folder.relative_to(ROOT).parts) != 2 or not re.match(r"^\d\d_", folder.name):
            return
        lessons += 1
        lesson_counts[folder.parent] += 1
        source = folder / "src/main/java"
        page = folder / "README.md"
        body = ""
        check(page.is_file(), folder, "缺少小节说明")
        if page.is_file():
            body = page.read_text(encoding="utf-8")
            check("https://" in body, page, "未注明资料链接")
            check(any(w in body for w in ("练习", "自测")), page, "未找到练习")
        chapter = folder.parent / "README.md"
        check(chapter.exists() and folder.name in chapter.read_text(encoding="utf-8"), folder, "缺少章内导航")
        name = project.findtext("./{*}properties/{*}lesson.main", "")
        entry = source.joinpath(*name.split(".")).with_suffix(".java")
        check(bool(name) and entry.is_file(), folder, "POM 的 lesson.main 无对应源码")
        # 运行.sh 用“章号 节号 实验号”定位入口。即使 Maven 通过，重复编号也会让它无法选择。
        demo_folder = source / "learn" / ("c" + folder.parent.name[:2]) / ("s" + folder.name[:2])
        demos = sorted(source.rglob("示例*.java"))
        examples += len(demos)
        for number, demo in enumerate(demos, 1):
            check(demo.parent == demo_folder and demo.name.startswith(f"示例{number:02d}_"),
                  demo, f"脚本预期路径为 {demo_folder.relative_to(folder)}/示例{number:02d}_*.java")
            check(f"]({demo.relative_to(folder).as_posix()})" in body, page, f"缺少源码链接 {demo.name}")
        for java in source.rglob("*.java"):
            text = java.read_text(encoding="utf-8")
            package = ".".join(java.parent.relative_to(source).parts)
            check(f"package {package};" in text, java, "包名和目录不一致")
            if java == entry or java.name.startswith("示例"):
                check(bool(re.search(r"\bpublic\s+static\s+void\s+main\s*\(", text)), java, "缺少 main 方法")
                entries += 1

        test_src = list((folder / "src/test/java").rglob("*测试.java"))
        check(test_src, folder, "未找到测试源码")
        if args.reports:
            reports = list((folder / "target/surefire-reports").glob("TEST-*.xml"))
            check(reports, folder, "未找到测试报告，请先执行完整构建")
            for report in reports:
                suite = ElementTree.parse(report).getroot()
                total = int(suite.get("tests", "0"))
                tests += total
                test_counts[folder.parent] += total
                check(total > 0 and all(int(suite.get(k, "0")) == 0 for k in ("errors", "failures", "skipped")),
                      report, "测试为空或存在失败、错误、跳过")

    visit(ROOT)
    if args.reports:
        overview = ROOT / "README.md"
        index = overview.read_text(encoding="utf-8")
        for folder, count in lesson_counts.items():
            row = next((line for line in index.splitlines() if f"]({folder.name}/README.md)" in line
                        and line.startswith("|")), "")
            expected = f"{count} 节 / {test_counts[folder]} 项测试"
            check(f"· {expected} |" in row, overview, f"{folder.name} 的进度应为 {expected}")
        for count, label in [(lessons, "个小节"), (len(modules), "个 Maven 模块"),
                             (examples, "个编号示例"), (tests, "项测试通过")]:
            check(re.search(rf"(?<!\d){count} {label}", index), overview, f"请核实总计 {count} {label}")
    for path in ROOT.rglob("pom.xml"):
        if "target" not in path.parts:
            check(path.parent in modules, path, "没有在父项目中登记")
    for page in ROOT.rglob("*.md"):
        if "target" in page.parts:
            continue
        for ref in re.findall(r"\]\(([^)]+)\)", page.read_text(encoding="utf-8")):
            location = urlsplit(ref)
            if location.scheme or not location.path:
                continue
            links += 1
            check((page.parent / unquote(location.path)).exists(), page, f"链接失效 {ref}")

    print(f"含根项目 {len(modules)} 个 Maven 模块，{lessons} 个小节，"
          f"{entries - examples} 个小节入口，{examples} 个编号示例，{links} 个本地链接")
    if args.reports:
        print(f"读取 {tests} 项测试结果。这里只读取现有报告，请先运行 clean verify 确保结果对应当前代码。")
    if issues:
        raise SystemExit("\n".join(issues))
    print("核对通过")


if __name__ == "__main__":
    main()
