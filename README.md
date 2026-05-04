# Mini Compiler (Java)

一个面向（C 语言子集）的简化编译器前端实现。

本项目使用：
- ANTLR4 自动化实现词法分析（Lexer）
- 手写递归下降 Parser 构建 AST
- 手写语义分析（作用域符号表 + 语义错误检测）

## 功能特性

- 词法分析
  - 关键字：`int` `void` `if` `else` `while` `return`
  - 标识符、整数字面量、运算符、分隔符
  - 注释处理：`//`、`/* ... */`
  - 错误检测：非法字符、未闭合块注释
- 语法分析（手写 Parser）
  - 函数定义
  - 参数列表
  - 语句：块、变量声明、`if/else`、`while`、`return`、表达式语句、空语句
  - 表达式：赋值、逻辑、比较、算术、单目、函数调用
  - 语法错误恢复（同步到 `;` / `}` 等）
- 语义分析
  - 作用域管理（全局/函数/块）
  - 重复定义检查（函数/变量/参数）
  - 未定义符号检查（变量/函数）
  - 函数实参数量检查
  - `return` 返回类型一致性检查
  - 赋值左值合法性检查

## 技术栈

- Java 17
- Maven
- ANTLR4（仅 Lexer）
- JUnit 5

## 项目结构

```text
mini-compiler/
  src/main/antlr4/
    MiniCLexer.g4                # ANTLR4 词法规则
  src/main/java/com/minic/
    ast/                          # AST 节点定义
    cli/                          # 命令行入口
    core/                         # 编译主流程、结果对象、AST 打印
    diagnostic/                   # 诊断结构
    lexer/                        # 词法运行器（封装 ANTLR Lexer）
    parser/                       # 手写递归下降解析器
    semantic/                     # 语义分析器
    symbol/                       # 符号与作用域
  src/test/java/com/minic/
    LexerTest.java
    ParserTest.java
    SemanticTest.java
    IntegrationTest.java
  pom.xml
```

## 支持的语言子集

当前版本支持：
- 类型：`int`、`void`
- 控制流：`if/else`、`while`
- 函数：定义、调用
- 变量：局部变量声明、初始化、赋值
- 表达式：`+ - * / %`、关系与逻辑表达式

当前版本不支持：
- `for`
- `break/continue`
- 数组/指针
- 中间代码生成与后端

## 快速开始

### 1) 运行测试

在项目根目录执行：

```powershell
mvn clean test
```

如果本地 Maven 仓库有权限限制，可使用项目内仓库：

```powershell
mvn "-Dmaven.repo.local=.m2repo" clean test
```

### 2) 打包

```powershell
mvn clean package
```

### 3) 命令行运行

```powershell
java -jar target/mini-compiler-1.0.0.jar path/to/source.c --ast
```

参数说明：
- `path/to/source.c`：输入源文件
- `--ast`：输出 AST 摘要信息

## 诊断输出格式

编译器输出错误格式示例：

```text
[PARSER][PARSE_EXPECT] 3:10 Expected ';' after declaration
[SEMANTIC][SEM006] 5:7 Undefined variable: x
```

含义：
- 阶段：`LEXER` / `PARSER` / `SEMANTIC`
- 错误码：阶段内唯一代码
- 位置：`line:column`
- 消息：可读错误描述

## 示例

示例输入：

```c
int add(int a, int b) {
    return a + b;
}

int main() {
    int x = add(1, 2);
    if (x > 0) {
        return x;
    } else {
        return 0;
    }
}
```

## 后续可扩展方向

- 扩展语法：`for`、`break/continue`、数组
- 扩展语义：更完整类型系统与函数签名检查
- 增加 AST JSON 输出
- 增加 IR（如三地址码）生成


