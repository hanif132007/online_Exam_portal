import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class OnlineExamApp extends JFrame {
    DatabaseManager db;
    int userId;
    int score = 0;
    ResultSet questions;

    JLabel lblQuestion;
    JRadioButton optA, optB, optC, optD;
    ButtonGroup optionsGroup;
    JButton btnNext;
    String correctAnswer;

    public OnlineExamApp() {
        setTitle("Online Exam System");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        showLoginScreen();
    }

    private void showLoginScreen() {
        getContentPane().removeAll();
        setLayout(new GridLayout(4, 2, 10, 10));

        JLabel lblUser = new JLabel("Username:");
        JTextField txtUser = new JTextField();
        JLabel lblPass = new JLabel("Password:");
        JPasswordField txtPass = new JPasswordField();
        JButton btnLogin = new JButton("Login");

        add(lblUser); add(txtUser);
        add(lblPass); add(txtPass);
        add(new JLabel()); add(btnLogin);

        btnLogin.addActionListener(e -> {
            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());
            try {
                db = new DatabaseManager();
                if (db.validateUser(user, pass)) {
                    userId = db.getUserId(user);
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    startExam();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials!");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        revalidate();
        repaint();
    }

    private void startExam() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        lblQuestion = new JLabel();
        lblQuestion.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblQuestion, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1));
        optA = new JRadioButton();
        optB = new JRadioButton();
        optC = new JRadioButton();
        optD = new JRadioButton();

        optionsGroup = new ButtonGroup();
        optionsGroup.add(optA);
        optionsGroup.add(optB);
        optionsGroup.add(optC);
        optionsGroup.add(optD);

        optionsPanel.add(optA);
        optionsPanel.add(optB);
        optionsPanel.add(optC);
        optionsPanel.add(optD);

        add(optionsPanel, BorderLayout.CENTER);

        btnNext = new JButton("Next");
        add(btnNext, BorderLayout.SOUTH);

        try {
            questions = db.getQuestions();
            if (questions.next()) showQuestion();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        btnNext.addActionListener(e -> {
            checkAnswer();
            try {
                if (questions.next()) showQuestion();
                else finishExam();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        revalidate();
        repaint();
    }

    private void showQuestion() throws SQLException {
        lblQuestion.setText("Q" + questions.getInt("q_id") + ": " + questions.getString("question_text"));
        optA.setText("A. " + questions.getString("option_a"));
        optB.setText("B. " + questions.getString("option_b"));
        optC.setText("C. " + questions.getString("option_c"));
        optD.setText("D. " + questions.getString("option_d"));
        correctAnswer = questions.getString("correct_option");
        optionsGroup.clearSelection();
    }

    private void checkAnswer() {
        String selected = "";
        if (optA.isSelected()) selected = "A";
        else if (optB.isSelected()) selected = "B";
        else if (optC.isSelected()) selected = "C";
        else if (optD.isSelected()) selected = "D";
        if (selected.equalsIgnoreCase(correctAnswer)) score++;
    }

    private void finishExam() {
        try {
            db.saveResult(userId, score);
            JOptionPane.showMessageDialog(this, "Exam Completed! Your Score: " + score);
            db.closeConnection();
            System.exit(0);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OnlineExamApp().setVisible(true));
    }
}
