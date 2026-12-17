package siakad.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.JPanel;
import siakad.model.Mahasiswa;
import siakad.struktur.BinaryTree;

/**
 * Menggambar binary search tree. Posisi mendatar mengikuti urutan inorder sehingga tidak ada node
 * yang bertumpuk. Node bisa diklik; jalur pencarian dan urutan kunjungan dapat disorot.
 */
class TampilanPohon extends JPanel {
    private static final long serialVersionUID = 1L;
    interface Pemilih {
        void dipilih(long nim);
    }

    private static final class Titik {
        final BinaryTree.Simpul s;
        int kol, baris;
        Titik kiri, kanan;

        Titik(BinaryTree.Simpul s) {
            this.s = s;
        }
    }

    private static final int R = 26, DX_MIN = 50, DX_MAX = 78, DY = 88, PAD = 34;
    private final ArrayList<Titik> semua = new ArrayList<Titik>();
    private transient Titik akar;
    private int jumlah, maksBaris;
    private long[] jalur = new long[0];
    private long ditemukan = -1, terpilih = -1;
    private long[] urutan = new long[0];
    private int urutanSampai = 0;
    private transient Pemilih pemilih;

    TampilanPohon() {
        setBackground(Color.WHITE);
        setToolTipText("");
        getAccessibleContext().setAccessibleName("Gambar pohon pencarian");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Titik t = titikDi(e.getPoint());
                if (t != null && pemilih != null) {
                    pemilih.dipilih(t.s.data.getNim());
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(titikDi(e.getPoint()) != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    void setPemilih(Pemilih p) {
        this.pemilih = p;
    }

    void set(BinaryTree.Simpul root) {
        semua.clear();
        jumlah = 0;
        maksBaris = 0;
        akar = bangun(root, 0);
        setPreferredSize(akar == null ? new Dimension(400, 150)
                : new Dimension(Math.max(300, jumlah * DX_MIN + 2 * PAD), (maksBaris + 1) * DY + PAD + 20));
        revalidate();
        repaint();
    }

    private Titik bangun(BinaryTree.Simpul s, int baris) {
        if (s == null) {
            return null;
        }
        Titik t = new Titik(s);
        t.kiri = bangun(s.kiri, baris + 1);
        t.kol = jumlah++;
        t.baris = baris;
        maksBaris = Math.max(maksBaris, baris);
        t.kanan = bangun(s.kanan, baris + 1);
        semua.add(t);
        return t;
    }

    void sorot(long[] jalur, long ditemukan) {
        this.jalur = jalur;
        this.ditemukan = ditemukan;
        this.urutan = new long[0];
        this.urutanSampai = 0;
        repaint();
    }

    void setUrutan(long[] urutan, int sampai) {
        this.urutan = urutan;
        this.urutanSampai = sampai;
        this.jalur = new long[0];
        this.ditemukan = -1;
        repaint();
    }

    void setTerpilih(long nim) {
        this.terpilih = nim;
        repaint();
    }

    void bersihkanSorotan() {
        sorot(new long[0], -1);
    }

    /** Jarak antarnode: selebar mungkin supaya pohon pas dengan jendela, tetapi tidak kurang dari DX_MIN. */
    private int dx() {
        int lebar = getWidth() > 0 ? getWidth() : 880;
        return Math.max(DX_MIN, Math.min(DX_MAX, (lebar - 2 * PAD) / Math.max(1, jumlah)));
    }

    private int px(Titik t) {
        int d = dx();
        return PAD + t.kol * d + d / 2;
    }

    private int py(Titik t) {
        return PAD / 2 + t.baris * DY + R + 4;
    }

    private Titik titikDi(Point p) {
        for (Titik t : semua) {
            int dx = p.x - px(t), dy = p.y - py(t);
            if (dx * dx + dy * dy <= R * R) {
                return t;
            }
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Titik t = titikDi(e.getPoint());
        if (t == null) {
            return null;
        }
        Mahasiswa m = t.s.data;
        return m.getNama() + " | NIM " + m.getNim() + " | IPK " + String.format("%.2f", m.getIpk()) + " (klik untuk menelusuri jalurnya)";
    }

    private static int indeks(long[] a, long x, int batas) {
        for (int i = 0; i < Math.min(batas, a.length); i++) {
            if (a[i] == x) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Ui.aa(g2);
        if (akar == null) {
            g2.setFont(Tema.f(15));
            g2.setColor(Tema.REDUP);
            String s = "Pohon masih kosong. Tambahkan mahasiswa di halaman Data Mahasiswa.";
            g2.drawString(s, Math.max(12, (getWidth() - g2.getFontMetrics().stringWidth(s)) / 2), getHeight() / 2);
        } else {
            garis(g2, akar);
            for (Titik t : semua) {
                simpul(g2, t);
            }
        }
        g2.dispose();
    }

    private void garis(Graphics2D g2, Titik t) {
        g2.setStroke(new BasicStroke(1.8f));
        g2.setColor(new Color(0x8FA0AE));
        if (t.kiri != null) {
            g2.drawLine(px(t), py(t), px(t.kiri), py(t.kiri));
            garis(g2, t.kiri);
        }
        if (t.kanan != null) {
            g2.drawLine(px(t), py(t), px(t.kanan), py(t.kanan));
            garis(g2, t.kanan);
        }
    }

    private void simpul(Graphics2D g2, Titik t) {
        Mahasiswa m = t.s.data;
        long nim = m.getNim();
        int x = px(t), y = py(t);
        int urut = indeks(urutan, nim, urutanSampai);
        boolean saatIni = urut >= 0 && urut == urutanSampai - 1;
        boolean dilalui = indeks(jalur, nim, jalur.length) >= 0;
        Color isi = Color.WHITE, tepi = Tema.UTAMA, huruf = Tema.TEKS;
        if (nim == ditemukan || saatIni) {
            isi = Tema.UTAMA;
            huruf = Color.WHITE;
        } else if (dilalui || urut >= 0) {
            isi = Tema.SOROT;
            tepi = Tema.SOROT_TEPI;
        }
        if (nim == terpilih) {
            g2.setColor(Tema.FOKUS);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x - R - 5, y - R - 5, 2 * R + 10, 2 * R + 10);
        }
        g2.setColor(isi);
        g2.fillOval(x - R, y - R, 2 * R, 2 * R);
        g2.setColor(tepi);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawOval(x - R, y - R, 2 * R, 2 * R);
        String kode = m.getNim() % 10000 < 1000 ? String.format("%04d", m.getNim() % 10000) : String.valueOf(m.getNim() % 10000);
        g2.setFont(Tema.fb(15));
        g2.setColor(huruf);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(kode, x - fm.stringWidth(kode) / 2, y + fm.getAscent() / 2 - 1);
        String nama = m.getNama().split(" ")[0];
        g2.setFont(Tema.f(12.5f));
        g2.setColor(Tema.REDUP);
        fm = g2.getFontMetrics();
        g2.drawString(nama, x - fm.stringWidth(nama) / 2, y + R + 17);
        if (urut >= 0) {
            g2.setColor(Tema.SOROT_TEKS);
            g2.fillOval(x + R - 14, y - R - 8, 24, 24);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.fb(12.5f));
            String no = String.valueOf(urut + 1);
            g2.drawString(no, x + R - 2 - g2.getFontMetrics().stringWidth(no) / 2, y - R + 9);
        }
    }
}
