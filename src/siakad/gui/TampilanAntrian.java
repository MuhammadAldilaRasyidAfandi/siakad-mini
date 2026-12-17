package siakad.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import siakad.model.Mahasiswa;
import siakad.struktur.QueueCircular;

/** Menggambar isi array melingkar sebuah loket, lengkap dengan penunjuk "dilayani berikutnya" dan "masuk terakhir". */
class TampilanAntrian extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int W = 112, H = 66, GAP = 10, X0 = 8, Y0 = 44;
    private transient final QueueCircular<Mahasiswa> q;

    TampilanAntrian(QueueCircular<Mahasiswa> q) {
        this.q = q;
        setOpaque(false);
        setPreferredSize(new Dimension(X0 * 2 + q.getKapasitas() * (W + GAP) - GAP, 150));
        setToolTipText("");
        getAccessibleContext().setAccessibleName("Gambar isi antrian");
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = (e.getX() - X0) / (W + GAP);
        if (i < 0 || i >= q.getKapasitas() || (e.getX() - X0) % (W + GAP) > W) {
            return null;
        }
        Mahasiswa m = q.isiSel(i);
        return m == null ? "Slot " + i + ": kosong" : "Slot " + i + ": " + m.getNama() + " (NIM " + m.getNim() + ")";
    }

    private static String pangkas(String s, int lebar, FontMetrics fm) {
        if (fm.stringWidth(s) <= lebar) {
            return s;
        }
        while (s.length() > 1 && fm.stringWidth(s + "...") > lebar) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Ui.aa(g2);
        int depan = q.indeksDepan(), belakang = q.indeksBelakang();
        for (int i = 0; i < q.getKapasitas(); i++) {
            int x = X0 + i * (W + GAP);
            Mahasiswa m = q.isiSel(i);
            if (m != null) {
                g2.setColor(Tema.UTAMA_MUDA);
                g2.fillRoundRect(x, Y0, W, H, 12, 12);
                g2.setColor(Tema.UTAMA);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(x, Y0, W, H, 12, 12);
                g2.setFont(Tema.fb(14.5f));
                g2.setColor(Tema.TEKS);
                String depanNama = m.getNama().split(" ")[0];
                g2.drawString(pangkas(depanNama, W - 20, g2.getFontMetrics()), x + 10, Y0 + 28);
                g2.setFont(Tema.f(12.5f));
                g2.setColor(Tema.REDUP);
                g2.drawString("NIM ..." + String.format("%04d", m.getNim() % 10000), x + 10, Y0 + 50);
            } else {
                g2.setColor(new Color(0xA7B1BB));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {5f, 5f}, 0f));
                g2.drawRoundRect(x, Y0, W, H, 12, 12);
                g2.setFont(Tema.f(13));
                g2.setColor(Tema.REDUP);
                String s = "kosong";
                g2.drawString(s, x + (W - g2.getFontMetrics().stringWidth(s)) / 2, Y0 + 38);
            }
            g2.setFont(Tema.f(12.5f));
            g2.setColor(Tema.REDUP);
            String nomor = "slot " + i;
            g2.drawString(nomor, x + (W - g2.getFontMetrics().stringWidth(nomor)) / 2, Y0 + H + 20);
        }
        if (depan >= 0) {
            penunjuk(g2, depan, "Dilayani berikutnya", Tema.UTAMA_GELAP, Tema.UTAMA);
        }
        if (belakang >= 0 && belakang != depan) {
            penunjuk(g2, belakang, "Masuk terakhir", Tema.SOROT_TEKS, Tema.SOROT_TEPI);
        }
        g2.dispose();
    }

    private void penunjuk(Graphics2D g2, int slot, String teks, Color huruf, Color panah) {
        int cx = X0 + slot * (W + GAP) + W / 2;
        g2.setFont(Tema.fb(13));
        FontMetrics fm = g2.getFontMetrics();
        int tx = Math.max(2, Math.min(getWidth() - fm.stringWidth(teks) - 2, cx - fm.stringWidth(teks) / 2));
        g2.setColor(huruf);
        g2.drawString(teks, tx, 17);
        g2.setColor(panah);
        g2.fillPolygon(new int[] {cx - 8, cx + 8, cx}, new int[] {25, 25, 38}, 3);
    }
}
