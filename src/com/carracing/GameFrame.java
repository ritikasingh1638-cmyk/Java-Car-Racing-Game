package com.carracing;

import javax.swing.*;

public class GameFrame extends JFrame {

    GameFrame() {

        add(new GamePanel());

        pack();

        setTitle("Car Racing Game");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setResizable(false);

        setLocationRelativeTo(null);

        setVisible(true);
    }

    public static void main(String[] args) {

        new GameFrame();
    }
}