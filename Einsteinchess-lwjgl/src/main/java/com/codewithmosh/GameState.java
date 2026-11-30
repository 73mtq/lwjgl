package com.codewithmosh;

import java.util.*;
public class GameState {
    // 游戏数据
    public int[][] data = new int[5][5];
    public int[][] data1 = new int[5][5]; // 可移动棋子标记
    public int[][] data3 = new int[5][5]; // AI推荐移动
    public int[][] data4 = new int[5][5]; // 悔棋备份
    public int[] life = new int[13]; // 棋子存活状态
    public int[] life1 = new int[13]; // 悔棋备份
    public int[] appear = new int[13]; // 棋子是否出现

    // 游戏状态变量
    public int state = 0; // 0:摆棋, 1:红方, 2:蓝方, 3:掷骰子
    public int start = 1; // 摆棋进度
    public int shaizi = 0; // 骰子点数
    public int jushu = 1; // 局数
    public int jiou = 1; // 奇偶数(决定先手)
    public int jiou1; // 悔棋备份
    public int aipattern = 1; // 游戏模式
    public int redai = 0, blueai = 0; // AI设置
    public int v = 0; // 胜利状态
    public int p = 0; // 摆棋错误标记
    public int b = 0; // 当前选中棋子
    public int x = 0, y = 0, xx = 0, yy = 0; // 坐标
    public int t = 1; // 点击状态
    public int uuu = 0; // AI标记

    // AI算法
    private UCT uct;

    public GameState() {
        initData();
        uct = new UCT();
    }

