package com.codewithmosh;

import java.util.List;

/**
 * 玩家类
 * 负责管理玩家的棋子和游戏逻辑
 */
public class Player {
    private String name; // 玩家名称
    private List<ChessPiece> pieces; // 玩家棋子列表
    private ChessBoard board; // 棋盘引用

    /**
     * 构造函数
     */
    public Player(String name, ChessBoard board) {
        this.name = name;
        this.board = board;
    }

    /**
     * 获取可移动的棋子
     */
    public ChessPiece getMovablePiece(int diceValue) {
        if (diceValue < 1 || diceValue > 6) return null;

        // 获取对应编号的棋子（注意列表索引从0开始）
        if (pieces.size() >= diceValue && pieces.get(diceValue - 1).isActive()) {
            return pieces.get(diceValue - 1);
        }
        return null;
    }


    /**
     * 移动棋子
     */
    public boolean movePiece(int diceValue, int newX, int newY) {
        ChessPiece piece = getMovablePiece(diceValue);
        if (piece == null) return false;

        // 检查目标位置是否在棋盘范围内
        if (newX < 0 || newX >= board.getSize() || newY < 0 || newY >= board.getSize()) {
            System.out.println("移动超出棋盘范围！");
            return false;
        }

        // 检查目标位置是否有敌方棋子并进行捕获
        ChessPiece targetPiece = board.getPieceAt(newX, newY);
        if (targetPiece != null && !pieces.contains(targetPiece)) {
            System.out.println(name + " 捕获了对方棋子！");
            targetPiece.setActive(false); // 将敌方棋子标记为不活跃
        }

        // 移动棋子
        piece.setPosition(newX, newY);
        board.updatePiecePosition(piece);

        System.out.println(name + " 移动了棋子到 (" + newX + ", " + newY + ")");
        return true;
    }


    public String getName() {
        return name;
    }

    public boolean hasWon() {
        // 简单胜利条件：所有敌方棋子被吃掉
        for (ChessPiece piece : board.getAllPieces()) {
            if (!pieces.contains(piece)) {
                if (piece.isActive()) {
                    return false; // 还有敌方棋子存活
                }
            }
        }
        return true;
    }


    public boolean hasActivePieces() {
        for (ChessPiece piece : pieces) {
            if (piece.isActive()) return true;
        }
        return false;
    }


    public void renderPieces() {
        for (ChessPiece piece : pieces) {
            if (piece.isActive()) {
                piece.render();
            }
        }
    }

}
