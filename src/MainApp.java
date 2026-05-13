import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class MainApp extends JFrame {
    private BST bst = new BST();
    private MyHashTable hashTable = new MyHashTable();
    private ArrayList<Product> tumKiyafetler = new ArrayList<>();
    private HistoryStack kombinGecmisi = new HistoryStack();
    private int idCounter = 0;

    private JTextArea displayArea = new JTextArea();
    private JPanel graphContainer = new JPanel(new BorderLayout());
    private JSplitPane splitPane;

    private JPanel actionPanel = new JPanel();

    private final String[] KATEGORILER = {"Üst Giyim", "Alt Giyim", "Ayakkabı", "Dış Giyim"};
    private final String[] MEVSIMLER = {"Yazlık", "Kışlık", "Baharlık"};

    public MainApp() {
        setTitle("Akıllı Gardırop: Modern Dashboard ve Entegre Analiz Sistemi");
        setSize(1250, 900);
        //tüm program kapansın Ramide bıraksın
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));//küçülüp büyüyünce pencere kaymasın butonlşar

        JPanel menuPanel = new JPanel(new GridLayout(10, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton btnAdd = new JButton("Yeni Kıyafet Ekle");
        JButton btnList = new JButton("Envanteri Listele (BST)");
        JButton btnKombin = new JButton("Mevsimsel Kombin Yap");

        String[] veriBoyutlari = {"1000", "5000", "10000", "20000", "50000", "100000"};
        JComboBox<String> cbDataSize = new JComboBox<>(veriBoyutlari);
        cbDataSize.setSelectedItem("10000");
        cbDataSize.setBorder(BorderFactory.createTitledBorder("Test Veri Boyutu:"));
        cbDataSize.setBackground(Color.WHITE);

        JButton btnSearch = new JButton("Dinamik Test ve Grafik Çiz");
        JButton btnReport = new JButton("Gardırop Özeti (Rapor)");

        btnAdd.addActionListener(e -> showEklePanel());
        btnKombin.addActionListener(e -> showKombinPanel());

        btnList.addActionListener(e -> { //özyinelemeli bst inorder liste
            panelleriGizle();
            displayArea.setText("--- GARDIROP ENVANTERİ (ID SIRALI) ---\n");
            bstListele(bst.root);
        });

        btnReport.addActionListener(e -> {
            panelleriGizle();
            raporCikar();
        });

        btnSearch.addActionListener(e -> {
            actionPanel.setVisible(false);
            //secilen degeri comboboxtaki işlem için inte
            dinamikPerformansAnalizi(Integer.parseInt((String) cbDataSize.getSelectedItem()));
        });
        //butonları sol panele ekleme
        menuPanel.add(btnAdd); menuPanel.add(btnList); menuPanel.add(btnKombin);
        menuPanel.add(cbDataSize); menuPanel.add(btnSearch); menuPanel.add(btnReport);

        displayArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        displayArea.setEditable(false);
        //ekran bölme
        splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(new JScrollPane(displayArea));

        graphContainer.setBackground(Color.WHITE);
        splitPane.setBottomComponent(null);//ilk başta grafik gizleme

        actionPanel.setVisible(false);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
        centerWrapper.add(actionPanel, BorderLayout.NORTH);
        centerWrapper.add(splitPane, BorderLayout.CENTER);

        add(menuPanel, BorderLayout.WEST);
        add(centerWrapper, BorderLayout.CENTER);

        ornekVerileriYukle100Mevsimsel();
        setVisible(true);
    }

    private void panelleriGizle() {
        actionPanel.setVisible(false);
        grafigiGizle();
    }

    private void grafigiGoster() {
        splitPane.setBottomComponent(graphContainer);
        splitPane.setDividerLocation(getHeight() / 2);
    }

    private void grafigiGizle() {
        splitPane.setBottomComponent(null);
    }
       //ignorecase kontrol
    private String formatMetin(String text) {
        if (text == null || text.trim().isEmpty()) return "";
        text = text.trim();
        //iki kelime girdiyse boslugu keserek diziye ayırır(acık mavi)
        String[] kelimeler = text.split("\\s+");
        StringBuilder formatli = new StringBuilder();

        for (String k : kelimeler) {
            if (k.length() > 0) {
                //ilk harfini büyüt ve ekle
                formatli.append(k.substring(0, 1).toUpperCase());
                if (k.length() > 1) {
                    formatli.append(k.substring(1).toLowerCase());
                }
                formatli.append(" ");
            }
        }
        return formatli.toString().trim();
    }

    private void showEklePanel() {
        grafigiGizle();
        actionPanel.removeAll();
        actionPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Hızlı Ürün Ekleme Paneli"));
        actionPanel.setBackground(new Color(240, 248, 255));

        JTextField txtName = new JTextField(12);
        JComboBox<String> cbCat = new JComboBox<>(KATEGORILER);
        JComboBox<String> cbSeason = new JComboBox<>(MEVSIMLER);
        JTextField txtColor = new JTextField(10);

        JButton btnSave = new JButton("Sisteme Kaydet");
        btnSave.setBackground(new Color(142, 68, 173));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 12));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);
        btnSave.setBorderPainted(false);

        actionPanel.add(new JLabel("Ürün Adı:")); actionPanel.add(txtName);
        actionPanel.add(new JLabel("Kategori:")); actionPanel.add(cbCat);
        actionPanel.add(new JLabel("Mevsim:")); actionPanel.add(cbSeason);
        actionPanel.add(new JLabel("Renk:")); actionPanel.add(txtColor);
        actionPanel.add(btnSave);

        btnSave.addActionListener(e -> {
            if (!txtName.getText().trim().isEmpty() && !txtColor.getText().trim().isEmpty()) {
                String temizAd = formatMetin(txtName.getText());
                String temizRenk = formatMetin(txtColor.getText());
                //çoklu ekleme tüm veri yapılarına yollama
                ekle(++idCounter, temizAd, (String)cbCat.getSelectedItem(), temizRenk, (String)cbSeason.getSelectedItem());
                displayArea.setText(">> YENİ ÜRÜN BAŞARIYLA EKLENDİ: " + temizAd + " (" + temizRenk + ") - ID: " + idCounter + "\n");
                txtName.setText(""); txtColor.setText("");
            } else {
                displayArea.setText("!! Lütfen ürün adı ve renk alanlarını boş bırakmayınız.\n");
            }
        });

        actionPanel.setVisible(true);
        actionPanel.revalidate();
        actionPanel.repaint();
    }
        //kombin seçme
    private void showKombinPanel() {
        actionPanel.removeAll();
        actionPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Akıllı Kombin Asistanı"));
        actionPanel.setBackground(new Color(255, 250, 240));

        Set<String> renkler = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Product p : tumKiyafetler) renkler.add(p.getColor());
        String[] renkDizisi = renkler.toArray(new String[0]);

        String[] disGiyimRenkleri = new String[renkDizisi.length + 1];
        disGiyimRenkleri[0] = "Yok (İstemiyorum)";
        System.arraycopy(renkDizisi, 0, disGiyimRenkleri, 1, renkDizisi.length);

        JComboBox<String> cbMevsim = new JComboBox<>(MEVSIMLER);
        JComboBox<String> cbUst = new JComboBox<>(renkDizisi);
        JComboBox<String> cbAlt = new JComboBox<>(renkDizisi);
        JComboBox<String> cbAyakkabi = new JComboBox<>(renkDizisi);
        JComboBox<String> cbDis = new JComboBox<>(disGiyimRenkleri);

        JButton btnCreate = new JButton("Kombini Oluştur");
        btnCreate.setBackground(new Color(142, 68, 173));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Arial", Font.BOLD, 12));
        btnCreate.setFocusPainted(false);
        btnCreate.setOpaque(true);
        btnCreate.setBorderPainted(false);

        actionPanel.add(new JLabel("Mevsim:")); actionPanel.add(cbMevsim);
        actionPanel.add(new JLabel("Üst:")); actionPanel.add(cbUst);
        actionPanel.add(new JLabel("Alt:")); actionPanel.add(cbAlt);
        actionPanel.add(new JLabel("Ayakkabı:")); actionPanel.add(cbAyakkabi);
        actionPanel.add(new JLabel("Dış Giyim:")); actionPanel.add(cbDis);
        actionPanel.add(btnCreate);

        btnCreate.addActionListener(e -> {
            olusturMevsimsel((String)cbMevsim.getSelectedItem(), (String)cbUst.getSelectedItem(), (String)cbAlt.getSelectedItem(), (String)cbAyakkabi.getSelectedItem(), (String)cbDis.getSelectedItem());
        });

        actionPanel.setVisible(true);
        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private void olusturMevsimsel(String mevsim, String rUst, String rAlt, String rAyakkabi, String rDis) {
        Product ust = null, alt = null, ayakkabi = null, dis = null;
            //ölcüme baslama
        long startArray = System.nanoTime();
        //hash kullanamayız mecbur arıcaz diziyi bastan sonra
        for (Product p : tumKiyafetler) {
            if (p.getSeason().equals(mevsim)) {
                if (p.getColor().equalsIgnoreCase(rUst) && p.getCategory().equals("Üst Giyim")) ust = p;
                if (p.getColor().equalsIgnoreCase(rAlt) && p.getCategory().equals("Alt Giyim")) alt = p;
                if (p.getColor().equalsIgnoreCase(rAyakkabi) && p.getCategory().equals("Ayakkabı")) ayakkabi = p;
                if (!rDis.equals("Yok (İstemiyorum)") && p.getColor().equalsIgnoreCase(rDis) && p.getCategory().equals("Dış Giyim")) dis = p;
            }
        }
        long endArray = System.nanoTime();//ölcüm bitirme

        displayArea.setText("=== " + mevsim.toUpperCase() + " KOMBİNİ ===\n");
        if (ust != null && alt != null && ayakkabi != null) {
            // ID bilgisi eklendi artık
            displayArea.append("- Üst: " + ust.getName() + " (" + ust.getColor() + ") - ID: " + ust.getId() + "\n");
            displayArea.append("- Alt: " + alt.getName() + " (" + alt.getColor() + ") - ID: " + alt.getId() + "\n");
            displayArea.append("- Ayakkabı: " + ayakkabi.getName() + " (" + ayakkabi.getColor() + ") - ID: " + ayakkabi.getId() + "\n");
            if (dis != null) displayArea.append("- Dış Giyim: " + dis.getName() + " (" + dis.getColor() + ") - ID: " + dis.getId() + "\n");
            else if (!rDis.equals("Yok (İstemiyorum)")) displayArea.append("- Dış Giyim: Uygun parça bulunamadı.\n");

            kombinGecmisi.push(ust);//Rama kaydetme
            displayArea.append("\n>> Kombin başarıyla oluşturuldu ve geçmişe kaydedildi.\n");
                //dizide bulduk idleri artık hash kullanma
            long startHash = System.nanoTime();
            hashTable.get(ust.getId()); hashTable.get(alt.getId()); hashTable.get(ayakkabi.getId());
            if(dis != null) hashTable.get(dis.getId());
            long endHash = System.nanoTime();

            //sonuc yazdırma
            displayArea.append("\n[ KOMBİN PERFORMANS ANALİZİ ]\n");
            displayArea.append("Gardıropta Tek Tek Arama (Dizi) : " + (endArray - startArray) + " ns\n");
            displayArea.append("Parçalara Direkt Erişim (Hash)  : " + (endHash - startHash) + " ns\n");

            graphContainer.removeAll();
            graphContainer.add(new BarChartPaneli((endArray - startArray), (endHash - startHash)), BorderLayout.CENTER);
            graphContainer.revalidate();
            graphContainer.repaint();
            grafigiGoster();

        } else {
            grafigiGizle();
            displayArea.append("HATA: Zorunlu temel parçalar (Üst, Alt, Ayakkabı) eksik!\n");
        }
    }

    private void dinamikPerformansAnalizi(int maxSize) {
        displayArea.setText("--- DİNAMİK PERFORMANS ANALİZİ (" + maxSize + " VERİ) ---\n");
        displayArea.append(">> Gerçekçi veriler üretiliyor, lütfen bekleyin...\n\n");
        displayArea.append(String.format("%-15s | %-15s | %-15s\n", "Veri Sayısı", "Dizi O(n) (ns)", "Hash O(1) (ns)"));
            //belirlediğimiz veri sayısına göre grafikteki veirleri bölme
        int adimSayisi = 10;
        int adimBuyuklugu = maxSize / adimSayisi;

        java.util.List<Integer> xData = new ArrayList<>();
        java.util.List<Long> yArray = new ArrayList<>();
        java.util.List<Long> yHash = new ArrayList<>();

        String[] testRenkler = {"Siyah", "Beyaz", "Mavi", "Kırmızı", "Yeşil", "Sarı", "Bej", "Bordo"};
        String[] ustTipler = {"Tişört", "Gömlek", "Kazak", "Sweatshirt", "Bluz", "Polo Yaka"};
        String[] altTipler = {"Jean", "Kumaş Pantolon", "Şort", "Etek", "Eşofman", "Chino Pantolon"};
        String[] ayakTipler = {"Sneaker", "Bot", "Sandalet", "Spor Ayakkabı", "Loafer", "Topuklu"};
        String[] disTipler = {"Mont", "Trençkot", "Kaban", "Ceket", "Deri Ceket", "Yelek"};

        Random rnd = new Random();
        ArrayList<Product> devasaDizi = null;
        //jvm ısınsın diye boş test
        for(int i=0; i<10000; i++) Math.pow(i, 2);

        for (int n = adimBuyuklugu; n <= maxSize; n += adimBuyuklugu) {
            ArrayList<Product> testDizi = new ArrayList<>();
            MyHashTable testHash = new MyHashTable();
                    //sahte veriler n tane
            for (int i = 0; i < n; i++) {
                String r = testRenkler[rnd.nextInt(testRenkler.length)];
                String m = MEVSIMLER[rnd.nextInt(MEVSIMLER.length)];
                String k = KATEGORILER[rnd.nextInt(KATEGORILER.length)];
                String urunAdi = "";

                if (k.equals("Üst Giyim")) urunAdi = r + " " + ustTipler[rnd.nextInt(ustTipler.length)];
                else if (k.equals("Alt Giyim")) urunAdi = r + " " + altTipler[rnd.nextInt(altTipler.length)];
                else if (k.equals("Ayakkabı")) urunAdi = r + " " + ayakTipler[rnd.nextInt(ayakTipler.length)];
                else if (k.equals("Dış Giyim")) urunAdi = r + " " + disTipler[rnd.nextInt(disTipler.length)];

                Product p = new Product(i + 50000, urunAdi, k, r, m);
                testDizi.add(p); testHash.put(p);
            }
            if (n == maxSize) devasaDizi = testDizi;

            int arananId = 50000 + (n - 1); //en sondaki worst case
            long totalArrayTime = 0, totalHashTime = 0;
            int testTekrari = 100;
                //100 kere yapıp sapmalardan dolayı ort alıyoz
            for(int t=0; t<testTekrari; t++) {
                long s1 = System.nanoTime();
                for(Product p : testDizi) { if(p.getId() == arananId) break; }
                //total array zaman
                totalArrayTime += (System.nanoTime() - s1);

                long s2 = System.nanoTime();
                testHash.get(arananId);
                //total hash zaman
                totalHashTime += (System.nanoTime() - s2);
            }

            long avgArray = totalArrayTime / testTekrari;
            long avgHash = totalHashTime / testTekrari;

            xData.add(n); yArray.add(avgArray); yHash.add(avgHash);
            displayArea.append(String.format("%-15d | %-15d | %-15d\n", n, avgArray, avgHash));
        }
            //grafik kısmı
        graphContainer.removeAll();
        graphContainer.add(new GrafikPaneli(xData, yArray, yHash), BorderLayout.CENTER);
        graphContainer.revalidate();
        graphContainer.repaint();
        grafigiGoster();

        if (devasaDizi != null) {
            String hedefMevsim = MEVSIMLER[rnd.nextInt(MEVSIMLER.length)];
            String rUst = testRenkler[rnd.nextInt(testRenkler.length)];
            String rAlt = testRenkler[rnd.nextInt(testRenkler.length)];
            String rAya = testRenkler[rnd.nextInt(testRenkler.length)];
            String rDis = testRenkler[rnd.nextInt(testRenkler.length)];

            displayArea.append("\n------------------------------------------------------------\n");
            displayArea.append("[ " + maxSize + " ÜRÜNLÜK YENİ VERİ SETİNDEN RENKLİ KOMBİN ]\n");
            displayArea.append(">> Mevsim: " + hedefMevsim + "\n\n");

            Product ust = null, alt = null, ayakkabi = null, dis = null;

            long startKombin = System.nanoTime();
            for (Product p : devasaDizi) {
                if (p.getSeason().equals(hedefMevsim)) {
                    if (ust == null && p.getCategory().equals("Üst Giyim") && p.getColor().equals(rUst)) ust = p;
                    else if (alt == null && p.getCategory().equals("Alt Giyim") && p.getColor().equals(rAlt)) alt = p;
                    else if (ayakkabi == null && p.getCategory().equals("Ayakkabı") && p.getColor().equals(rAya)) ayakkabi = p;
                    else if (dis == null && p.getCategory().equals("Dış Giyim") && p.getColor().equals(rDis)) dis = p;
                }
            }
            long endKombin = System.nanoTime();

            if (ust != null && alt != null && ayakkabi != null) {
                // id bilgisi eklendi
                displayArea.append("- Üst: " + ust.getName() + " (" + ust.getColor() + ") - ID: " + ust.getId() + "\n");
                displayArea.append("- Alt: " + alt.getName() + " (" + alt.getColor() + ") - ID: " + alt.getId() + "\n");
                displayArea.append("- Ayakkabı: " + ayakkabi.getName() + " (" + ayakkabi.getColor() + ") - ID: " + ayakkabi.getId() + "\n");
                if (dis != null) displayArea.append("- Dış Giyim: " + dis.getName() + " (" + dis.getColor() + ") - ID: " + dis.getId() + "\n");

                displayArea.append("\n* SONUÇ: " + maxSize + " ürün tarandı.\n");
                displayArea.append("* Süre: " + (endKombin - startKombin) + " nanosaniye.\n");
            } else {
                displayArea.append(">> Bu renkli kombin için eksik parçalar çıktı, butona tekrar basınız.\n");
            }
        }
    }
        //javanın kendi grafik motoru ile sıfırdan çizim
    class GrafikPaneli extends JPanel {
        private java.util.List<Integer> xData;
        private java.util.List<Long> yArray;
        private java.util.List<Long> yHash;

        public GrafikPaneli(java.util.List<Integer> x, java.util.List<Long> yArr, java.util.List<Long> yHsh) {
            this.xData = x; this.yArray = yArr; this.yHash = yHsh;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            //kenar yumuşatma
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padding = 50;
            int width = getWidth();
            int height = getHeight();
                //x y eksen çizgisi
            g2.drawLine(padding, height - padding, padding, padding);
            g2.drawLine(padding, height - padding, width - padding, height - padding);
                //ekrana sığdırma verileri
            long maxY = Math.max(Collections.max(yArray), Collections.max(yHash));
            int maxX = Collections.max(xData);

            g2.setColor(Color.LIGHT_GRAY);
            for (int i = 0; i < 10; i++) {
                int yGrid = padding + i * (height - 2 * padding) / 10;
                g2.drawLine(padding, yGrid, width - padding, yGrid);
            }

            g2.setColor(Color.RED); g2.setStroke(new BasicStroke(2f));
            drawGraphLine(g2, xData, yArray, padding, width, height, maxX, maxY, true);

            g2.setColor(Color.BLUE);
            drawGraphLine(g2, xData, yHash, padding, width, height, maxX, maxY, false);

            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.setColor(Color.RED); g2.drawString("Dizi (Array) - O(n)", padding + 20, 20);
            g2.setColor(Color.BLUE); g2.drawString("Hash Table - O(1)", padding + 20, 40);
        }

        private void drawGraphLine(Graphics2D g2, java.util.List<Integer> x, java.util.List<Long> y, int pad, int w, int h, int maxX, long maxY, boolean showPoints) {
            for (int i = 0; i < x.size() - 1; i++) {
                int x1 = pad + (int) ((x.get(i) * 1.0 / maxX) * (w - 2 * pad));
                int y1 = h - pad - (int) ((y.get(i) * 1.0 / maxY) * (h - 2 * pad));
                int x2 = pad + (int) ((x.get(i+1) * 1.0 / maxX) * (w - 2 * pad));
                int y2 = h - pad - (int) ((y.get(i+1) * 1.0 / maxY) * (h - 2 * pad));
                g2.drawLine(x1, y1, x2, y2);
                if (showPoints) g2.fillOval(x1 - 4, y1 - 4, 8, 8);
            }
        }
    }

    class BarChartPaneli extends JPanel {
        long arrayTime, hashTime;
        public BarChartPaneli(long a, long h) { this.arrayTime = a; this.hashTime = h; setBackground(Color.WHITE); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight(), pad = 50;
            g2.drawLine(pad, h - pad, pad, pad);
            g2.drawLine(pad, h - pad, w - pad, h - pad);

            long maxVal = Math.max(arrayTime, hashTime);
            if (maxVal <= 0) maxVal = 1;

            int barWidth = 100;
            int gap = 120;
            int x1 = pad + gap;
            int x2 = x1 + barWidth + gap;

            int h1 = (int) ((arrayTime * 1.0 / maxVal) * (h - 2 * pad));
            int h2 = (int) ((hashTime * 1.0 / maxVal) * (h - 2 * pad));

            g2.setColor(Color.RED);
            g2.fillRect(x1, h - pad - h1, barWidth, h1);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Dizi: " + arrayTime + " ns", x1, h - pad - h1 - 10);
            g2.drawString("Dizi (Array)", x1 + 10, h - pad + 20);

            g2.setColor(Color.BLUE);
            g2.fillRect(x2, h - pad - h2, barWidth, h2);
            g2.drawString("Hash: " + hashTime + " ns", x2, h - pad - h2 - 10);
            g2.drawString("Hash Table", x2 + 10, h - pad + 20);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Mevsimsel Kombin Arama Hızı Karşılaştırması", w/2 - 150, 30);
        }
    }

    private void ornekVerileriYukle100Mevsimsel() {

        String[] renkler = {"Siyah", "Beyaz", "Mavi", "Gri", "Bej", "Kırmızı", "Yeşil", "Lacivert", "Sarı", "Bordo"};

        for(String r : renkler) {

            ekle(++idCounter, r + " Tişört", "Üst Giyim", r, "Yazlık");

            ekle(++idCounter, r + " Jean", "Alt Giyim", r, "Baharlık");

            ekle(++idCounter, r + " İnce Hırka", "Dış Giyim", r, "Yazlık");

            ekle(++idCounter, r + " Bot", "Ayakkabı", r, "Kışlık");

            ekle(++idCounter, r + " Kazak", "Üst Giyim", r, "Kışlık");

            ekle(++idCounter, r + " Pantolon", "Alt Giyim", r, "Kışlık");

            ekle(++idCounter, r + " Şort", "Alt Giyim", r, "Yazlık");

            ekle(++idCounter, r + " Sandalet", "Ayakkabı", r, "Yazlık");

            ekle(++idCounter, r + " Trençkot", "Dış Giyim", r, "Baharlık");

            ekle(++idCounter, r + " Mont", "Dış Giyim", r, "Kışlık");

            ekle(++idCounter, r + " Sweatshirt", "Üst Giyim", r, "Baharlık");

            ekle(++idCounter, r + " Sneaker", "Ayakkabı", r, "Baharlık");



        }

    }
        //3 veri yapısına dağıtım senkronizasyon
    private void ekle(int id, String ad, String kat, String renk, String mevsim) {
        Product p = new Product(id, ad, kat, renk, mevsim);
        bst.insert(p); hashTable.put(p); tumKiyafetler.add(p);
    }
        //özyinelemeli inorder tarama metodu
    private void bstListele(Node root) {
        if (root != null) { bstListele(root.left);
            displayArea.append(root.product.toString() + "\n");
            bstListele(root.right);
        }
    }
        //verileri sıralar aynı zamanda
    private void raporCikar() {
        displayArea.setText("--- DETAYLI GARDIROP RAPORU ---\n");
        displayArea.append("Toplam Kıyafet Sayısı: " + tumKiyafetler.size() + "\n\n");
        Map<String, Integer> catCounts = new TreeMap<>();
        Map<String, Integer> seasonCounts = new TreeMap<>();
        for (Product p : tumKiyafetler) {
            catCounts.put(p.getCategory(), catCounts.getOrDefault(p.getCategory(), 0) + 1);
            seasonCounts.put(p.getSeason(), seasonCounts.getOrDefault(p.getSeason(), 0) + 1);
        }
        for (var entry : catCounts.entrySet()) displayArea.append("- " + entry.getKey() + ": " + entry.getValue() + " adet\n");
        for (var entry : seasonCounts.entrySet()) displayArea.append("- " + entry.getKey() + ": " + entry.getValue() + " adet\n");
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        new MainApp();
    }
}