import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class OyunEkrani extends JFrame {

    // ── Dosya yolları ──────────────────────────────────────────────────
    private static final String KELIMELER_DOSYA  = SifreEkrani.TXT_KLASORU + "kelimeler.txt";
    private static final String RESIMLER_KLASORU = SifreEkrani.RESIM_KLASORU;
    private static final String OYUNLAR_DOSYA    = SifreEkrani.TXT_KLASORU + "oyunlar.txt";

    // ── Zorluk seviyeleri ─────────────────────────────────────────────
    private enum Zorluk {
        KOLAY("Kolay",  14, new Color(56, 142, 60)),
        ORTA ("Orta",   11, new Color(245, 124, 0)),
        ZOR  ("Zor",     7, new Color(198, 40, 40));

        final String ad;
        final int    maxYanlis;
        final Color  renk;

        Zorluk(String ad, int maxYanlis, Color renk) {
            this.ad        = ad;
            this.maxYanlis = maxYanlis;
            this.renk      = renk;
        }
    }

    // ── Renk paleti ───────────────────────────────────────────────────
    private static final Color ARKAPLAN    = new Color(245, 247, 250);
    private static final Color BASLIK_RENK = new Color(26, 35, 126);
    private static final Color BASARI      = new Color(46, 125, 50);
    private static final Color HATA        = new Color(198, 40, 40);
    private static final Color DUGME_MAVI  = new Color(25, 118, 210);
    private static final Color DUGME_YESIL = new Color(46, 125, 50);

    // ── Oyun durumu ───────────────────────────────────────────────────
    private String             gizliKelime;
    private char[]             tahminDurumu;
    private Set<Character>     kullanilanHarfler;
    private int                yanlisSayisi;
    private boolean            oyunBitti;
    private int                ipucuHakki;
    private int                skor;
    private Zorluk             zorluk         = Zorluk.ORTA;
    private KelimeYoneticisi   kelimeYoneticisi;

    // ── Zamanlayıcı ───────────────────────────────────────────────────
    private int                saniye;
    private javax.swing.Timer  zamanlayici;

    // ── UI – Oyun sekmesi ─────────────────────────────────────────────
    private JLabel   resimLabel;
    private JLabel   zamanLabel;
    private JLabel   skorLabel;
    private JLabel   zorlukLabel;
    private JLabel   ipucuLabel;
    private JPanel   harfPanel;
    private JLabel[] harfEtiketleri;
    private JLabel   kullanilanLabel;
    private JLabel   durumLabel;
    private JTextField kelimeAlani;
    private Map<Character, JButton> klavyeDugmeleri;

    // ── UI – Skor sekmesi ─────────────────────────────────────────────
    private DefaultTableModel tabloModeli;
    private JLabel            istatistikLabel;

    // ── UI – Log sekmesi ──────────────────────────────────────────────
    private DefaultTableModel logTabloModeli;

    private JTabbedPane tabbedPane;

    // ═════════════════════════════════════════════════════════════════
    public OyunEkrani() {
        kelimeYoneticisi = new KelimeYoneticisi(KELIMELER_DOSYA);

        setTitle("Adam Asmaca");
        setSize(860, 900);
        setMinimumSize(new Dimension(760, 800));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        SifreEkrani.logoAyarla(this);
        getContentPane().setBackground(ARKAPLAN);

        menuOlustur();

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("  Oyun  ",    oyunOynamaTabiOlustur());
        tabbedPane.addTab("  Skorlar  ", eskiSkorlarTabiOlustur());
        tabbedPane.addTab("  Loglar  ",  loglariGoruntuleTabiOlustur());

        tabbedPane.addChangeListener(e -> {
            switch (tabbedPane.getSelectedIndex()) {
                case 1: skorlariYukle(); break;
                case 2: loglariYukle();  break;
            }
        });

        add(tabbedPane);
        zorlukSec();
    }

    // ═════════════════════════════════════════════════════════════════
    // MENÜ
    // ═════════════════════════════════════════════════════════════════
    private void menuOlustur() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BASLIK_RENK);

        JMenu oyunMenu     = menuOlustur("Oyun");
        JMenu hakkindaMenu = menuOlustur("Hakkinda");

        JMenuItem yeniItem    = new JMenuItem("Yeni Oyun  (F2)");
        JMenuItem zorlukItem  = new JMenuItem("Zorluk Sec...");
        JMenuItem cikisItem   = new JMenuItem("Cikis");

        yeniItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        yeniItem.addActionListener(e   -> zorlukSec());
        zorlukItem.addActionListener(e -> zorlukSec());
        cikisItem.addActionListener(e  -> System.exit(0));

        oyunMenu.add(yeniItem);
        oyunMenu.add(zorlukItem);
        oyunMenu.addSeparator();
        oyunMenu.add(cikisItem);

        JMenuItem bilgiItem = new JMenuItem("Hakkinda");
        bilgiItem.addActionListener(e -> hakkindaDialog());
        hakkindaMenu.add(bilgiItem);

        menuBar.add(oyunMenu);
        menuBar.add(hakkindaMenu);
        setJMenuBar(menuBar);
    }

    private JMenu menuOlustur(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return m;
    }

    // ─────────────────────────────────────────────────────────────────
    private void hakkindaDialog() {
        JOptionPane.showMessageDialog(this,
            "<html><div style='font-family:Segoe UI;padding:6px'>"
            + "<h2 style='color:#1a237e'>Adam Asmaca</h2>"
            + "<p>Java Swing ile gelistirilmis kelime tahmin oyunu.</p><br>"
            + "<b>Ozellikler:</b><ul>"
            + "<li>3 zorluk seviyesi (Kolay / Orta / Zor)</li>"
            + "<li>Tiklanaabilir ekran klavyesi</li>"
            + "<li>Ipucu sistemi (maks. 3 ipucu)</li>"
            + "<li>Skor hesaplama</li>"
            + "<li>Oyun gecmisi ve istatistikler</li>"
            + "<li>Sifre korumal log ve skor temizleme</li>"
            + "</ul></div></html>",
            "Hakkinda", JOptionPane.INFORMATION_MESSAGE);
    }

    // ═════════════════════════════════════════════════════════════════
    // ZORLUK DIALOG
    // ═════════════════════════════════════════════════════════════════
    private void zorlukSec() {
        String[] secenekler = {
            "Kolay   (14 hata hakki)",
            "Orta    (11 hata hakki)",
            "Zor     (7 hata hakki)"
        };
        int varsayilan = zorluk == Zorluk.KOLAY ? 0 : zorluk == Zorluk.ZOR ? 2 : 1;

        int secim = JOptionPane.showOptionDialog(this,
            "Zorluk seviyesi secin:",
            "Yeni Oyun",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, secenekler, secenekler[varsayilan]);

        if (secim == JOptionPane.CLOSED_OPTION) {
            if (gizliKelime == null) zorluk = Zorluk.ORTA; // ilk acilis
            else return;
        } else {
            zorluk = (secim == 0) ? Zorluk.KOLAY : (secim == 2) ? Zorluk.ZOR : Zorluk.ORTA;
        }
        oyunuBaslat();
    }

    // ═════════════════════════════════════════════════════════════════
    // OYUN OYNAMA SEKMESİ
    // ═════════════════════════════════════════════════════════════════
    private JPanel oyunOynamaTabiOlustur() {
        JPanel tabPanel = new JPanel(new BorderLayout(8, 8));
        tabPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        tabPanel.setBackground(ARKAPLAN);

        // ── ÜST: Resim (sol) + Bilgi/Kelime (sağ) ─────────────────
        JPanel ustPanel = new JPanel(new BorderLayout(12, 0));
        ustPanel.setBackground(ARKAPLAN);

        resimLabel = new JLabel("Oyun Baslamadi", SwingConstants.CENTER);
        resimLabel.setPreferredSize(new Dimension(260, 290));
        resimLabel.setBackground(Color.WHITE);
        resimLabel.setOpaque(true);
        resimLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        resimLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 210), 1, true),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        ustPanel.add(resimLabel, BorderLayout.WEST);

        // Sağ bilgi paneli
        JPanel sagPanel = new JPanel(new GridBagLayout());
        sagPanel.setBackground(ARKAPLAN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.insets = new Insets(3, 0, 3, 0);

        zamanLabel  = bilgiEtiketi("Sure: 0 saniye",  18, Font.BOLD, BASLIK_RENK);
        skorLabel   = bilgiEtiketi("Skor: 0",         16, Font.BOLD, new Color(230, 81, 0));
        zorlukLabel = bilgiEtiketi("Zorluk: ORTA",    14, Font.BOLD, Zorluk.ORTA.renk);
        ipucuLabel  = bilgiEtiketi("Ipucu: [ ][ ][ ]", 13, Font.PLAIN, new Color(0, 137, 123));

        gbc.gridy = 0; sagPanel.add(zamanLabel,  gbc);
        gbc.gridy = 1; sagPanel.add(skorLabel,   gbc);
        gbc.gridy = 2; sagPanel.add(zorlukLabel, gbc);
        gbc.gridy = 3; sagPanel.add(ipucuLabel,  gbc);

        harfPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        harfPanel.setBackground(ARKAPLAN);
        harfPanel.setBorder(titledBorder("Kelime"));
        gbc.gridy = 4; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        sagPanel.add(harfPanel, gbc);

        ustPanel.add(sagPanel, BorderLayout.CENTER);
        tabPanel.add(ustPanel, BorderLayout.NORTH);

        // ── ORTA: Ekran klavyesi ───────────────────────────────────
        tabPanel.add(klavyeOlustur(), BorderLayout.CENTER);

        // ── ALT: Kelime tahmini + durum ────────────────────────────
        JPanel altPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        altPanel.setBackground(ARKAPLAN);

        JPanel kelimeSatir = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        kelimeSatir.setBackground(ARKAPLAN);
        kelimeSatir.setBorder(titledBorder("Kelime Tahmini"));
        kelimeAlani = new JTextField(16);
        kelimeAlani.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JButton kelimeBtn = renkliDugme("Tahmin Et", DUGME_MAVI);
        JButton ipucuBtn  = renkliDugme("Ipucu Al (i)", new Color(0, 137, 123));
        kelimeSatir.add(new JLabel("Kelime:"));
        kelimeSatir.add(kelimeAlani);
        kelimeSatir.add(kelimeBtn);
        kelimeSatir.add(ipucuBtn);
        altPanel.add(kelimeSatir);

        kullanilanLabel = new JLabel("Kullanilan harfler: —", SwingConstants.CENTER);
        kullanilanLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        kullanilanLabel.setForeground(new Color(80, 80, 80));
        altPanel.add(kullanilanLabel);

        durumLabel = new JLabel("Yeni oyun icin Oyun menusunu kullanin.", SwingConstants.CENTER);
        durumLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        altPanel.add(durumLabel);

        tabPanel.add(altPanel, BorderLayout.SOUTH);

        kelimeBtn.addActionListener(e   -> kelimeTahminYap());
        kelimeAlani.addActionListener(e -> kelimeTahminYap());
        ipucuBtn.addActionListener(e    -> ipucuKullan());

        return tabPanel;
    }

    // ── Ekran klavyesi ────────────────────────────────────────────────
    private JPanel klavyeOlustur() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ARKAPLAN);
        panel.setBorder(titledBorder("Harf Secimi  (Tikla veya klavyeden yaz)"));

        klavyeDugmeleri = new LinkedHashMap<>();
        String[] satirlar = { "ABCDEFGHIJ", "KLMNOPQRST", "UVWXYZ" };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        for (int r = 0; r < satirlar.length; r++) {
            gbc.gridy = r;
            for (int c = 0; c < satirlar[r].length(); c++) {
                char  harf = satirlar[r].charAt(c);
                JButton btn = klavyeDugmesiOlustur(harf);
                klavyeDugmeleri.put(harf, btn);
                gbc.gridx = c;
                panel.add(btn, gbc);
            }
        }
        return panel;
    }

    private JButton klavyeDugmesiOlustur(char harf) {
        JButton btn = new JButton(String.valueOf(harf));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(54, 40));
        btn.setBackground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200), 1, true),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> klavyedenHarfSec(harf));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled() && Color.WHITE.equals(btn.getBackground()))
                    btn.setBackground(new Color(232, 234, 246));
            }
            @Override public void mouseExited(MouseEvent e) {
                if (new Color(232, 234, 246).equals(btn.getBackground()))
                    btn.setBackground(Color.WHITE);
            }
        });
        return btn;
    }

    private void klavyedenHarfSec(char harf) {
        if (oyunBitti) return;
        if (kullanilanHarfler.contains(harf)) {
            durumLabel.setText("'" + harf + "' daha once denendi!");
            durumLabel.setForeground(new Color(150, 100, 0));
            return;
        }

        kullanilanHarfler.add(harf);
        klavyeDugmeleri.get(harf).setEnabled(false);

        boolean bulundu = false;
        for (int i = 0; i < gizliKelime.length(); i++) {
            if (gizliKelime.charAt(i) == harf) {
                tahminDurumu[i] = harf;
                harfEtiketleri[i].setText(String.valueOf(harf));
                harfEtiketleri[i].setBackground(new Color(200, 230, 201));
                harfEtiketleri[i].setForeground(new Color(27, 94, 32));
                bulundu = true;
            }
        }

        if (bulundu) {
            klavyeDugmeleri.get(harf).setBackground(new Color(200, 230, 201));
            klavyeDugmeleri.get(harf).setForeground(new Color(27, 94, 32));
            durumLabel.setText("'" + harf + "' bulundu!");
            durumLabel.setForeground(BASARI);
        } else {
            yanlisSayisi++;
            klavyeDugmeleri.get(harf).setBackground(new Color(255, 205, 210));
            klavyeDugmeleri.get(harf).setForeground(HATA);
            durumLabel.setText("'" + harf + "' yok!   Yanlis: " + yanlisSayisi + "/" + zorluk.maxYanlis);
            durumLabel.setForeground(HATA);
            resmiIlerlet();
        }

        kullanilanHarfleriGuncelle();
        skorGuncelle();
        oyunDurumuKontrol();
    }

    // ═════════════════════════════════════════════════════════════════
    // İPUCU
    // ═════════════════════════════════════════════════════════════════
    private void ipucuKullan() {
        if (oyunBitti || ipucuHakki <= 0) {
            durumLabel.setText(oyunBitti ? "Oyun bitti!" : "Ipucu hakki kalmadi!");
            durumLabel.setForeground(HATA);
            return;
        }

        java.util.List<Integer> bilinmeyenler = new ArrayList<>();
        for (int i = 0; i < tahminDurumu.length; i++) {
            if (tahminDurumu[i] == '*') bilinmeyenler.add(i);
        }
        if (bilinmeyenler.isEmpty()) return;

        int    idx  = bilinmeyenler.get(new Random().nextInt(bilinmeyenler.size()));
        char   harf = gizliKelime.charAt(idx);

        for (int i = 0; i < gizliKelime.length(); i++) {
            if (gizliKelime.charAt(i) == harf) {
                tahminDurumu[i] = harf;
                harfEtiketleri[i].setText(String.valueOf(harf));
                harfEtiketleri[i].setBackground(new Color(255, 249, 196));
                harfEtiketleri[i].setForeground(new Color(130, 100, 0));
            }
        }
        kullanilanHarfler.add(harf);

        if (klavyeDugmeleri.containsKey(harf)) {
            JButton btn = klavyeDugmeleri.get(harf);
            btn.setBackground(new Color(255, 249, 196));
            btn.setEnabled(false);
        }

        yanlisSayisi = Math.min(yanlisSayisi + 2, zorluk.maxYanlis);
        resmiIlerlet();

        ipucuHakki--;
        SifreEkrani.logYaz("IPUCU_KULLANILDI: " + harf);
        ipucuGuncelle();
        kullanilanHarfleriGuncelle();
        skorGuncelle();
        durumLabel.setText("Ipucu kullanildi: '" + harf + "'  (+2 yanlis ceza)");
        durumLabel.setForeground(new Color(0, 137, 123));
        oyunDurumuKontrol();
    }

    // ═════════════════════════════════════════════════════════════════
    // ESKİ SKORLAR SEKMESİ
    // ═════════════════════════════════════════════════════════════════
    private JPanel eskiSkorlarTabiOlustur() {
        JPanel tabPanel = new JPanel(new BorderLayout(8, 8));
        tabPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabPanel.setBackground(ARKAPLAN);

        istatistikLabel = new JLabel(" ", SwingConstants.CENTER);
        istatistikLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        istatistikLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 210), 1, true),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        istatistikLabel.setBackground(Color.WHITE);
        istatistikLabel.setOpaque(true);
        tabPanel.add(istatistikLabel, BorderLayout.NORTH);

        String[] sutunlar = {"Sonuc", "Kelime", "Sure", "Skor", "Zorluk", "Tarih ve Saat"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tablo = new JTable(tabloModeli);
        tablo.setFillsViewportHeight(true);
        tablo.setRowHeight(28);
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablo.getTableHeader().setReorderingAllowed(false);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setShowVerticalLines(false);
        tablo.setGridColor(new Color(230, 230, 230));

        tablo.getColumnModel().getColumn(0).setPreferredWidth(75);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablo.getColumnModel().getColumn(2).setPreferredWidth(90);
        tablo.getColumnModel().getColumn(3).setPreferredWidth(60);
        tablo.getColumnModel().getColumn(4).setPreferredWidth(65);
        tablo.getColumnModel().getColumn(5).setPreferredWidth(150);

        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSel, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSel) {
                    String s = (String) tabloModeli.getValueAt(row, 0);
                    c.setBackground("KAZANDI".equals(s)
                        ? new Color(232, 245, 233)
                        : new Color(255, 235, 238));
                }
                return c;
            }
        });

        tabPanel.add(new JScrollPane(tablo), BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        altPanel.setBackground(ARKAPLAN);
        JButton temizleBtn = renkliDugme("Tumuну Temizle", HATA);
        temizleBtn.addActionListener(e -> skorlariTemizle());
        altPanel.add(temizleBtn);
        tabPanel.add(altPanel, BorderLayout.SOUTH);

        return tabPanel;
    }

    // ─────────────────────────────────────────────────────────────────
    private void skorlariYukle() {
        tabloModeli.setRowCount(0);
        File dosya = new File(OYUNLAR_DOSYA);
        if (!dosya.exists()) {
            istatistikLabel.setText("Henuz oyun oynanmadi.");
            return;
        }

        int toplamOyun = 0, kazanilan = 0;
        long toplamSure = 0;
        int enIyiSkor = -1;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), "UTF-8"))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) continue;
                try {
                    String[] p = satir.split("\\|");
                    if (p.length < 3) continue;
                    String pA     = p[0].trim();
                    String sonuc  = pA.substring(1, pA.indexOf(']'));
                    String kelime = pA.substring(pA.indexOf("Kelime:") + 7).trim();
                    String sure   = p[1].trim().replaceFirst("Sure:\\s*", "");
                    String tarih  = p[2].trim().replaceFirst("Tarih:\\s*", "");
                    String skorStr   = p.length >= 4 ? p[3].trim().replaceFirst("Skor:\\s*",    "") : "-";
                    String zorlukStr = p.length >= 5 ? p[4].trim().replaceFirst("Zorluk:\\s*", "") : "-";

                    tabloModeli.addRow(new Object[]{sonuc, kelime, sure, skorStr, zorlukStr, tarih});
                    toplamOyun++;
                    if ("KAZANDI".equals(sonuc)) {
                        kazanilan++;
                        try { toplamSure += Long.parseLong(sure.replaceAll("[^0-9]", "")); } catch (Exception ignored) {}
                        try {
                            int sk = Integer.parseInt(skorStr.replaceAll("[^0-9]", ""));
                            if (sk > enIyiSkor) enIyiSkor = sk;
                        } catch (Exception ignored) {}
                    }
                } catch (Exception ignored) {}
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Skorlar okunamadi: " + e.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }

        if (toplamOyun == 0) {
            istatistikLabel.setText("Henuz oyun oynanmadi.");
        } else {
            double oran  = 100.0 * kazanilan / toplamOyun;
            long   ortSn = (kazanilan > 0) ? toplamSure / kazanilan : 0;
            istatistikLabel.setText(String.format(
                "<html><center>Toplam: <b>%d</b> oyun  |  Kazanilan: <b>%d</b>  |  "
                + "Kazanma: <b>%.0f%%</b>  |  Ort. Sure: <b>%d sn</b>  |  "
                + "En Iyi Skor: <b>%s</b></center></html>",
                toplamOyun, kazanilan, oran, ortSn,
                enIyiSkor >= 0 ? String.valueOf(enIyiSkor) : "-"));
        }
    }

    // ─────────────────────────────────────────────────────────────────
    private void skorlariTemizle() {
        JPasswordField pf = new JPasswordField(16);
        int secim = JOptionPane.showConfirmDialog(this,
            new Object[]{"Tum skorlari silmek icin sifrenizi girin:", pf},
            "Sifre Dogrulama", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (secim != JOptionPane.OK_OPTION) return;
        if (!sifreDogruMu(new String(pf.getPassword()))) {
            SifreEkrani.logYaz("SKORLAR_TEMIZLEME_YANLIS_SIFRE");
            JOptionPane.showMessageDialog(this, "Yanlis sifre!", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(OYUNLAR_DOSYA))) { /* bos */ }
        catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Temizlenemedi: " + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tabloModeli.setRowCount(0);
        SifreEkrani.logYaz("OYUNLAR_TXT_TEMIZLENDI");
        istatistikLabel.setText("Henuz oyun oynanmadi.");
        JOptionPane.showMessageDialog(this, "Tum skorlar basariyla silindi.");
    }

    // ═════════════════════════════════════════════════════════════════
    // LOG SEKMESİ
    // ═════════════════════════════════════════════════════════════════
    private JPanel loglariGoruntuleTabiOlustur() {
        JPanel tabPanel = new JPanel(new BorderLayout(8, 8));
        tabPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabPanel.setBackground(ARKAPLAN);

        String[] sutunlar = {"Olay", "Tarih ve Saat"};
        logTabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable logTablo = new JTable(logTabloModeli);
        logTablo.setFillsViewportHeight(true);
        logTablo.setRowHeight(26);
        logTablo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logTablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        logTablo.getTableHeader().setReorderingAllowed(false);
        logTablo.setShowVerticalLines(false);
        logTablo.setGridColor(new Color(230, 230, 230));

        logTablo.getColumnModel().getColumn(0).setPreferredWidth(320);
        logTablo.getColumnModel().getColumn(1).setPreferredWidth(160);

        logTablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSel, hasFocus, row, col);
                setHorizontalAlignment(col == 1 ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (!isSel) {
                    String olay = (String) logTabloModeli.getValueAt(row, 0);
                    if (olay.startsWith("BASARILI") || olay.startsWith("OYUN_KAZANILDI")
                            || olay.startsWith("SIFRE_OLUSTURULDU")) {
                        c.setBackground(new Color(232, 245, 233));
                    } else if (olay.startsWith("YANLIS") || olay.startsWith("HESAP")
                            || olay.startsWith("OYUN_KAYBEDILDI")) {
                        c.setBackground(new Color(255, 235, 238));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        tabPanel.add(new JScrollPane(logTablo), BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        altPanel.setBackground(ARKAPLAN);
        JButton temizleBtn = renkliDugme("Tumunu Temizle", HATA);
        temizleBtn.addActionListener(e -> loglariTemizle());
        altPanel.add(temizleBtn);
        tabPanel.add(altPanel, BorderLayout.SOUTH);

        return tabPanel;
    }

    private void loglariYukle() {
        logTabloModeli.setRowCount(0);
        File dosya = new File(SifreEkrani.LOG_DOSYA);
        if (!dosya.exists()) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), "UTF-8"))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || !satir.startsWith("[")) continue;
                try {
                    int kapat = satir.indexOf(']');
                    logTabloModeli.addRow(new Object[]{
                        satir.substring(1, kapat),
                        satir.substring(kapat + 1).trim()
                    });
                } catch (Exception ignored) {}
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Log dosyasi okunamadi: " + e.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loglariTemizle() {
        JPasswordField pf = new JPasswordField(16);
        int secim = JOptionPane.showConfirmDialog(this,
            new Object[]{"Tum loglari silmek icin sifrenizi girin:", pf},
            "Sifre Dogrulama", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (secim != JOptionPane.OK_OPTION) return;
        if (!sifreDogruMu(new String(pf.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Yanlis sifre!", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(SifreEkrani.LOG_DOSYA))) { /* bos */ }
        catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Temizlenemedi: " + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        logTabloModeli.setRowCount(0);
        SifreEkrani.logYaz("LOG_DOSYASI_TEMIZLENDI");
        loglariYukle();
        JOptionPane.showMessageDialog(this, "Tum loglar basariyla silindi.");
    }

    // ═════════════════════════════════════════════════════════════════
    // OYUN BAŞLAT / SIFIRLA
    // ═════════════════════════════════════════════════════════════════
    private void oyunuBaslat() {
        if (zamanlayici != null) zamanlayici.stop();

        gizliKelime       = kelimeYoneticisi.rastgeleKelime();
        tahminDurumu      = new char[gizliKelime.length()];
        kullanilanHarfler = new LinkedHashSet<>();
        yanlisSayisi      = 0;
        oyunBitti         = false;
        saniye            = 0;
        skor              = 1000;
        ipucuHakki        = 3;
        Arrays.fill(tahminDurumu, '*');

        // Kelime kutuları
        harfPanel.removeAll();
        harfEtiketleri = new JLabel[gizliKelime.length()];
        for (int i = 0; i < gizliKelime.length(); i++) {
            JLabel lbl = new JLabel("*", SwingConstants.CENTER);
            lbl.setFont(new Font("Monospaced", Font.BOLD, 24));
            lbl.setPreferredSize(new Dimension(38, 42));
            lbl.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 200)));
            lbl.setOpaque(true);
            lbl.setBackground(Color.WHITE);
            harfEtiketleri[i] = lbl;
            harfPanel.add(lbl);
        }
        harfPanel.revalidate();
        harfPanel.repaint();

        // Klavye sıfırla
        for (JButton btn : klavyeDugmeleri.values()) {
            btn.setEnabled(true);
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.BLACK);
        }

        resimLabel.setIcon(null);
        resimLabel.setText("Oyun Devam Ediyor");
        zamanLabel.setText("Sure: 0 saniye");
        skorLabel.setText("Skor: 1000");
        zorlukLabel.setText("Zorluk: " + zorluk.ad.toUpperCase());
        zorlukLabel.setForeground(zorluk.renk);
        ipucuGuncelle();
        kullanilanLabel.setText("Kullanilan harfler: —");
        durumLabel.setText("Oyun basladi!   " + gizliKelime.length() + " harfli kelime.");
        durumLabel.setForeground(BASLIK_RENK);

        kelimeAlani.setText("");
        kelimeAlani.setEnabled(true);

        SifreEkrani.logYaz("YENI_OYUN: " + zorluk.ad + " | " + gizliKelime.length() + " harf");

        zamanlayici = new javax.swing.Timer(1000, e -> {
            saniye++;
            zamanLabel.setText("Sure: " + saniye + " saniye");
            skorGuncelle();
        });
        zamanlayici.start();
    }

    // ═════════════════════════════════════════════════════════════════
    // KELIME TAHMİN
    // ═════════════════════════════════════════════════════════════════
    private void kelimeTahminYap() {
        if (oyunBitti) return;
        String giris = kelimeAlani.getText().trim().toUpperCase();
        kelimeAlani.setText("");
        if (giris.isEmpty()) { durumLabel.setText("Kelime alani bos!"); return; }

        if (giris.equals(gizliKelime)) {
            for (int i = 0; i < gizliKelime.length(); i++) {
                tahminDurumu[i] = gizliKelime.charAt(i);
                harfEtiketleri[i].setText(String.valueOf(gizliKelime.charAt(i)));
                harfEtiketleri[i].setBackground(new Color(200, 230, 201));
                harfEtiketleri[i].setForeground(new Color(27, 94, 32));
            }
            durumLabel.setText("Dogru kelime! Tebrikler!");
            durumLabel.setForeground(BASARI);
            oyunBitir(true);
        } else {
            yanlisSayisi++;
            durumLabel.setText("Yanlis kelime!   Yanlis: " + yanlisSayisi + "/" + zorluk.maxYanlis);
            durumLabel.setForeground(HATA);
            resmiIlerlet();
            skorGuncelle();
            oyunDurumuKontrol();
        }
    }

    // ═════════════════════════════════════════════════════════════════
    // OYUN DURUM KONTROLÜ
    // ═════════════════════════════════════════════════════════════════
    private void oyunDurumuKontrol() {
        if (new String(tahminDurumu).indexOf('*') < 0) {
            oyunBitir(true);
        } else if (yanlisSayisi >= zorluk.maxYanlis) {
            oyunBitir(false);
        }
    }

    private void oyunBitir(boolean kazandi) {
        if (oyunBitti) return;
        oyunBitti = true;
        zamanlayici.stop();
        skorGuncelle();

        oyunuKaydet(kazandi);
        SifreEkrani.logYaz(kazandi
            ? "OYUN_KAZANILDI: " + gizliKelime + " | Skor: " + skor + " | Sure: " + saniye + "sn"
            : "OYUN_KAYBEDILDI: " + gizliKelime);

        kelimeAlani.setEnabled(false);
        for (JButton btn : klavyeDugmeleri.values()) btn.setEnabled(false);

        if (kazandi) {
            JOptionPane.showMessageDialog(this,
                "<html><center>"
                + "<h3>Tebrikler!</h3>"
                + "\"<b>" + gizliKelime + "</b>\" kelimesini<br>"
                + saniye + " saniyede buldunuz!<br><br>"
                + "<b>Skor: " + skor + "</b>"
                + "</center></html>",
                "Kazandiniz!", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (int i = 0; i < gizliKelime.length(); i++) {
                if (harfEtiketleri[i].getText().equals("*")) {
                    harfEtiketleri[i].setText(String.valueOf(gizliKelime.charAt(i)));
                    harfEtiketleri[i].setBackground(new Color(255, 205, 210));
                    harfEtiketleri[i].setForeground(HATA);
                }
            }
            JOptionPane.showMessageDialog(this,
                "<html><center>"
                + "<h3>Oyun Bitti!</h3>"
                + "Kelime: \"<b>" + gizliKelime + "</b>\"<br>"
                + "Sure: " + saniye + " saniye"
                + "</center></html>",
                "Kaybettiniz", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ═════════════════════════════════════════════════════════════════
    // YARDIMCI METODLAR
    // ═════════════════════════════════════════════════════════════════
    private void resmiIlerlet() {
        int idx = Math.min(yanlisSayisi, 11);
        if (idx < 1) return;
        String yol = RESIMLER_KLASORU + idx + ".jpg";
        ImageIcon icon = new ImageIcon(yol);
        if (icon.getIconWidth() > 0) {
            Image olcekli = icon.getImage().getScaledInstance(260, 290, Image.SCALE_SMOOTH);
            resimLabel.setIcon(new ImageIcon(olcekli));
            resimLabel.setText("");
        }
    }

    private void kullanilanHarfleriGuncelle() {
        StringBuilder sb = new StringBuilder();
        for (char c : kullanilanHarfler) sb.append(c).append("  ");
        kullanilanLabel.setText("Kullanilan harfler: "
            + (sb.length() > 0 ? sb.toString().trim() : "—"));
    }

    private void skorGuncelle() {
        skor = Math.max(0, 1000 - saniye - yanlisSayisi * 60);
        skorLabel.setText("Skor: " + skor);
    }

    private void ipucuGuncelle() {
        String gosterge = "Ipucu: "
            + (ipucuHakki >= 1 ? "[+]" : "[ ]")
            + (ipucuHakki >= 2 ? "[+]" : "[ ]")
            + (ipucuHakki >= 3 ? "[+]" : "[ ]");
        ipucuLabel.setText(gosterge);
        ipucuLabel.setForeground(ipucuHakki > 0 ? new Color(0, 137, 123) : new Color(160, 160, 160));
    }

    private void oyunuKaydet(boolean kazandi) {
        try {
            new File(OYUNLAR_DOSYA).getParentFile().mkdirs();
            try (PrintWriter pw = new PrintWriter(new FileWriter(OYUNLAR_DOSYA, true))) {
                String sonuc = kazandi ? "KAZANDI" : "KAYBETTI";
                String tarih = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                pw.println("[" + sonuc + "]"
                    + "  Kelime: " + gizliKelime
                    + "  |  Sure: " + saniye + " saniye"
                    + "  |  Tarih: " + tarih
                    + "  |  Skor: " + skor
                    + "  |  Zorluk: " + zorluk.ad);
            }
        } catch (IOException e) {
            System.err.println("oyunlar.txt yazilamadi: " + e.getMessage());
        }
    }

    private boolean sifreDogruMu(String girilen) {
        try (BufferedReader br = new BufferedReader(new FileReader(SifreEkrani.SIFRE_DOSYA))) {
            String kayitli = br.readLine();
            return kayitli != null && kayitli.trim().equals(girilen);
        } catch (IOException e) { return false; }
    }

    // ── UI fabrika metotları ──────────────────────────────────────────
    private static JLabel bilgiEtiketi(String text, int size, int style, Color renk) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(renk);
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        return lbl;
    }

    private static JButton renkliDugme(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private static Border titledBorder(String baslik) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 210), 1, true),
            baslik, TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 11), new Color(80, 80, 100));
    }
}
