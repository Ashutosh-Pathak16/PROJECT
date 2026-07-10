import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class AdvancedCalculatorGUI extends JFrame implements ActionListener {

    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private JTextField basicDisplay, sciDisplay;
    private double num1 = 0, num2 = 0;
    private String operator = "";
    private boolean isOperatorClicked = false;
    private JComboBox<String> fromUnitBox, toUnitBox;
    private JTextField convertInput, convertOutput;

    public AdvancedCalculatorGUI() {
        setTitle("Advanced Suite Calculator");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnBasic = new JButton("Basic");
        JButton btnSci = new JButton("Scientific");
        JButton btnUnit = new JButton("Conversions");

        btnBasic.addActionListener(e -> cardLayout.show(mainContentPanel, "Basic"));
        btnSci.addActionListener(e -> cardLayout.show(mainContentPanel, "Scientific"));
        btnUnit.addActionListener(e -> cardLayout.show(mainContentPanel, "Unit"));

        navBar.add(btnBasic);
        navBar.add(btnSci);
        navBar.add(btnUnit);
        add(navBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.add(createBasicPanel(), "Basic");
        mainContentPanel.add(createScientificPanel(), "Scientific");
        mainContentPanel.add(createUnitPanel(), "Unit");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createBasicPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        basicDisplay = new JTextField();
        basicDisplay.setFont(new Font("Arial", Font.BOLD, 22));
        basicDisplay.setHorizontalAlignment(JTextField.RIGHT);
        basicDisplay.setEditable(false);
        panel.add(basicDisplay, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 4, 5, 5));
        String[] keys = {"7", "8", "9", "/", "4", "5", "6", "*", "1", "2", "3", "-", "+", ".", "0", "=", "C"};
        for (String k : keys) {
            JButton btn = new JButton(k);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.addActionListener(this);
            grid.add(btn);
        }
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createScientificPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        sciDisplay = new JTextField();
        sciDisplay.setFont(new Font("Arial", Font.BOLD, 22));
        sciDisplay.setHorizontalAlignment(JTextField.RIGHT);
        sciDisplay.setEditable(false);
        panel.add(sciDisplay, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 10, 10));
        JButton btnSqrt = new JButton("√ (Square Root)");
        JButton btnPow = new JButton("x^y (Power)");
        JButton btnLog = new JButton("log10");
        JButton btnClear = new JButton("Clear");
        JButton btnEquals = new JButton("=");
        
        JPanel numPad = new JPanel(new FlowLayout());
        JLabel infoLabel = new JLabel("Use Basic Panel for complex multi-digit typing, or input below:");
        JTextField simpleInput = new JTextField(10);
        simpleInput.setFont(new Font("Arial", Font.PLAIN, 16));
        numPad.add(infoLabel);
        numPad.add(simpleInput);

        btnSqrt.addActionListener(e -> {
            try {
                double val = Double.parseDouble(sciDisplay.getText().isEmpty() ? simpleInput.getText() : sciDisplay.getText());
                sciDisplay.setText(val < 0 ? "Error" : String.valueOf(Math.sqrt(val)));
            } catch (NumberFormatException ex) { sciDisplay.setText("Error"); }
        });

        btnPow.addActionListener(e -> {
            try {
                num1 = Double.parseDouble(sciDisplay.getText().isEmpty() ? simpleInput.getText() : sciDisplay.getText());
                operator = "^";
                sciDisplay.setText("");
                simpleInput.setText("");
            } catch (NumberFormatException ex) { sciDisplay.setText("Error"); }
        });

        btnLog.addActionListener(e -> {
            try {
                double val = Double.parseDouble(sciDisplay.getText().isEmpty() ? simpleInput.getText() : sciDisplay.getText());
                sciDisplay.setText(val <= 0 ? "Error" : String.valueOf(Math.log10(val)));
            } catch (NumberFormatException ex) { sciDisplay.setText("Error"); }
        });

        btnEquals.addActionListener(e -> {
            try {
                if (operator.equals("^")) {
                    num2 = Double.parseDouble(simpleInput.getText().isEmpty() ? "0" : simpleInput.getText());
                    double res = Math.pow(num1, num2);
                    sciDisplay.setText(String.valueOf(res));
                    operator = "";
                }
            } catch (NumberFormatException ex) { sciDisplay.setText("Error"); }
        });

        btnClear.addActionListener(e -> {
            sciDisplay.setText("");
            simpleInput.setText("");
        });

        grid.add(btnSqrt);
        grid.add(btnPow);
        grid.add(btnLog);
        grid.add(btnEquals);
        grid.add(btnClear);
        
        JPanel lowerContainer = new JPanel(new BorderLayout());
        lowerContainer.add(numPad, BorderLayout.NORTH);
        lowerContainer.add(grid, BorderLayout.CENTER);
        
        panel.add(lowerContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUnitPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] currencies = {"USD", "EUR", "GBP"};
        fromUnitBox = new JComboBox<>(currencies);
        toUnitBox = new JComboBox<>(currencies);
        convertInput = new JTextField();
        convertOutput = new JTextField();
        convertOutput.setEditable(false);
        JButton btnConvert = new JButton("Convert");

        panel.add(new JLabel("From Currency:"));
        panel.add(fromUnitBox);
        panel.add(new JLabel("To Currency:"));
        panel.add(toUnitBox);
        panel.add(new JLabel("Amount:"));
        panel.add(convertInput);
        panel.add(new JLabel("Result:"));
        panel.add(convertOutput);
        panel.add(new JLabel("")); 
        panel.add(btnConvert);

        btnConvert.addActionListener(e -> performConversion());

        return panel;
    }

    private void performConversion() {
        try {
            double amount = Double.parseDouble(convertInput.getText());
            String from = (String) fromUnitBox.getSelectedItem();
            String to = (String) toUnitBox.getSelectedItem();

            double usdToEur = 0.92;
            double usdToGbp = 0.78;
            double amountInUSD;
            
            switch (from) {
                case "EUR": amountInUSD = amount / usdToEur; break;
                case "GBP": amountInUSD = amount / usdToGbp; break;
                default: amountInUSD = amount; break;
            }

            double result;
            switch (to) {
                case "EUR": result = amountInUSD * usdToEur; break;
                case "GBP": result = amountInUSD * usdToGbp; break;
                default: result = amountInUSD; break;
            }

            convertOutput.setText(String.format("%.2f", result));
        } catch (NumberFormatException ex) {
            convertOutput.setText("Invalid Input");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("0123456789.".contains(cmd)) {
            if (isOperatorClicked) {
                basicDisplay.setText("");
                isOperatorClicked = false;
            }
        
            if (cmd.equals(".") && basicDisplay.getText().contains(".")) {
                return;
            }
            basicDisplay.setText(basicDisplay.getText() + cmd);
        } else if (cmd.equals("C")) {
            basicDisplay.setText("");
            num1 = num2 = 0;
            operator = "";
        } else if ("+-*/".contains(cmd)) {
            try {
                num1 = Double.parseDouble(basicDisplay.getText());
                operator = cmd;
                isOperatorClicked = true;
            } catch (NumberFormatException ex) {
                basicDisplay.setText("Error");
            }
        } else if (cmd.equals("=")) {
            try {
                num2 = Double.parseDouble(basicDisplay.getText());
                double res;
                switch (operator) {
                    case "+": res = num1 + num2; break;
                    case "-": res = num1 - num2; break;
                    case "*": res = num1 * num2; break;
                    case "/": res = num2 != 0 ? num1 / num2 : 0; break;
                    default: res = num2; break;
                }
                basicDisplay.setText(String.valueOf(res));
                operator = "";
            } catch (NumberFormatException ex) {
                basicDisplay.setText("Error");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedCalculatorGUI().setVisible(true));
    }
}