package kalkulatorkompleks;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.DecimalFormat;

public class KalkulatorBangun extends JFrame {

    // WARNA TEMA
    private static final Color BG_DARK     = new Color(8, 12, 24);
    private static final Color BG_CARD     = new Color(16, 22, 42);
    private static final Color BG_INPUT    = new Color(24, 34, 58);
    private static final Color ACCENT_CYAN = new Color(0, 220, 200);
    private static final Color ACCENT_BLUE = new Color(60, 140, 255);
    private static final Color ACCENT_PINK = new Color(255, 80, 160);
    private static final Color ACCENT_GOLD = new Color(255, 200, 60);
    private static final Color TEXT_WHITE  = new Color(225, 235, 255);
    private static final Color TEXT_DIM    = new Color(110, 135, 175);
    private static final Color SUCCESS     = new Color(80, 220, 130);
    private static final Color ERROR_RED   = new Color(255, 90, 90);

    // STATE
    private int currentMode = 0;
    private int currentSubMode = 0;
    private JButton[] modeButtons;
    private JButton[] subModeButtons;
    private JPanel subModePanel;

    private static final String[][] SUB_LABELS = {
        {"Cari Luas", "Cari Keliling", "Cari p (dari L)", "Cari l (dari L)", "Cari p (dari K)", "Cari l (dari K)"},
        {"Luas (r)", "Keliling (r)", "Luas (d)", "Keliling (d)", "Cari r dari Luas", "Cari r dari Keliling", "Cari d dari Luas", "Cari d dari Keliling"},
        {"Volume (s)", "Luas Permukaan (s)", "Cari s dari Volume", "Cari s dari L.Perm", "Diagonal Ruang", "Diagonal Bidang"}
    };

    // Komponen UI
    private JTextField field1, field2;
    private JLabel label1, label2;
    private JPanel inputRow2;
    private JLabel formulaLabel;
    private JLabel resultNameLabel;
    private JLabel resultValueLabel;
    private JLabel stepLabel;
    private ShapePreviewPanel previewPanel;

    private final DecimalFormat df  = new DecimalFormat("#,##0.##");
    private final DecimalFormat df2 = new DecimalFormat("#,##0.0");

    // KONSTRUKTOR
    public KalkulatorBangun() {
        setTitle("Geometry Calculator - Rizky Maulana Putra");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 820);
        setMinimumSize(new Dimension(660, 740));
        setLocationRelativeTo(null);
        
        setAppIcon();
        
