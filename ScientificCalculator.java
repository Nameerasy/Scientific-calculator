import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ModernCalculator extends JFrame implements ActionListener {

    JTextField display;
    String expression = "";

    Color bgColor = new Color(30, 30, 30);
    Color btnColor = new Color(50, 50, 50);
    Color operatorColor = new Color(255, 149, 0);
    Color equalColor = new Color(0, 200, 150);

    ModernCalculator() {
        setTitle("Modern Calculator");
        setSize(380, 580);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(bgColor);

        // DISPLAY
        display = new JTextField();
        display.setFont(new Font("Segoe UI", Font.BOLD, 28));
        display.setForeground(Color.WHITE);
        display.setBackground(new Color(20, 20, 20));
        display.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);

        add(display, BorderLayout.NORTH);

        // PANEL
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(7, 4, 10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String buttons[] = {
                "C", "(", ")", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", "%",
                "√", "x²", "1/x", "π",
                "sin", "cos", "tan", "log"
        };

        for (String text : buttons) {
            JButton btn = createStyledButton(text);
            panel.add(btn);
        }

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(btnColor);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Special colors
        if ("+-*/=%".contains(text)) {
            btn.setBackground(operatorColor);
        }

        if (text.equals("=")) {
            btn.setBackground(equalColor);
        }

        if (text.equals("C")) {
            btn.setBackground(new Color(200, 50, 50));
        }

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(btn.getBackground().brighter());
            }

            public void mouseExited(MouseEvent e) {
                if ("+-*/=%".contains(text)) {
                    btn.setBackground(operatorColor);
                } else if (text.equals("=")) {
                    btn.setBackground(equalColor);
                } else if (text.equals("C")) {
                    btn.setBackground(new Color(200, 50, 50));
                } else {
                    btn.setBackground(btnColor);
                }
            }
        });

        btn.addActionListener(this);
        return btn;
    }

    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {

                case "C":
                    expression = "";
                    display.setText("");
                    break;

                case "=":
                    display.setText(String.valueOf(eval(expression)));
                    expression = display.getText();
                    break;

                case "√":
                    expression += "Math.sqrt(";
                    break;

                case "x²":
                    expression += "^2";
                    break;

                case "1/x":
                    expression = "1/(" + expression + ")";
                    break;

                case "%":
                    expression += "/100";
                    break;

                case "π":
                    expression += Math.PI;
                    break;

                case "sin":
                    expression += "Math.sin(";
                    break;

                case "cos":
                    expression += "Math.cos(";
                    break;

                case "tan":
                    expression += "Math.tan(";
                    break;

                case "log":
                    expression += "Math.log10(";
                    break;

                default:
                    expression += cmd;
            }

            display.setText(expression);

        } catch (Exception ex) {
            display.setText("Error");
        }
    }

    // Expression Evaluator
    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());

                return x;
            }
        }.parse();
    }

    public static void main(String[] args) {
        new ModernCalculator();
    }
}