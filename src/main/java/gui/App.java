package gui;

import accounts.BankAccount;
import accounts.CreditAccount;
import accounts.SavingsAccount;
import exceptions.InsufficientFundsException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class App extends JFrame {

    private static final Color CLR_BG        = new Color(15,  20,  35);
    private static final Color CLR_PANEL     = new Color(24,  32,  54);
    private static final Color CLR_CARD      = new Color(30,  41,  70);
    private static final Color CLR_ACCENT    = new Color(56, 189, 248);
    private static final Color CLR_GREEN     = new Color(52, 211, 153);
    private static final Color CLR_RED       = new Color(248,  113, 113);
    private static final Color CLR_TEXT      = new Color(226, 232, 240);
    private static final Color CLR_SUBTEXT   = new Color(148, 163, 184);
    private static final Font  FONT_TITLE    = new Font("SansSerif", Font.BOLD,  22);
    private static final Font  FONT_HEADING  = new Font("SansSerif", Font.BOLD,  15);
    private static final Font  FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font  FONT_MONO     = new Font("Monospaced", Font.BOLD, 20);

    private BankAccount currentAccount;
    private DefaultTableModel tableModel;

    private JPanel   cardContainer;
    private CardLayout cardLayout;
    private static final String SCREEN_START   = "start";
    private static final String SCREEN_CREATE  = "create";
    private static final String SCREEN_BANKING = "banking";
    private static final String SCREEN_HISTORY = "history";

    private JLabel  lblBalance;
    private JLabel  lblOwner;
    private JLabel  lblType;
    private JTextField tfAmount;

    private JTable  historyTable;

    public App() {
        setTitle("BankApp");
        setSize(620, 520);
        setMinimumSize(new Dimension(560, 460));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CLR_BG);

        buildMenuBar();

        cardLayout    = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setBackground(CLR_BG);

        cardContainer.add(buildStartScreen(),   SCREEN_START);
        cardContainer.add(buildCreateScreen(),  SCREEN_CREATE);
        cardContainer.add(buildBankingScreen(), SCREEN_BANKING);
        cardContainer.add(buildHistoryScreen(), SCREEN_HISTORY);

        add(cardContainer);
        cardLayout.show(cardContainer, SCREEN_START);
        setVisible(true);
    }

    private void buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(CLR_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_CARD));

        JMenu menuFile = styledMenu("Plik");
        menuFile.setMnemonic(KeyEvent.VK_P);

        JMenuItem itemSave = styledMenuItem("Zapisz historie...");
        itemSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        itemSave.addActionListener(e -> saveHistoryToFile());

        JMenuItem itemExit = styledMenuItem("Zamknij");
        itemExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        itemExit.addActionListener(e -> System.exit(0));

        menuFile.add(itemSave);
        menuFile.addSeparator();
        menuFile.add(itemExit);

        JMenu menuNav = styledMenu("Widok");
        JMenuItem itemHome    = styledMenuItem("Strona glowna");
        JMenuItem itemHistory = styledMenuItem("Historia transakcji");
        itemHome.addActionListener(e -> {
            if (currentAccount != null) cardLayout.show(cardContainer, SCREEN_BANKING);
            else                        cardLayout.show(cardContainer, SCREEN_START);
        });
        itemHistory.addActionListener(e -> {
            if (currentAccount != null) cardLayout.show(cardContainer, SCREEN_HISTORY);
            else showError("Najpierw utwórz lub zaloguj sie na konto.");
        });
        menuNav.add(itemHome);
        menuNav.add(itemHistory);

        bar.add(menuFile);
        bar.add(menuNav);
        setJMenuBar(bar);
    }

    private JPanel buildStartScreen() {
        JPanel p = darkPanel(new BorderLayout(0, 0));
        p.setBorder(new EmptyBorder(60, 80, 60, 80));

        JPanel top = darkPanel(new BorderLayout());
        JLabel logo = new JLabel("🏦", JLabel.CENTER);
        logo.setFont(new Font("SansSerif", Font.PLAIN, 56));
        JLabel title = colorLabel("BankApp", FONT_TITLE, CLR_ACCENT);
        title.setHorizontalAlignment(JLabel.CENTER);
        JLabel sub = colorLabel("Twój osobisty symulator bankowy", FONT_BODY, CLR_SUBTEXT);
        sub.setHorizontalAlignment(JLabel.CENTER);

        JPanel titleBlock = darkPanel(new GridLayout(3, 1, 0, 6));
        titleBlock.add(logo);
        titleBlock.add(title);
        titleBlock.add(sub);
        top.add(titleBlock, BorderLayout.CENTER);

        JPanel btnPanel = darkPanel(new GridLayout(2, 1, 0, 14));
        btnPanel.setBorder(new EmptyBorder(40, 60, 0, 60));

        JButton btnCreate = accentButton("+ Otwórz nowe konto", CLR_ACCENT);
        btnCreate.addActionListener(e -> cardLayout.show(cardContainer, SCREEN_CREATE));

        JButton btnDemo = accentButton("Uruchom demo (SavingsAccount)", CLR_GREEN);
        btnDemo.addActionListener(e -> {
            currentAccount = new SavingsAccount("Demo User", 1001, 0.05);
            currentAccount.deposit(1000.0);
            addTableRow("Wplata", 1000.0, currentAccount.getBalance());
            refreshBankingScreen();
            cardLayout.show(cardContainer, SCREEN_BANKING);
        });

        btnPanel.add(btnCreate);
        btnPanel.add(btnDemo);

        p.add(top, BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private JTextField tfName, tfAccNum, tfRate;
    private JComboBox<String> cbType;

    private JPanel buildCreateScreen() {
        JPanel p = darkPanel(new BorderLayout(0, 20));
        p.setBorder(new EmptyBorder(40, 80, 40, 80));

        JLabel title = colorLabel("Otwórz nowe konto", FONT_TITLE, CLR_TEXT);
        title.setHorizontalAlignment(JLabel.CENTER);
        p.add(title, BorderLayout.NORTH);

        JPanel form = darkPanel(new GridLayout(8, 1, 0, 8));

        form.add(colorLabel("Imie i nazwisko:", FONT_BODY, CLR_SUBTEXT));
        tfName = styledField("np. Anna Kowalska");
        form.add(tfName);

        form.add(colorLabel("Numer konta:", FONT_BODY, CLR_SUBTEXT));
        tfAccNum = styledField("np. 1001");
        form.add(tfAccNum);

        form.add(colorLabel("Typ konta:", FONT_BODY, CLR_SUBTEXT));
        cbType = new JComboBox<>(new String[]{"Konto oszczednosciowe", "Konto kredytowe"});
        styleCombo(cbType);
        form.add(cbType);

        form.add(colorLabel("Oprocentowanie / Limit kredytu:", FONT_BODY, CLR_SUBTEXT));
        tfRate = styledField("np. 0.05 lub 5000");
        form.add(tfRate);

        p.add(form, BorderLayout.CENTER);

        JPanel btnRow = darkPanel(new GridLayout(1, 2, 12, 0));
        JButton btnBack   = ghostButton("← Wróc");
        JButton btnCreate = accentButton("Utwórz konto", CLR_ACCENT);

        btnBack.addActionListener(e -> cardLayout.show(cardContainer, SCREEN_START));
        btnCreate.addActionListener(e -> createAccount());

        btnRow.add(btnBack);
        btnRow.add(btnCreate);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private void createAccount() {
        String name = tfName.getText().trim();
        String accStr = tfAccNum.getText().trim();
        String rateStr = tfRate.getText().trim();

        if (name.isEmpty() || accStr.isEmpty() || rateStr.isEmpty()) {
            showError("Wypelnij wszystkie pola.");
            return;
        }
        int accNum;
        double rate;
        try {
            accNum = Integer.parseInt(accStr);
            rate   = Double.parseDouble(rateStr);
        } catch (NumberFormatException ex) {
            showError("Numer konta i oprocentowanie muszą być liczbami.");
            return;
        }

        tableModel.setRowCount(0);

        if (cbType.getSelectedIndex() == 0)
            currentAccount = new SavingsAccount(name, accNum, rate);
        else
            currentAccount = new CreditAccount(name, accNum, rate);

        refreshBankingScreen();
        cardLayout.show(cardContainer, SCREEN_BANKING);
    }

    private JPanel buildBankingScreen() {
        JPanel p = darkPanel(new BorderLayout(0, 16));
        p.setBorder(new EmptyBorder(28, 40, 28, 40));

        JPanel infoCard = new JPanel(new BorderLayout(0, 6));
        infoCard.setBackground(CLR_CARD);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_ACCENT, 1, true),
                new EmptyBorder(18, 24, 18, 24)
        ));

        lblOwner   = colorLabel("Wlasciciel: –", FONT_BODY,    CLR_SUBTEXT);
        lblType    = colorLabel("Typ: –",        FONT_BODY,    CLR_SUBTEXT);
        lblBalance = colorLabel("0.00 PLN",      FONT_MONO,    CLR_GREEN);
        lblBalance.setHorizontalAlignment(JLabel.RIGHT);

        JPanel infoLeft = darkPanel(new GridLayout(2, 1, 0, 4));
        infoLeft.setBackground(CLR_CARD);
        infoLeft.add(lblOwner);
        infoLeft.add(lblType);
        infoCard.add(infoLeft,  BorderLayout.WEST);
        infoCard.add(lblBalance, BorderLayout.EAST);
        p.add(infoCard, BorderLayout.NORTH);

        JPanel opPanel = darkPanel(new BorderLayout(0, 10));

        JLabel amtLabel = colorLabel("Kwota operacji (PLN):", FONT_HEADING, CLR_TEXT);
        tfAmount = styledField("0.00");
        tfAmount.setFont(new Font("Monospaced", Font.PLAIN, 16));
        opPanel.add(amtLabel,  BorderLayout.NORTH);
        opPanel.add(tfAmount,  BorderLayout.CENTER);

        JPanel btnGrid = darkPanel(new GridLayout(2, 2, 10, 10));
        btnGrid.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnDeposit  = accentButton("+ Wplata",   CLR_GREEN);
        JButton btnWithdraw = accentButton("– Wyplata",  CLR_RED);
        JButton btnHistory  = ghostButton("📋 Historia");
        JButton btnLogout   = ghostButton("⬅ Wróc");

        btnDeposit.addActionListener(e  -> doDeposit());
        btnWithdraw.addActionListener(e -> doWithdraw());
        btnHistory.addActionListener(e  -> cardLayout.show(cardContainer, SCREEN_HISTORY));
        btnLogout.addActionListener(e   -> {
            currentAccount = null;
            tableModel.setRowCount(0);
            cardLayout.show(cardContainer, SCREEN_START);
        });

        btnGrid.add(btnDeposit);
        btnGrid.add(btnWithdraw);
        btnGrid.add(btnHistory);
        btnGrid.add(btnLogout);
        opPanel.add(btnGrid, BorderLayout.SOUTH);

        p.add(opPanel, BorderLayout.CENTER);
        return p;
    }

    private void refreshBankingScreen() {
        if (currentAccount == null) return;
        lblOwner.setText("Wlasciciel:  " + currentAccount.getOwner()
                + "   (#" + currentAccount.getAccountNumber() + ")");
        lblType.setText("Typ:  " + currentAccount.getAccountType());
        updateBalance();
    }

    private void updateBalance() {
        double bal = currentAccount.getBalance();
        lblBalance.setText(String.format("%.2f PLN", bal));
        lblBalance.setForeground(bal < 0 ? CLR_RED : CLR_GREEN);
    }

    private void doDeposit() {
        double amount = parseAmount();
        if (amount <= 0) return;
        currentAccount.deposit(amount);
        addTableRow("Wplata", amount, currentAccount.getBalance());
        updateBalance();
        tfAmount.setText("");
        showInfo("Wplacono " + String.format("%.2f", amount) + " PLN.");
    }

    private void doWithdraw() {
        double amount = parseAmount();
        if (amount <= 0) return;
        try {
            currentAccount.withdraw(amount);
            addTableRow("Wyplata", amount, currentAccount.getBalance());
            updateBalance();
            tfAmount.setText("");
            showInfo("Wyplacono " + String.format("%.2f", amount) + " PLN.");
        } catch (InsufficientFundsException ex) {
            showError("Niewystarczajace srodki!\nBrakuje: " + String.format("%.2f", ex.missing) + " PLN");
        }
    }

    private double parseAmount() {
        try {
            double v = Double.parseDouble(tfAmount.getText().trim().replace(",", "."));
            if (v <= 0) { showError("Kwota musi byc wieksza niz 0."); return -1; }
            return v;
        } catch (NumberFormatException e) {
            showError("Podaj prawidlowa kwote (np. 500.00).");
            return -1;
        }
    }

    private JPanel buildHistoryScreen() {
        JPanel p = darkPanel(new BorderLayout(0, 16));
        p.setBorder(new EmptyBorder(28, 40, 28, 40));

        JLabel title = colorLabel("Historia transakcji", FONT_TITLE, CLR_TEXT);
        title.setHorizontalAlignment(JLabel.CENTER);
        p.add(title, BorderLayout.NORTH);

        String[] cols = {"Typ operacji", "Kwota (PLN)", "Saldo po operacji (PLN)"};
        tableModel  = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(tableModel);
        styleTable(historyTable);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBackground(CLR_CARD);
        scroll.getViewport().setBackground(CLR_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(CLR_ACCENT.darker(), 1, true));
        p.add(scroll, BorderLayout.CENTER);

        JPanel south = darkPanel(new GridLayout(1, 2, 12, 0));
        JButton btnBack = ghostButton("⬅ Powrót");
        JButton btnSave = accentButton("💾 Zapisz do pliku (.txt)", CLR_ACCENT);
        btnBack.addActionListener(e -> {
            if (currentAccount != null) cardLayout.show(cardContainer, SCREEN_BANKING);
            else                        cardLayout.show(cardContainer, SCREEN_START);
        });
        btnSave.addActionListener(e -> saveHistoryToFile());
        south.add(btnBack);
        south.add(btnSave);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    private void addTableRow(String type, double amount, double balance) {
        tableModel.addRow(new Object[]{
                type,
                String.format("%.2f", amount),
                String.format("%.2f", balance)
        });
        int last = historyTable.getRowCount() - 1;
        if (last >= 0) historyTable.scrollRectToVisible(historyTable.getCellRect(last, 0, true));
    }

    private void saveHistoryToFile() {
        if (currentAccount == null || tableModel.getRowCount() == 0) {
            showError("Brak historii do zapisania.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("historia_"
                + currentAccount.getAccountNumber() + ".txt"));
        chooser.setFileFilter(
                new FileNameExtensionFilter("Pliki tekstowe (*.txt)", "txt"));
        chooser.setBackground(CLR_PANEL);

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write("=== Historia transakcji — " + currentAccount.getOwner()
                        + " (#" + currentAccount.getAccountNumber() + ") ===");
                bw.newLine();
                bw.write(String.format("%-22s %-16s %-16s", "Typ operacji", "Kwota (PLN)", "Saldo (PLN)"));
                bw.newLine();
                bw.write("-".repeat(56));
                bw.newLine();
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    bw.write(String.format("%-22s %-16s %-16s",
                            tableModel.getValueAt(i, 0),
                            tableModel.getValueAt(i, 1),
                            tableModel.getValueAt(i, 2)));
                    bw.newLine();
                }
                bw.write("-".repeat(56));
                bw.newLine();
                bw.write("Aktualne saldo: " + String.format("%.2f", currentAccount.getBalance()) + " PLN");
                bw.newLine();
            } catch (IOException ex) {
                showError("Blad zapisu: " + ex.getMessage());
                return;
            }
            JOptionPane.showMessageDialog(this,
                    "Zapisano do: " + file.getName(),
                    "Sukces", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Blad", JOptionPane.ERROR_MESSAGE);
    }
    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informacja", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(CLR_BG);
        return p;
    }

    private JLabel colorLabel(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private JButton accentButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(FONT_HEADING);
        b.setBackground(color);
        b.setForeground(CLR_BG);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.addMouseListener(new MouseAdapter() {
            final Color base = color;
            public void mouseEntered(MouseEvent e) { b.setBackground(base.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(base); }
        });
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(CLR_CARD);
        b.setForeground(CLR_TEXT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_SUBTEXT.darker(), 1, true),
                new EmptyBorder(9, 14, 9, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(CLR_PANEL); }
            public void mouseExited(MouseEvent e)  { b.setBackground(CLR_CARD); }
        });
        return b;
    }

    private JTextField styledField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBackground(CLR_CARD);
        tf.setForeground(CLR_TEXT);
        tf.setCaretColor(CLR_ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_SUBTEXT.darker(), 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        // placeholder text
        tf.setText(placeholder);
        tf.setForeground(CLR_SUBTEXT);
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText(""); tf.setForeground(CLR_TEXT);
                }
            }
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder); tf.setForeground(CLR_SUBTEXT);
                }
            }
        });
        return tf;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(CLR_CARD);
        cb.setForeground(CLR_TEXT);
        cb.setFont(FONT_BODY);
        cb.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    private JMenu styledMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(CLR_TEXT);
        m.setFont(FONT_BODY);
        m.getPopupMenu().setBackground(CLR_PANEL);
        return m;
    }

    private JMenuItem styledMenuItem(String text) {
        JMenuItem mi = new JMenuItem(text);
        mi.setBackground(CLR_PANEL);
        mi.setForeground(CLR_TEXT);
        mi.setFont(FONT_BODY);
        return mi;
    }

    private void styleTable(JTable t) {
        t.setBackground(CLR_CARD);
        t.setForeground(CLR_TEXT);
        t.setFont(FONT_BODY);
        t.setGridColor(CLR_BG);
        t.setRowHeight(28);
        t.setSelectionBackground(CLR_ACCENT.darker());
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(CLR_PANEL);
        t.getTableHeader().setForeground(CLR_ACCENT);
        t.getTableHeader().setFont(FONT_HEADING);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0, CLR_ACCENT));
    }

    public static void main(String[] args) {
        System.setProperty("sun.awt.noerasebackground", "true");
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(App::new);
    }
}