    public void initData() {
        // 初始化棋盘
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                data[i][j] = 0;
                data1[i][j] = 0;
            }
        }

        // 初始化棋子状态
        for (int i = 1; i < 13; i++) {
            life[i] = 1;
            appear[i] = 0;
        }

        state = 0;
        start = 1;
        v = 0;
        p = 0;
        shaizi = 0;
        uuu = 0;
    }

    public void update() {
        // 更新游戏逻辑
        if (uuu == 1 && (state == 1 || state == 2)) {
            runAI();
        }

        // 检查胜利条件
        if (start >= 13) {
            v = checkVictory();
        }
    }

    private void runAI() {
        if ((state == 1 && redai == 1) || (state == 2 && blueai == 1)) {
            // 运行AI算法
            uct.search(50000, state);

            // 应用AI移动
            applyAIMove();

            state = 3; // 切换到掷骰子状态
            uuu = 0;
        }
    }

    private void applyAIMove() {
        // 找到AI推荐的移动并应用
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (data[i][j] != data3[i][j]) {
                    if (data[i][j] != 0 && data3[i][j] == 0) {
                        // 移动起点
                        x = j;
                        y = i;
                    } else if (data[i][j] == 0 && data3[i][j] != 0) {
                        // 移动终点
                        xx = j;
                        yy = i;

                        // 执行移动
                        if (data[yy][xx] > 0 && data[yy][xx] < 13) {
                            life[data[yy][xx]] = 0;
                        }
                        data[yy][xx] = data[y][x];
                        data[y][x] = 0;
                        break;
                    }
                }
            }
        }
    }

    public void rollDice() {
        Random r = new Random();
        shaizi = r.nextInt(6) + 1;

        // 备份当前状态用于悔棋
        for (int i = 0; i < 5; i++) {
            data4[i] = data[i].clone();
        }
        life1 = life.clone();
        jiou1 = jiou - 1;

        // 切换玩家
        if (jiou % 2 == 1) {
            state = 1;
            jiou++;
        } else {
            state = 2;
            jiou++;
        }

        uuu = 1;
        t = 1;

        // 清除可移动标记
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                data1[i][j] = 0;
            }
        }

        // 标记可移动的棋子
        markMovablePieces();
    }

    private void markMovablePieces() {
        int pieceType = (state == 1) ? shaizi : shaizi + 6;

        // 查找可移动的棋子
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (data[i][j] == pieceType && life[pieceType] == 1) {
                    data1[i][j] = pieceType;
                    b = pieceType;
                    appear[pieceType] = 1;
                }
            }
        }
    }

    public boolean placePiece(int x, int y) {
        if (start < 13 && data[y][x] == 0) {
            data[y][x] = start;
            if (start == 12) {
                state = 3;
                p = judge();
            }
            start++;
            return true;
        }
        return false;
    }

    public boolean movePiece(int fromX, int fromY, int toX, int toY) {
        // 检查是否是合法移动
        if (data[fromY][fromX] <= 0 || data[fromY][fromX] >= 13) {
            return false; // 无效的起始位置
        }

        // 检查是否是当前玩家的棋子
        int currentPiece = data[fromY][fromX];
        if ((state == 1 && (currentPiece > 6 || currentPiece <= 0)) ||
                (state == 2 && (currentPiece <= 6 || currentPiece > 12))) {
            return false; // 不是当前玩家的棋子
        }

        // 检查移动的合法性
        if (!isValidMove(fromX, fromY, toX, toY)) {
            return false;
        }

        // 执行移动
        if (data[toY][toX] > 0 && data[toY][toX] < 13) {
            // 如果目标位置有棋子，则吃掉
            life[data[toY][toX]] = 0;
        }

        data[toY][toX] = data[fromY][fromX];
        data[fromY][fromX] = 0;

        // 切换到掷骰子状态
        state = 3;
        return true;
    }

    private boolean isValidMove(int fromX, int fromY, int toX, int toY) {
        // 检查移动是否在棋盘范围内
        if (toX < 0 || toX >= 5 || toY < 0 || toY >= 5) {
            return false;
        }

        // 检查是否是当前可移动的棋子
        if (data1[fromY][fromX] == 0) {
            return false;
        }

        // 检查目标位置是否是自己的棋子
        int targetPiece = data[toY][toX];
        if (targetPiece > 0 && targetPiece < 13) {
            if ((state == 1 && targetPiece <= 6) ||
                    (state == 2 && targetPiece > 6)) {
                return false; // 不能吃自己的棋子
            }
        }

        // 检查移动距离（棋子只能移动一格）
        int dx = Math.abs(toX - fromX);
        int dy = Math.abs(toY - fromY);

        return (dx <= 1 && dy <= 1) && !(dx == 0 && dy == 0);
    }

    public int judge() {
        // 检查摆棋是否合法
        int redCount = 0;
        int blueCount = 0;

        // 计算红蓝双方棋子数量
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                int piece = data[i][j];
                if (piece > 0 && piece <= 6) {
                    redCount++;
                } else if (piece > 6 && piece <= 12) {
                    blueCount++;
                }
            }
        }

        // 检查棋子数量是否符合规则
        if (redCount != 6 || blueCount != 6) {
            return 1; // 摆棋错误
        }

        return 0; // 摆棋正确
    }

    public int checkVictory() {
        boolean redAlive = false;
        boolean blueAlive = false;

        // 检查双方是否还有棋子存活
        for (int i = 1; i <= 6; i++) {
            if (life[i] == 1) {
                redAlive = true;
                break;
            }
        }

        for (int i = 7; i <= 12; i++) {
            if (life[i] == 1) {
                blueAlive = true;
                break;
            }
        }

        if (!redAlive) {
            return 2; // 蓝方胜利
        } else if (!blueAlive) {
            return 1; // 红方胜利
        }

        return 0; // 游戏继续
    }

    public void undoMove() {
        // 恢复上一步的状态
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                data[i][j] = data4[i][j];
            }
        }

        // 恢复棋子生命状态
        for (int i = 1; i < 13; i++) {
            life[i] = life1[i];
        }

        // 恢复游戏状态
        jiou = jiou1 + 1;
        state = 3; // 回到掷骰子状态
    }

    public void resetGame() {
        initData();
        jushu++;
    }

    public void toggleAI(int side) {
        if (side == 1) {
            redai = 1 - redai; // 切换红方AI
        } else if (side == 2) {
            blueai = 1 - blueai; // 切换蓝方AI
        }
    }

    public void setAIPattern(int pattern) {
        aipattern = pattern;
        if (uct != null) {
            uct.setPattern(pattern);
        }
    }
}
