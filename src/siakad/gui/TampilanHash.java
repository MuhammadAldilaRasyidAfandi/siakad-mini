package siakad.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import siakad.model.Mahasiswa;
import siakad.struktur.HashOpenAddressing;

/** Menggambar seluruh slot tabel hash dalam kisi yang kolomnya menyesuaikan lebar jendela. */
class TampilanHash extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int W = 100, H = 58, GAP = 8, PAD = 10;
    private transient HashOpenAddressing h;
    private int[] jalur = new int[0];
    private boolean ketemu;
    private int kolomTerakhir = -1;

    TampilanHash() {
        setBackground(Color.WHITE);
        setToolTipText("");
        getAccessibleContext().setAccessibleName("Gambar tabel hash");
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (kolom() != kolomTerakhir) {
                    kolomTerakhir = kolom();
                    revalidate();
                    repaint();
                }
            }
        });
    }

    void set(HashOpenAddressing h, int[] jalur, boolean ketemu) {
        this.h = h;
        this.jalur = jalur;
        this.ketemu = ketemu;
        revalidate();
        repaint();
    }

    private int kolom() {
        int lebar = getWidth() > 0 ? getWidth() : 880;
        return Math.max(1, (lebar - 2 * PAD + GAP) / (W + GAP));
    }

    @Override
    public Dimension getPreferredSize() {
        if (h == null) {
            return new Dimension(300, 100);
        }
        int baris = (h.ukuran() + kolom() - 1) / kolom();
        return new Dimension(300, 2 * PAD + baris * (H + GAP) - GAP);
    }

    /** Menggulung halaman agar sel-sel yang diperiksa (dari yang pertama sampai terakhir) terlihat. */
    void tampilkan(final int[] sel) {
        if (sel.length == 0) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                int k = kolom();
                java.awt.Rectangle gabung = null;
                for (int i : new int[] {sel[0], sel[sel.length - 1]}) {
                    java.awt.Rectangle r = new java.awt.Rectangle(PAD + (i % k) * (W + GAP), PAD + (i / k) * (H + GAP), W, H);
                    gabung = gabung == null ? r : gabung.union(r);
                }
                scrollRectToVisible(gabung);
            }
        });
    }

    private int selDi(int px, int py) {
        int k = kolom();
        int c = (px - PAD) / (W + GAP), r = (py - PAD) / (H + GAP);
        if (px < PAD || py < PAD || c >= k || (px - PAD) % (W + GAP) > W || (py - PAD) % (H + GAP) > H) {
            return -1;
        }
        int i = r * k + c;
        return h != null && i < h.ukuran() ? i : -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = selDi(e.getX(), e.getY());
        if (i < 0) {
            return null;
        }
        Mahasiswa m = h.itemDiSel(i);
        if (m != null) {
            return "Slot " + i + ": " + m.getNama() + " (NIM " + m.getNim() + ")";
        }
        return h.isBekasHapus(i) ? "Slot " + i + ": bekas hapus (pernah terisi, lalu dihapus)" : "Slot " + i + ": kosong";
    }

    private int urutCek(int sel) {
        for (int i = 0; i < jalur.length; i++) {
            if (jalur[i] == sel) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (h == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Ui.aa(g2);
        int k = kolom();
        for (int i = 0; i < h.ukuran(); i++) {
            int x = PAD + (i % k) * (W + GAP), y = PAD + (i / k) * (H + GAP);
            Mahasiswa m = h.itemDiSel(i);
            int urut = urutCek(i);
            boolean akhir = ketemu && urut >= 0 && urut == jalur.length - 1;
            Color isi, tepi, huruf = Tema.TEKS, redup = Tema.REDUP;
            boolean putus = false;
            if (akhir) {
                isi = Tema.UTAMA;
                tepi = Tema.UTAMA_GELAP;
                huruf = Color.WHITE;
                redup = Color.WHITE;
            } else if (urut >= 0) {
                isi = Tema.SOROT;
                tepi = Tema.SOROT_TEPI;
            } else if (m != null) {
                isi = Tema.UTAMA_MUDA;
                tepi = Tema.UTAMA;
            } else if (h.isBekasHapus(i)) {
                isi = new Color(0xE6EAEE);
                tepi = new Color(0x8793A0);
                putus = true;
            } else {
                isi = Color.WHITE;
                tepi = new Color(0xA7B1BB);
                putus = true;
            }
            g2.setColor(isi);
            g2.fillRoundRect(x, y, W, H, 10, 10);
            g2.setColor(tepi);
            g2.setStroke(putus ? new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {5f, 5f}, 0f)
                    : new BasicStroke(1.8f));
            g2.drawRoundRect(x, y, W, H, 10, 10);
            g2.setFont(Tema.f(11.5f));
            g2.setColor(redup);
            g2.drawString("slot " + i, x + 8, y + 16);
            if (m != null) {
                g2.setFont(Tema.fb(13.5f));
                g2.setColor(huruf);
                g2.drawString(m.getNama().split(" ")[0], x + 8, y + 34);
                g2.setFont(Tema.f(12));
                g2.setColor(redup);
                g2.drawString("NIM ..." + String.format("%04d", m.getNim() % 10000), x + 8, y + 50);
            } else {
                g2.setFont(Tema.f(12.5f));
                g2.setColor(Tema.REDUP);
                String s = h.isBekasHapus(i) ? "bekas hapus" : "kosong";
                g2.drawString(s, x + 8, y + 40);
            }
            if (urut >= 0) {
                g2.setColor(akhir ? Color.WHITE : Tema.SOROT_TEKS);
                g2.fillOval(x + W - 25, y + 4, 21, 21);
                g2.setColor(akhir ? Tema.UTAMA_GELAP : Color.WHITE);
                g2.setFont(Tema.fb(12));
                String no = String.valueOf(urut + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(no, x + W - 14 - fm.stringWidth(no) / 2, y + 19);
            }
        }
        g2.dispose();
    }
}
