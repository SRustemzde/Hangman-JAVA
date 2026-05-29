import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SifreEkrani extends JFrame {

    // ── Dinamik yol tespiti ──────────────────────────────────────────
    static final String BASE_DIR;
    static final String TXT_KLASORU;
    static final String RESIM_KLASORU;
    static final String SIFRE_DOSYA;
    static final String LOG_DOSYA;

    static {
        String dir;
        try {
            java.net.URL url = SifreEkrani.class
                    .getProtectionDomain().getCodeSource().getLocation();
            File f = new File(url.toURI());
            dir = f.isDirectory() ? f.getAbsolutePath() : f.getParent();
        } catch (Exception e) {
            dir = System.getProperty("user.dir");
        }
        BASE_DIR      = dir;
        TXT_KLASORU   = BASE_DIR + File.separator + "TXTDosyalar" + File.separator;
        RESIM_KLASORU = BASE_DIR + File.separator + "Resimler"    + File.separator;
        SIFRE_DOSYA   = TXT_KLASORU + "sifre.txt";
        LOG_DOSYA     = TXT_KLASORU + "log.txt";
    }

    // ── Renkler ───────────────────────────────────────────────────────
    static final Color BASLIK_RENK = new Color(26, 35, 126);
    static final Color ARKAPLAN    = new Color(245, 247, 250);

    private static final int MAX_DENEME = 3;

    private int            yanlisSayisi = 0;
    private JPasswordField sifreAlani;
    private JLabel         bilgiLabel;
    private JLabel         kalanLabel;

    public SifreEkrani() {
        setTitle("Adam Asmaca – Giris");
        setSize(460, 340);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        logoAyarla(this);
        getContentPane().setBackground(ARKAPLAN);

        add(baslikPaneliOlustur(), BorderLayout.NORTH);

        if (sifreDosyaVarMi()) {
            add(girisPaneliOlustur(), BorderLayout.CENTER);
        } else {
            add(olusturPaneliOlustur(), BorderLayout.CENTER);
        }
    }

    /** Üst başlık bandı. */
    private JPanel baslikPaneliOlustur() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        panel.setBackground(BASLIK_RENK);
        panel.setPreferredSize(new Dimension(460, 70));

        JLabel logo = new JLabel("⚔  Adam Asmaca");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        panel.add(logo);
        return panel;
    }

    /** Mevcut şifreyle giriş paneli. */
    private JPanel girisPaneliOlustur() {
        setTitle("Adam Asmaca – Sifre Girisi");
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ARKAPLAN);
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 8, 7, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        bilgiLabel = new JLabel("Lutfen sifrenizi giriniz:", SwingConstants.CENTER);
        bilgiLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(bilgiLabel, g);

        sifreAlani = new JPasswordField(18);
        sifreAlani.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g.gridy = 1;
        p.add(sifreAlani, g);

        JCheckBox gosterCheck = new JCheckBox("Sifreyi Goster");
        gosterCheck.setBackground(ARKAPLAN);
        gosterCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gosterCheck.addActionListener(e -> sifreAlani.setEchoChar(
            gosterCheck.isSelected() ? (char) 0 : '•'));
        g.gridy = 2;
        p.add(gosterCheck, g);

        g.gridwidth = 1; g.gridy = 3;
        JButton girisBtn = buyukDugmeOlustur("Giris Yap", BASLIK_RENK);
        g.gridx = 0;
        p.add(girisBtn, g);

        kalanLabel = new JLabel("Kalan: " + MAX_DENEME + " deneme", SwingConstants.CENTER);
        kalanLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        kalanLabel.setForeground(new Color(100, 100, 100));
        g.gridx = 1;
        p.add(kalanLabel, g);

        girisBtn.addActionListener(e   -> girisKontrol());
        sifreAlani.addActionListener(e -> girisKontrol());
        return p;
    }

    private void girisKontrol() {
        String girilen = new String(sifreAlani.getPassword());
        if (girilen.equals(sifreOku())) {
            logYaz("BASARILI_GIRIS");
            oyunuAc();
        } else {
            yanlisSayisi++;
            logYaz("YANLIS_SIFRE_DENEMESI_" + yanlisSayisi);
            int kalan = MAX_DENEME - yanlisSayisi;
            if (yanlisSayisi >= MAX_DENEME) {
                logYaz("HESAP_KILITLEDI");
                JOptionPane.showMessageDialog(this,
                    "3 kez yanlis sifre! Program kapatiliyor.",
                    "Erisim Engellendi", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            kalanLabel.setText("Kalan: " + kalan + " deneme");
            bilgiLabel.setForeground(new Color(200, 0, 0));
            bilgiLabel.setText("Yanlis sifre! " + kalan + " hakkiniz kaldi.");
            sifreAlani.setText("");
            sifreAlani.requestFocusInWindow();
        }
    }

    /** Yeni şifre oluşturma paneli. */
    private JPanel olusturPaneliOlustur() {
        setTitle("Adam Asmaca – Yeni Sifre Olustur");
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ARKAPLAN);
        p.setBorder(BorderFactory.createEmptyBorder(16, 40, 16, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        bilgiLabel = new JLabel("Ilk kullanim! Bir sifre belirleyin:", SwingConstants.CENTER);
        bilgiLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(bilgiLabel, g);

        g.gridwidth = 1; g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 1; p.add(etiket("Sifre:"), g);
        sifreAlani = new JPasswordField(16);
        sifreAlani.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        g.gridx = 1; p.add(sifreAlani, g);

        JPasswordField tekrarAlani = new JPasswordField(16);
        tekrarAlani.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        g.gridx = 0; g.gridy = 2; p.add(etiket("Tekrar:"), g);
        g.gridx = 1; p.add(tekrarAlani, g);

        // Sifre gücü göstergesi
        JLabel gucLabel = new JLabel("Güç: —", SwingConstants.LEFT);
        gucLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        p.add(gucLabel, g);

        sifreAlani.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { gucGuncelle(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { gucGuncelle(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { gucGuncelle(); }
            private void gucGuncelle() {
                String s = new String(sifreAlani.getPassword());
                if (s.length() == 0)     { gucLabel.setText("Guc: —");         gucLabel.setForeground(Color.GRAY); }
                else if (s.length() < 4) { gucLabel.setText("Guc: Zayif");     gucLabel.setForeground(new Color(200,50,50)); }
                else if (s.length() < 8) { gucLabel.setText("Guc: Orta");      gucLabel.setForeground(new Color(200,130,0)); }
                else                     { gucLabel.setText("Guc: Guclu ✓");   gucLabel.setForeground(new Color(40,140,40)); }
            }
        });

        JButton kaydetBtn = buyukDugmeOlustur("Kaydet ve Oyuna Basla", BASLIK_RENK);
        g.gridy = 4; g.anchor = GridBagConstraints.CENTER;
        p.add(kaydetBtn, g);

        kaydetBtn.addActionListener(e -> {
            String s1 = new String(sifreAlani.getPassword());
            String s2 = new String(tekrarAlani.getPassword());
            if (s1.isEmpty())    { bilgiLabel.setText("Sifre bos olamaz!");    bilgiLabel.setForeground(new Color(200,0,0)); return; }
            if (!s1.equals(s2))  { bilgiLabel.setText("Sifreler eslesmiyor!"); bilgiLabel.setForeground(new Color(200,0,0)); return; }
            sifreKaydet(s1);
            logYaz("SIFRE_OLUSTURULDU");
            JOptionPane.showMessageDialog(this, "Sifre kaydedildi. Oyuna yonlendiriliyorsunuz.");
            oyunuAc();
        });

        return p;
    }

    // ── Yardımcı UI ──────────────────────────────────────────────────
    private static JLabel etiket(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    static JButton buyukDugmeOlustur(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    // ── Dosya işlemleri ───────────────────────────────────────────────
    static void logoAyarla(JFrame frame) {
        try {
            Image logo = new ImageIcon(RESIM_KLASORU + "logo.png").getImage();
            frame.setIconImage(logo);
        } catch (Exception ignored) {}
    }

    static void logYaz(String etiket) {
        try {
            new File(LOG_DOSYA).getParentFile().mkdirs();
            try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_DOSYA, true))) {
                String zaman = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                pw.println("[" + etiket + "] " + zaman);
            }
        } catch (IOException ignored) {}
    }

    private boolean sifreDosyaVarMi() {
        return new File(SIFRE_DOSYA).exists();
    }

    private String sifreOku() {
        try (BufferedReader br = new BufferedReader(new FileReader(SIFRE_DOSYA))) {
            String line = br.readLine();
            return (line != null) ? line.trim() : "";
        } catch (IOException e) { return ""; }
    }

    private void sifreKaydet(String sifre) {
        try {
            new File(SIFRE_DOSYA).getParentFile().mkdirs();
            try (PrintWriter pw = new PrintWriter(new FileWriter(SIFRE_DOSYA))) {
                pw.println(sifre);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Sifre kaydedilemedi: " + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void oyunuAc() {
        new OyunEkrani().setVisible(true);
        dispose();
    }
}
