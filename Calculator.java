
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {

    private JTextField display;
    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewInput = true;

    private static final Color BG_COLOR       = new Color(28, 28, 30);
    private static final Color DISPLAY_BG     = new Color(44, 44, 46);
    private static final Color BTN_NUMBER     = new Color(58, 58, 60);
    private static final Color BTN_OPERATOR   = new Color(255, 159, 10);
    private static final Color BTN_FUNCTION   = new Color(72, 72, 74);
    private static final Color BTN_EQUALS     = new Color(255, 159, 10);
    private static final Color TEXT_WHITE     = new Color(255, 255, 255);
    private static final Color TEXT_DARK      = new Color(28, 28, 30);

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(0, 0));

        // --- Display ---
        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SF Pro Display", Font.PLAIN, 48));
        display.setBackground(DISPLAY_BG);
        display.setForeground(TEXT_WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        display.setPreferredSize(new Dimension(400, 110));
        add(display, BorderLayout.NORTH);

        // --- Button Grid ---
        JPanel panel = new JPanel(new GridLayout(5, 4, 8, 8));
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 16, 12));

        String[][] labels = {
                { "AC",  "+/-", "%",   "÷"  },
                { "7",   "8",   "9",   "×"  },
                { "4",   "5",   "6",   "−"  },
                { "1",   "2",   "3",   "+"  },
                { "0",   ".",   "⌫",   "="  }
        };

        for (String[] row : labels) {
            for (String label : row) {
                panel.add(makeButton(label));
            }
        }

        add(panel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton makeButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SF Pro Display", Font.PLAIN, 22));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this);

        Color bg, fg;
        switch (label) {
            case "AC": case "+/-": case "%": case "⌫":
                bg = BTN_FUNCTION; fg = TEXT_WHITE; break;
            case "÷": case "×": case "−": case "+":
                bg = BTN_OPERATOR; fg = TEXT_DARK; break;
            case "=":
                bg = BTN_EQUALS; fg = TEXT_DARK; break;
            default:
                bg = BTN_NUMBER; fg = TEXT_WHITE;
        }

        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);

        // Rounded corners via UI override
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(btn.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 16, 16);
                g2.dispose();
                super.paint(g, c);
            }
            @Override
            protected void paintButtonPressed(Graphics g, AbstractButton b) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(btn.getBackground().darker());
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 16, 16);
                g2.dispose();
            }
        });

        btn.setPreferredSize(new Dimension(88, 72));
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        String current = display.getText();

        switch (cmd) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                if (startNewInput) { display.setText(cmd); startNewInput = false; }
                else if (!current.equals("0")) display.setText(current + cmd);
                else display.setText(cmd);
                break;

            case ".":
                if (startNewInput) { display.setText("0."); startNewInput = false; }
                else if (!current.contains(".")) display.setText(current + ".");
                break;

            case "AC":
                display.setText("0"); firstNumber = 0; operator = ""; startNewInput = true;
                break;

            case "⌫":
                if (!startNewInput && current.length() > 1)
                    display.setText(current.substring(0, current.length() - 1));
                else { display.setText("0"); startNewInput = true; }
                break;

            case "+/-":
                if (!current.equals("0")) {
                    if (current.startsWith("-")) display.setText(current.substring(1));
                    else display.setText("-" + current);
                }
                break;

            case "%":
                display.setText(formatResult(Double.parseDouble(current) / 100));
                startNewInput = true;
                break;

            case "÷": case "×": case "−": case "+":
                firstNumber = Double.parseDouble(current);
                operator = cmd;
                startNewInput = true;
                break;

            case "=":
                if (!operator.isEmpty()) {
                    double second = Double.parseDouble(current);
                    double result;
                    switch (operator) {
                        case "÷": result = second == 0 ? Double.NaN : firstNumber / second; break;
                        case "×": result = firstNumber * second; break;
                        case "−": result = firstNumber - second; break;
                        case "+": result = firstNumber + second; break;
                        default:  result = second;
                    }
                    display.setText(Double.isNaN(result) ? "Error" : formatResult(result));
                    operator = "";
                    startNewInput = true;
                }
                break;
        }
    }

    private String formatResult(double value) {
        if (value == (long) value) return String.valueOf((long) value);
        String s = String.format("%.10f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(Calculator::new);
    }
}