        buildUI();
        setVisible(true);
    }
    
    private void setAppIcon() {
        setIconImage(new ImageIcon(
                getClass().getResource("/images/icon.png")
        ).getImage());
    }
    
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_DARK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(0, 220, 200, 14));
                g2.fillOval(-100, -100, 360, 360);
                g2.setColor(new Color(60, 140, 255, 10));
                g2.fillOval(getWidth() - 220, getHeight() - 220, 360, 360);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        setContentPane(root);

        root.add(buildHeader(),     BorderLayout.NORTH);
        root.add(buildCenter(),     BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("GEOMETRY CALCULATOR");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_WHITE);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(title);
        left.add(Box.createVerticalStrut(2));

        p.add(left, BorderLayout.WEST);
        return p;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.add(buildModeSelector(), BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        subModePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        subModePanel.setOpaque(false);
        refreshSubModeButtons();
        content.add(subModePanel, BorderLayout.NORTH);

        JPanel mid = new JPanel(new GridLayout(1, 2, 14, 0));
        mid.setOpaque(false);

        previewPanel = new ShapePreviewPanel();
        previewPanel.setPreferredSize(new Dimension(200, 210));
        mid.add(previewPanel);
        mid.add(buildInputCard());
        content.add(mid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(buildResultPanel(), BorderLayout.NORTH);
        bottom.add(buildStepsPanel(),  BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildModeSelector() {
        JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
        p.setOpaque(false);
        modeButtons = new JButton[3];
        String[] icons = {"⬜", "⭕", "⬛"};
        String[] names = {"Persegi Panjang", "Lingkaran", "Kubus"};
        Color[] colors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            modeButtons[i] = makeModeBtn(icons[i], names[i], colors[i], i == 0);
            modeButtons[i].addActionListener(e -> switchMode(idx));
            p.add(modeButtons[i]);
        }
        return p;
    }

    private JPanel buildInputCard() {
        JPanel card = new RoundedPanel(18, BG_CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;
        g.insets = new Insets(3, 0, 3, 0);

        label1 = styledLabel("Panjang (p)");
        g.gridy = 0; card.add(label1, g);
        field1 = styledField();
        g.gridy = 1; card.add(field1, g);

        inputRow2 = new JPanel(new GridLayout(2, 1, 0, 3));
        inputRow2.setOpaque(false);
        label2 = styledLabel("Lebar (l)");
        inputRow2.add(label2);
        field2 = styledField();
        inputRow2.add(field2);
        g.gridy = 2; g.insets = new Insets(8, 0, 3, 0); card.add(inputRow2, g);

        formulaLabel = new JLabel("Rumus: L = p × l");
        formulaLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        formulaLabel.setForeground(ACCENT_CYAN);
        g.gridy = 3; g.insets = new Insets(10, 0, 6, 0); card.add(formulaLabel, g);

        JButton btn = makeCalcButton();
        g.gridy = 4; g.insets = new Insets(6, 0, 0, 0); card.add(btn, g);

        KeyAdapter rt = new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { calculate(); }
        };
        field1.addKeyListener(rt);
        field2.addKeyListener(rt);

        return card;
    }

    private JPanel buildResultPanel() {
        JPanel p = new RoundedPanel(16, BG_CARD);
        p.setLayout(new BorderLayout(10, 0));
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        resultNameLabel = new JLabel("Luas Persegi Panjang");
        resultNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resultNameLabel.setForeground(TEXT_DIM);

        JLabel resTitle = new JLabel("HASIL");
        resTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        resTitle.setForeground(TEXT_DIM);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(resTitle);
        left.add(Box.createVerticalStrut(3));
        left.add(resultNameLabel);

        resultValueLabel = new JLabel("—");
        resultValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        resultValueLabel.setForeground(ACCENT_CYAN);
        resultValueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(left, BorderLayout.WEST);
        p.add(resultValueLabel, BorderLayout.EAST);
        return p;
    }

    private JPanel buildStepsPanel() {
        JPanel p = new RoundedPanel(16, new Color(14, 20, 38));
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("Langkah Penyelesaian");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(ACCENT_GOLD);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        stepLabel = new JLabel("<html><span style='color:#6B8AB0;font-style:italic'>Masukkan nilai untuk melihat langkah-langkah penyelesaian...</span></html>");
        stepLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stepLabel.setForeground(TEXT_WHITE);
        stepLabel.setVerticalAlignment(SwingConstants.TOP);

        JScrollPane scroll = new JScrollPane(stepLabel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(0, 110));

        p.add(title, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    //  SUB-MODE BUTTONS
    private void refreshSubModeButtons() {
        subModePanel.removeAll();
        currentSubMode = 0;
        Color[] modeColors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
        Color ac = modeColors[currentMode];
        String[] labels = SUB_LABELS[currentMode];
        subModeButtons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            subModeButtons[i] = makeSubBtn(labels[i], ac, i == 0);
            subModeButtons[i].addActionListener(e -> switchSubMode(idx));
            subModePanel.add(subModeButtons[i]);
        }
        subModePanel.revalidate();
        subModePanel.repaint();
    }

    private void switchSubMode(int idx) {
        currentSubMode = idx;
        Color[] modeColors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
        Color ac = modeColors[currentMode];
        for (int i = 0; i < subModeButtons.length; i++) {
            subModeButtons[i].setBorder(i == idx
                ? new LineBorder(ac, 2, true)
                : BorderFactory.createEmptyBorder(2, 2, 2, 2));
            subModeButtons[i].repaint();
        }
        updateInputLabels();
        resultValueLabel.setText("—");
        setSteps("<span style='color:#6B8AB0;font-style:italic'>Masukkan nilai untuk melihat langkah-langkah...</span>");
    }

    //  MODE SWITCH
    private void switchMode(int mode) {
        currentMode = mode;
        Color[] colors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
        for (int i = 0; i < 3; i++) {
            modeButtons[i].setBorder(i == mode
                ? new LineBorder(colors[i], 2, true)
                : null);
            modeButtons[i].repaint();
        }
        refreshSubModeButtons();
        updateInputLabels();
        resultValueLabel.setForeground(colors[mode]);
        resultValueLabel.setText("—");
        field1.setText(""); field2.setText("");
        setSteps("<span style='color:#6B8AB0;font-style:italic'>Masukkan nilai untuk melihat langkah-langkah...</span>");
        previewPanel.setMode(mode);
        previewPanel.setValues(0, 0);
        revalidate(); repaint();
    }

    private void updateInputLabels() {
        boolean showRow2 = false;

        switch (currentMode) {
            case 0:
                switch (currentSubMode) {
                    case 0: label1.setText("Panjang / p  (cm)"); label2.setText("Lebar / l  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: L = p × l"); resultNameLabel.setText("Luas Persegi Panjang"); break;
                    case 1: label1.setText("Panjang / p  (cm)"); label2.setText("Lebar / l  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: K = 2 × (p + l)"); resultNameLabel.setText("Keliling Persegi Panjang"); break;
                    case 2: label1.setText("Luas / L  (cm²)"); label2.setText("Lebar / l  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: p = L ÷ l"); resultNameLabel.setText("Panjang (p) dalam cm"); break;
                    case 3: label1.setText("Luas / L  (cm²)"); label2.setText("Panjang / p  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: l = L ÷ p"); resultNameLabel.setText("Lebar (l) dalam cm"); break;
                    case 4: label1.setText("Keliling / K  (cm)"); label2.setText("Lebar / l  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: p = (K ÷ 2) − l"); resultNameLabel.setText("Panjang (p) dalam cm"); break;
                    case 5: label1.setText("Keliling / K  (cm)"); label2.setText("Panjang / p  (cm)"); showRow2 = true;
                            formulaLabel.setText("Rumus: l = (K ÷ 2) − p"); resultNameLabel.setText("Lebar (l) dalam cm"); break;
                }
                break;
            case 1:
                switch (currentSubMode) {
                    case 0: label1.setText("Jari-jari / r  (cm)"); formulaLabel.setText("Rumus: L = π × r²"); resultNameLabel.setText("Luas Lingkaran (cm²)"); break;
                    case 1: label1.setText("Jari-jari / r  (cm)"); formulaLabel.setText("Rumus: K = 2 × π × r"); resultNameLabel.setText("Keliling Lingkaran (cm)"); break;
                    case 2: label1.setText("Diameter / d  (cm)"); formulaLabel.setText("Rumus: L = ¼ × π × d²"); resultNameLabel.setText("Luas Lingkaran (cm²)"); break;
                    case 3: label1.setText("Diameter / d  (cm)"); formulaLabel.setText("Rumus: K = π × d"); resultNameLabel.setText("Keliling Lingkaran (cm)"); break;
                    case 4: label1.setText("Luas / L  (cm²)"); formulaLabel.setText("Rumus: r = √(L ÷ π)"); resultNameLabel.setText("Jari-jari (r) dalam cm"); break;
                    case 5: label1.setText("Keliling / K  (cm)"); formulaLabel.setText("Rumus: r = K ÷ (2π)"); resultNameLabel.setText("Jari-jari (r) dalam cm"); break;
                    case 6: label1.setText("Luas / L  (cm²)"); formulaLabel.setText("Rumus: d = 2 × √(L ÷ π)"); resultNameLabel.setText("Diameter (d) dalam cm"); break;
                    case 7: label1.setText("Keliling / K  (cm)"); formulaLabel.setText("Rumus: d = K ÷ π"); resultNameLabel.setText("Diameter (d) dalam cm"); break;
                }
                break;
            case 2:
                switch (currentSubMode) {
                    case 0: label1.setText("Sisi / s  (cm)"); formulaLabel.setText("Rumus: V = s³"); resultNameLabel.setText("Volume Kubus (cm³)"); break;
                    case 1: label1.setText("Sisi / s  (cm)"); formulaLabel.setText("Rumus: LP = 6 × s²"); resultNameLabel.setText("Luas Permukaan (cm²)"); break;
                    case 2: label1.setText("Volume / V  (cm³)"); formulaLabel.setText("Rumus: s = ∛V"); resultNameLabel.setText("Panjang Sisi (s) dalam cm"); break;
                    case 3: label1.setText("Luas Permukaan / LP  (cm²)"); formulaLabel.setText("Rumus: s = √(LP ÷ 6)"); resultNameLabel.setText("Panjang Sisi (s) dalam cm"); break;
                    case 4: label1.setText("Sisi / s  (cm)"); formulaLabel.setText("Rumus: d = s√3"); resultNameLabel.setText("Diagonal Ruang (cm)"); break;
                    case 5: label1.setText("Sisi / s  (cm)"); formulaLabel.setText("Rumus: d = s√2"); resultNameLabel.setText("Diagonal Bidang (cm)"); break;
                }
                break;
        }

        inputRow2.setVisible(showRow2);
        revalidate(); repaint();
    }

    //  CALCULATE
    private void calculate() {
        try {
            double v1 = parseVal(field1.getText());
            double v2 = showRow2() ? parseVal(field2.getText()) : 0;
            double result = 0;
            String steps = "";
            Color[] colors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
            resultValueLabel.setForeground(colors[currentMode]);

            switch (currentMode) {
                case 0: {
                    switch (currentSubMode) {
                        case 0: result = v1 * v2;
                            steps = stepsPP_Luas(v1, v2, result); break;
                        case 1: result = 2 * (v1 + v2);
                            steps = stepsPP_Keliling(v1, v2, result); break;
                        case 2: result = v2 > 0 ? v1 / v2 : 0;
                            steps = stepsPP_CariP_dariL(v1, v2, result); break;
                        case 3: result = v2 > 0 ? v1 / v2 : 0;
                            steps = stepsPP_CariL_dariL(v1, v2, result); break;
                        case 4: result = (v1 / 2) - v2;
                            steps = stepsPP_CariP_dariK(v1, v2, result); break;
                        case 5: result = (v1 / 2) - v2;
                            steps = stepsPP_CariL_dariK(v1, v2, result); break;
                    }
                    previewPanel.setValues(
                        currentSubMode <= 1 ? v1 : (currentSubMode == 2 ? result : v2),
                        currentSubMode <= 1 ? v2 : (currentSubMode == 2 ? v2 : result)
                    );
                    break;
                }
                case 1: {
                    switch (currentSubMode) {
                        case 0: result = Math.PI * v1 * v1;
                            steps = stepsLing_LuasR(v1, result); break;
                        case 1: result = 2 * Math.PI * v1;
                            steps = stepsLing_KelilingR(v1, result); break;
                        case 2: result = 0.25 * Math.PI * v1 * v1;
                            steps = stepsLing_LuasD(v1, result); break;
                        case 3: result = Math.PI * v1;
                            steps = stepsLing_KelilingD(v1, result); break;
                        case 4: result = Math.sqrt(v1 / Math.PI);
                            steps = stepsLing_CariR_dariL(v1, result); break;
                        case 5: result = v1 / (2 * Math.PI);
                            steps = stepsLing_CariR_dariK(v1, result); break;
                        case 6: result = 2 * Math.sqrt(v1 / Math.PI);
                            steps = stepsLing_CariD_dariL(v1, result); break;
                        case 7: result = v1 / Math.PI;
                            steps = stepsLing_CariD_dariK(v1, result); break;
                    }
                    previewPanel.setValues(
                        (currentSubMode == 2 || currentSubMode == 3 || currentSubMode == 7) ? v1 / 2 :
                        (currentSubMode == 6) ? result / 2 :
                        (currentSubMode == 4 || currentSubMode == 5) ? result : v1,
                        0
                    );
                    break;
                }
                case 2: {
                    switch (currentSubMode) {
                        case 0: result = v1 * v1 * v1;
                            steps = stepsKubus_Volume(v1, result); break;
                        case 1: result = 6 * v1 * v1;
                            steps = stepsKubus_LuasPerm(v1, result); break;
                        case 2: result = Math.cbrt(v1);
                            steps = stepsKubus_CariS_dariV(v1, result); break;
                        case 3: result = Math.sqrt(v1 / 6.0);
                            steps = stepsKubus_CariS_dariLP(v1, result); break;
                        case 4: result = v1 * Math.sqrt(3);
                            steps = stepsKubus_DiagRuang(v1, result); break;
                        case 5: result = v1 * Math.sqrt(2);
                            steps = stepsKubus_DiagBidang(v1, result); break;
                    }
                    previewPanel.setValues(currentSubMode == 2 ? result : (currentSubMode == 3 ? result : v1), 0);
                    break;
                }
            }

            if (result < 0) {
                resultValueLabel.setForeground(ERROR_RED);
                resultValueLabel.setText("Tidak Valid");
                setSteps("<span style='color:#FF5A5A'>Nilai input menghasilkan hasil negatif. Periksa kembali soal.</span>");
            } else {
                String suffix = getSuffix();
                resultValueLabel.setText(df2.format(result) + " " + suffix);
                setSteps(steps);
            }

        } catch (NumberFormatException ex) {
            resultValueLabel.setForeground(ERROR_RED);
            resultValueLabel.setText("Input Error");
            setSteps("<span style='color:#FF5A5A'>Input tidak valid. Masukkan angka yang benar.</span>");
        }
    }

    private boolean showRow2() {
        return inputRow2.isVisible();
    }

    private String getSuffix() {
        switch (currentMode) {
            case 0: return currentSubMode == 0 ? "cm²" : "cm";
            case 1: return (currentSubMode == 0 || currentSubMode == 2) ? "cm²" : "cm";
            case 2: return currentSubMode == 0 ? "cm³" : currentSubMode == 1 ? "cm²" : "cm";
            default: return "";
        }
    }

    //  STEPS GENERATORS — Persegi Panjang
    private String stepsPP_Luas(double p, double l, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang (p) = " + df.format(p) + " cm, Lebar (l) = " + df.format(l) + " cm")
            + step("Ditanya", "Luas persegi panjang (L) = ?")
            + step("Rumus", "L = p × l")
            + step("Substitusi", "L = " + df.format(p) + " × " + df.format(l))
            + stepResult("L = <b>" + df2.format(hasil) + " cm²</b>")
            + "</body></html>";
    }

    private String stepsPP_Keliling(double p, double l, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang (p) = " + df.format(p) + " cm, Lebar (l) = " + df.format(l) + " cm")
            + step("Ditanya", "Keliling persegi panjang (K) = ?")
            + step("Rumus", "K = 2 × (p + l)")
            + step("Substitusi", "K = 2 × (" + df.format(p) + " + " + df.format(l) + ")")
            + step("", "K = 2 × " + df.format(p + l))
            + stepResult("K = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsPP_CariP_dariL(double L, double l, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Luas (L) = " + df.format(L) + " cm², Lebar (l) = " + df.format(l) + " cm")
            + step("Ditanya", "Panjang (p) = ?")
            + step("Rumus", "L = p × l  →  p = L ÷ l")
            + step("Substitusi", "p = " + df.format(L) + " ÷ " + df.format(l))
            + stepResult("p = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsPP_CariL_dariL(double L, double p, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Luas (L) = " + df.format(L) + " cm², Panjang (p) = " + df.format(p) + " cm")
            + step("Ditanya", "Lebar (l) = ?")
            + step("Rumus", "L = p × l  →  l = L ÷ p")
            + step("Substitusi", "l = " + df.format(L) + " ÷ " + df.format(p))
            + stepResult("l = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsPP_CariP_dariK(double K, double l, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Keliling (K) = " + df.format(K) + " cm, Lebar (l) = " + df.format(l) + " cm")
            + step("Ditanya", "Panjang (p) = ?")
            + step("Rumus", "K = 2(p + l)  →  p = (K ÷ 2) − l")
            + step("Substitusi", "p = (" + df.format(K) + " ÷ 2) − " + df.format(l))
            + step("", "p = " + df.format(K / 2) + " − " + df.format(l))
            + stepResult("p = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsPP_CariL_dariK(double K, double p, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Keliling (K) = " + df.format(K) + " cm, Panjang (p) = " + df.format(p) + " cm")
            + step("Ditanya", "Lebar (l) = ?")
            + step("Rumus", "K = 2(p + l)  →  l = (K ÷ 2) − p")
            + step("Substitusi", "l = (" + df.format(K) + " ÷ 2) − " + df.format(p))
            + step("", "l = " + df.format(K / 2) + " − " + df.format(p))
            + stepResult("l = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    //  STEPS GENERATORS — Lingkaran
    private String stepsLing_LuasR(double r, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Jari-jari (r) = " + df.format(r) + " cm")
            + step("Ditanya", "Luas lingkaran (L) = ?")
            + step("Rumus", "L = π × r²")
            + step("Substitusi", "L = 3,14159... × " + df.format(r) + "²")
            + step("", "L = 3,14159... × " + df.format(r * r))
            + stepResult("L = <b>" + df2.format(hasil) + " cm²</b>")
            + "</body></html>";
    }

    private String stepsLing_KelilingR(double r, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Jari-jari (r) = " + df.format(r) + " cm")
            + step("Ditanya", "Keliling lingkaran (K) = ?")
            + step("Rumus", "K = 2 × π × r")
            + step("Substitusi", "K = 2 × 3,14159... × " + df.format(r))
            + step("", "K = " + df2.format(2 * Math.PI) + " × " + df.format(r))
            + stepResult("K = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsLing_LuasD(double d, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Diameter (d) = " + df.format(d) + " cm  →  r = d ÷ 2 = " + df.format(d / 2) + " cm")
            + step("Ditanya", "Luas lingkaran (L) = ?")
            + step("Rumus", "L = ¼ × π × d²")
            + step("Substitusi", "L = ¼ × 3,14159... × " + df.format(d) + "²")
            + step("", "L = 0,25 × 3,14159... × " + df.format(d * d))
            + stepResult("L = <b>" + df2.format(hasil) + " cm²</b>")
            + "</body></html>";
    }

    private String stepsLing_KelilingD(double d, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Diameter (d) = " + df.format(d) + " cm")
            + step("Ditanya", "Keliling lingkaran (K) = ?")
            + step("Rumus", "K = π × d")
            + step("Substitusi", "K = 3,14159... × " + df.format(d))
            + stepResult("K = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsLing_CariR_dariL(double L, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Luas (L) = " + df.format(L) + " cm²")
            + step("Ditanya", "Jari-jari (r) = ?")
            + step("Rumus", "L = π × r²  →  r = √(L ÷ π)")
            + step("Substitusi", "r = √(" + df.format(L) + " ÷ 3,14159...)")
            + step("", "r = √" + df.format(L / Math.PI))
            + stepResult("r = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsLing_CariR_dariK(double K, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Keliling (K) = " + df.format(K) + " cm")
            + step("Ditanya", "Jari-jari (r) = ?")
            + step("Rumus", "K = 2πr  →  r = K ÷ (2π)")
            + step("Substitusi", "r = " + df.format(K) + " ÷ (2 × 3,14159...)")
            + step("", "r = " + df.format(K) + " ÷ " + df.format(2 * Math.PI))
            + stepResult("r = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsLing_CariD_dariL(double L, double hasil) {
        double r = Math.sqrt(L / Math.PI);
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Luas (L) = " + df.format(L) + " cm²")
            + step("Ditanya", "Diameter (d) = ?")
            + step("Rumus", "r = √(L ÷ π), lalu d = 2r")
            + step("Hitung r", "r = √(" + df.format(L) + " ÷ π) = √" + df.format(L / Math.PI) + " = " + df.format(r))
            + step("Hitung d", "d = 2 × " + df.format(r))
            + stepResult("d = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsLing_CariD_dariK(double K, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Keliling (K) = " + df.format(K) + " cm")
            + step("Ditanya", "Diameter (d) = ?")
            + step("Rumus", "K = π × d  →  d = K ÷ π")
            + step("Substitusi", "d = " + df.format(K) + " ÷ 3,14159...")
            + stepResult("d = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    //  STEPS GENERATORS — Kubus
    private String stepsKubus_Volume(double s, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang sisi (s) = " + df.format(s) + " cm")
            + step("Ditanya", "Volume kubus (V) = ?")
            + step("Rumus", "V = s³ = s × s × s")
            + step("Substitusi", "V = " + df.format(s) + " × " + df.format(s) + " × " + df.format(s))
            + step("", "V = " + df.format(s * s) + " × " + df.format(s))
            + stepResult("V = <b>" + df2.format(hasil) + " cm³</b>")
            + "</body></html>";
    }

    private String stepsKubus_LuasPerm(double s, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang sisi (s) = " + df.format(s) + " cm")
            + step("Ditanya", "Luas permukaan kubus (LP) = ?")
            + step("Rumus", "LP = 6 × s²  (kubus punya 6 sisi)")
            + step("Substitusi", "LP = 6 × " + df.format(s) + "²")
            + step("", "LP = 6 × " + df.format(s * s))
            + stepResult("LP = <b>" + df2.format(hasil) + " cm²</b>")
            + "</body></html>";
    }

    private String stepsKubus_CariS_dariV(double V, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Volume (V) = " + df.format(V) + " cm³")
            + step("Ditanya", "Panjang sisi (s) = ?")
            + step("Rumus", "V = s³  →  s = ∛V")
            + step("Substitusi", "s = ∛" + df.format(V))
            + stepResult("s = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsKubus_CariS_dariLP(double LP, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Luas Permukaan (LP) = " + df.format(LP) + " cm²")
            + step("Ditanya", "Panjang sisi (s) = ?")
            + step("Rumus", "LP = 6s²  →  s = √(LP ÷ 6)")
            + step("Substitusi", "s = √(" + df.format(LP) + " ÷ 6)")
            + step("", "s = √" + df.format(LP / 6))
            + stepResult("s = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsKubus_DiagRuang(double s, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang sisi (s) = " + df.format(s) + " cm")
            + step("Ditanya", "Diagonal ruang (d) = ?")
            + step("Rumus", "d = s√3")
            + step("Substitusi", "d = " + df.format(s) + " × √3")
            + step("", "d = " + df.format(s) + " × 1,7320...")
            + stepResult("d = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    private String stepsKubus_DiagBidang(double s, double hasil) {
        return "<html><body style='font-family:Segoe UI;font-size:12px;color:#E1EBF0;line-height:1.6'>"
            + step("Diketahui", "Panjang sisi (s) = " + df.format(s) + " cm")
            + step("Ditanya", "Diagonal bidang (d) = ?")
            + step("Rumus", "d = s√2")
            + step("Substitusi", "d = " + df.format(s) + " × √2")
            + step("", "d = " + df.format(s) + " × 1,4142...")
            + stepResult("d = <b>" + df2.format(hasil) + " cm</b>")
            + "</body></html>";
    }

    //  STEP HTML HELPERS
    private String step(String label, String value) {
        if (label.isEmpty()) {
            return "<div style='margin-left:16px;color:#C8D8F0'>" + value + "</div>";
        }
        return "<div><span style='color:#00DCC8;font-weight:bold'>" + label + ":</span> "
             + "<span style='color:#C8D8F0'>" + value + "</span></div>";
    }

    private String stepResult(String value) {
        return "<div style='background:#1E2E50;border-left:3px solid #00DCC8;padding:4px 8px;margin-top:6px'>"
             + "<span style='color:#FFD04A;font-weight:bold'>∴ Hasil: </span>"
             + "<span style='color:#FFFFFF'>" + value + "</span></div>";
    }

    private void setSteps(String html) {
        if (!html.startsWith("<html>")) {
            html = "<html><body style='font-family:Segoe UI;font-size:12px;color:#6B8AB0'>" + html + "</body></html>";
        }
        stepLabel.setText(html);
    }

    //  HELPERS
    private double parseVal(String s) {
        return Double.parseDouble(s.replace(",", ".").trim());
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_DIM);
        return l;
    }

    private JTextField styledField() {
        JTextField tf = new JTextField("") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(ACCENT_CYAN);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, ACCENT_CYAN),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        tf.setPreferredSize(new Dimension(0, 38));
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { tf.selectAll(); }
        });
        return tf;
    }

    private JButton makeCalcButton() {
        JButton btn = new JButton("Hitung") {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hov ? new Color(0, 190, 175) : ACCENT_CYAN;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(BG_DARK);
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> calculate());
        return btn;
    }

    private JButton makeModeBtn(String icon, String name, Color accent, boolean active) {
        JButton btn = new JButton() {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = getBorder() instanceof LineBorder;
                Color bg = sel ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 38)
                               : hov ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18) : BG_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (sel) { g2.setColor(accent); g2.setStroke(new BasicStroke(2)); g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,14,14); }
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(sel ? accent : TEXT_DIM);
                g2.drawString(icon, (getWidth()-fm.stringWidth(icon))/2, getHeight()/2 - 2);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                fm = g2.getFontMetrics();
                g2.setColor(sel ? TEXT_WHITE : TEXT_DIM);
                g2.drawString(name, (getWidth()-fm.stringWidth(name))/2, getHeight()/2 + 16);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(0, 66));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        if (active) btn.setBorder(new LineBorder(accent, 2, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeSubBtn(String label, Color accent, boolean active) {
        JButton btn = new JButton(label) {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = getBorder() instanceof LineBorder;
                Color bg = sel ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40)
                               : hov ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 15) : BG_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(sel ? TEXT_WHITE : TEXT_DIM);
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(computeSubBtnWidth(label), 30));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        if (active) btn.setBorder(new LineBorder(accent, 2, true));
        else btn.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private int computeSubBtnWidth(String label) {
        FontMetrics fm = getFontMetrics(new Font("Segoe UI", Font.BOLD, 10));
        return fm.stringWidth(label) + 20;
    }

    //  SHAPE PREVIEW PANEL
    class ShapePreviewPanel extends JPanel {
        private int mode = 0;
        private double val1 = 0, val2 = 0;
        private float angle = 0;
        private Timer timer;

        ShapePreviewPanel() {
            setOpaque(false);
            timer = new Timer(40, e -> { angle += 0.025f; repaint(); });
            timer.start();
        }
        void setMode(int m) { mode = m; repaint(); }
        void setValues(double a, double b) { val1 = a; val2 = b; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            g2.setColor(BG_CARD);
            g2.fillRoundRect(0, 0, W, H, 18, 18);

            Color[] gColors = {ACCENT_CYAN, ACCENT_BLUE, ACCENT_PINK};
            Color gc = gColors[mode];
            float alpha = 0.07f + 0.03f * (float)Math.sin(angle * 2);
            g2.setColor(new Color(gc.getRed(), gc.getGreen(), gc.getBlue(), (int)(alpha*255)));
            int gs = (int)(Math.min(W,H)*0.85);
            g2.fillOval((W-gs)/2, (H-gs)/2, gs, gs);

            int cx = W/2, cy = H/2, mx = (int)(Math.min(W,H)*0.52);
            switch (mode) {
                case 0: drawRect2D(g2, cx, cy, mx); break;
                case 1: drawCircle2D(g2, cx, cy, mx); break;
                case 2: drawCube2D(g2, cx, cy, mx); break;
            }
            g2.dispose();
        }

        private void drawRect2D(Graphics2D g2, int cx, int cy, int mx) {
            double ratio = (val1 > 0 && val2 > 0) ? Math.min(val1,val2)/Math.max(val1,val2) : 0.6;
            int rw = mx, rh = (int)(mx * Math.max(0.28, ratio));
            GradientPaint gp = new GradientPaint(cx-rw/2,cy-rh/2,new Color(0,220,200,170),cx+rw/2,cy+rh/2,new Color(60,140,255,100));
            g2.setPaint(gp); g2.fillRoundRect(cx-rw/2,cy-rh/2,rw,rh,8,8);
            g2.setColor(ACCENT_CYAN); g2.setStroke(new BasicStroke(2f)); g2.drawRoundRect(cx-rw/2,cy-rh/2,rw,rh,8,8);
            DecimalFormat d = new DecimalFormat("#.##");
            g2.setFont(new Font("Segoe UI",Font.BOLD,9)); g2.setColor(TEXT_WHITE);
            if (val1>0) g2.drawString("p="+d.format(val1), cx-rw/2, cy+rh/2+14);
            if (val2>0) g2.drawString("l="+d.format(val2), cx+rw/2+4, cy+4);
        }

        private void drawCircle2D(Graphics2D g2, int cx, int cy, int mx) {
            int r = mx/2;
            RadialGradientPaint rp = new RadialGradientPaint(new Point(cx,cy),r,new float[]{0f,1f},
                new Color[]{new Color(60,140,255,160),new Color(60,140,255,40)});
            g2.setPaint(rp); g2.fillOval(cx-r,cy-r,r*2,r*2);
            g2.setColor(ACCENT_BLUE); g2.setStroke(new BasicStroke(2f)); g2.drawOval(cx-r,cy-r,r*2,r*2);
            int ex=cx+(int)(r*Math.cos(angle)), ey=cy+(int)(r*Math.sin(angle));
            g2.setColor(new Color(255,255,255,160)); g2.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g2.drawLine(cx,cy,ex,ey); g2.fillOval(cx-3,cy-3,6,6);
            if (val1>0) { g2.setFont(new Font("Segoe UI",Font.BOLD,9)); g2.setColor(TEXT_WHITE); g2.drawString("r="+new DecimalFormat("#.##").format(val1),cx+r/4,cy-6); }
        }

        private void drawCube2D(Graphics2D g2, int cx, int cy, int mx) {
            int s=(int)(mx*0.6), off=s/3;
            int ox=(int)(off*Math.cos(angle*0.4)*0.6), oy=(int)(off*Math.sin(angle*0.4)*0.3);
            int[] fx={cx-s/2,cx+s/2,cx+s/2,cx-s/2}, fy={cy-s/2,cy-s/2,cy+s/2,cy+s/2};
            g2.setColor(new Color(255,80,160,100)); g2.fillPolygon(fx,fy,4);
            g2.setColor(ACCENT_PINK); g2.setStroke(new BasicStroke(2f)); g2.drawPolygon(fx,fy,4);
            int[] tx={cx-s/2,cx+s/2,cx+s/2+ox,cx-s/2+ox}, ty={cy-s/2,cy-s/2,cy-s/2-oy,cy-s/2-oy};
            g2.setColor(new Color(255,80,160,60)); g2.fillPolygon(tx,ty,4); g2.setColor(ACCENT_PINK); g2.drawPolygon(tx,ty,4);
            int[] rx2={cx+s/2,cx+s/2+ox,cx+s/2+ox,cx+s/2}, ry2={cy-s/2,cy-s/2-oy,cy+s/2-oy,cy+s/2};
            g2.setColor(new Color(255,80,160,40)); g2.fillPolygon(rx2,ry2,4); g2.setColor(ACCENT_PINK); g2.drawPolygon(rx2,ry2,4);
            if (val1>0) { g2.setFont(new Font("Segoe UI",Font.BOLD,9)); g2.setColor(TEXT_WHITE); g2.drawString("s="+new DecimalFormat("#.##").format(val1),cx+s/2+6,cy); }
        }
    }

    //  HELPER PANEL / BORDER CLASSES
    static class RoundedPanel extends JPanel {
        private final int r; private final Color bg;
        RoundedPanel(int r, Color bg) { this.r=r; this.bg=bg; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),r,r); g2.dispose(); super.paintComponent(g);
        }
    }

    static class RoundedBorder extends AbstractBorder {
        private final int r; private final Color c;
        RoundedBorder(int r, Color c) { this.r=r; this.c=c; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),90));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x,y,w-1,h-1,r,r); g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(1,1,1,1); }
    }

    //  MAIN
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext","true");
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch(Exception e) {}
        SwingUtilities.invokeLater(KalkulatorBangun::new);
    }
}