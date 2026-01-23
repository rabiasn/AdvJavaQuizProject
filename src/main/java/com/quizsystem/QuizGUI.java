package com.quizsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class QuizGUI extends JFrame {
    private IQuiz<String> quiz;
    private int currentQuestionIndex = 0;
    private JLabel questionLabel;
    private JPanel answersPanel;
    private JLabel statusLabel;
    private JButton nextButton;

    public QuizGUI(IQuiz<String> quiz) {
        this.quiz = quiz;

        setTitle("Quiz System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top: Question
        questionLabel = new JLabel("Question goes here", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        questionLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(questionLabel, BorderLayout.NORTH);

        // Center: Answers
        answersPanel = new JPanel();
        answersPanel.setLayout(new GridLayout(0, 1, 10, 10));
        answersPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        add(answersPanel, BorderLayout.CENTER);

        // Bottom: Status and Next
        JPanel bottomPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        nextButton = new JButton("Next Question");
        nextButton.setEnabled(false);
        nextButton.addActionListener(e -> nextQuestion());

        bottomPanel.add(statusLabel, BorderLayout.CENTER);
        bottomPanel.add(nextButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        displayQuestion();
        setVisible(true);
    }

    private void displayQuestion() {
        if (currentQuestionIndex < quiz.getQuestions().size()) {
            IQuestion<String> q = quiz.getQuestions().get(currentQuestionIndex);
            questionLabel
                    .setText("<html><body style='width: 300px; text-align: center'>" + q.getText() + "</body></html>");

            answersPanel.removeAll();
            List<IAnswer<String>> answers = q.getAnswers();
            for (IAnswer<String> answer : answers) {
                JButton answerButton = new JButton(answer.getText());
                answerButton.setFont(new Font("Arial", Font.PLAIN, 14));
                answerButton.addActionListener(new AnswerListener(answer, answerButton));
                answersPanel.add(answerButton);
            }

            statusLabel.setText(" ");
            statusLabel.setForeground(Color.BLACK);
            nextButton.setEnabled(false);

            answersPanel.revalidate();
            answersPanel.repaint();
        } else {
            showSummary();
        }
    }

    private void nextQuestion() {
        currentQuestionIndex++;
        displayQuestion();
    }

    private void showSummary() {
        questionLabel.setText("Quiz Completed!");
        answersPanel.removeAll();
        statusLabel.setText("");
        nextButton.setEnabled(false);
        answersPanel.revalidate();
        answersPanel.repaint();
        JOptionPane.showMessageDialog(this, "You have finished the quiz!");
    }

    private class AnswerListener implements ActionListener {
        private IAnswer<String> answer;
        private JButton sourceButton;

        public AnswerListener(IAnswer<String> answer, JButton sourceButton) {
            this.answer = answer;
            this.sourceButton = sourceButton;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (answer.isCorrect()) {
                statusLabel.setText("Correct!");
                statusLabel.setForeground(new Color(0, 150, 0));
                sourceButton.setBackground(Color.GREEN);
            } else {
                statusLabel.setText("Wrong!");
                statusLabel.setForeground(Color.RED);
                sourceButton.setBackground(Color.RED);
            }

            for (Component comp : answersPanel.getComponents()) {
                if (comp instanceof JButton) {
                    comp.setEnabled(false);
                }
            }
            nextButton.setEnabled(true);
        }
    }
}
