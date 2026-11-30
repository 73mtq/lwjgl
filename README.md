# 爱恩斯坦棋 · LWJGL 版

> 状态：课程设计分支 · 最后提交 2025-07-15

用 LWJGL 3 重写的爱恩斯坦棋桌面版。棋盘 5×5，双方各 6 枚编号棋子；每回合掷骰子决定可以移动的棋子编号，棋子按固定方向前进，可以吃子。界面用 OpenGL 绘制，窗口与输入由 GLFW 管理。

## 目录结构

```
lwjgl/
└── Einsteinchess-lwjgl/
    ├── pom.xml                     Maven 配置（Java 17、LWJGL 3.3.6）
    └── src/main/java/com/codewithmosh/
        ├── ChessGame.java          对局入口：5×5 棋盘、掷骰、移动、吃子、胜负
        ├── Main.java               空白 GLFW 窗口示例，独立 main
        ├── GridRenderer.java       5×5 网格绘制示例，独立 main
        ├── ChessBoard.java         8×8 棋盘原型类，被 ChessGame 持有但主流程未使用
        ├── Player.java             玩家与棋盘引用
        ├── Dice.java               掷骰（主流程未使用）
        ├── GameState.java          从 Swing 版复制的状态类，内含 UCT（主流程未使用）
        └── ChessPiece.java         棋子
```

## 运行

需要 JDK 17 与可用的 OpenGL 环境。在 IDE 中运行 `com.codewithmosh.ChessGame` 的 `main`。

```bash
cd Einsteinchess-lwjgl
mvn -q compile
```

`pom.xml` 只声明依赖，没有配置可执行插件，命令行启动需要自行补 classpath。`Main` 与 `GridRenderer` 各自带 `main`，是早期窗口与网格的独立示例。

## 与 EinsteinChess 的关系

`EinsteinChess` 是 Swing 桌面版加网页演示，规则判定、UCT 搜索与机器学习材料更完整；本目录是同一棋类的图形库实验版本，主流程只实现了基本走子，`GameState` 与 `UCT` 是从 Swing 版复制过来但没有接进对局循环的代码。

## 已知限制

- 没有测试，规则边界依赖手工验证
- `ChessBoard` 的 8×8 结构与 `ChessGame` 的 5×5 棋盘不一致，属于中间状态
- 工作区当前有 4 个源文件与 4 个编译产物的未提交改动
