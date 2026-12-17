package siakad.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Component;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Komponen kecil yang dipakai bersama oleh semua halaman. */
final class Ui {
    private Ui() {}

    static final int UTAMA = 0;
    static final int SEKUNDER = 1;
    static final int BAHAYA = 2;

    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Tombol yang dilukis sendiri: warna konsisten di semua sistem, ada cincin fokus untuk pengguna keyboard. */
    static class Tombol extends JButton {
        private static final long serialVersionUID = 1L;
        private final int gaya;

        Tombol(String teks, int gaya) {
            super(teks);
            this.gaya = gaya;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(Tema.fb(14));
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(Math.max(84, fm.stringWidth(getText()) + 36), 38);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight();
            boolean aktif = isEnabled(), tekan = getModel().isPressed(), atas = getModel().isRollover();
            Color isi, tepi, huruf;
            if (!aktif) {
                isi = new Color(0xEEF1F4);
                tepi = new Color(0xD0D7DE);
                huruf = new Color(0x6B7785);
            } else if (gaya == UTAMA) {
                isi = tekan ? new Color(0x063A31) : atas ? Tema.UTAMA_GELAP : Tema.UTAMA;
                tepi = isi;
                huruf = Color.WHITE;
            } else if (gaya == BAHAYA) {
                isi = tekan ? new Color(0xF8C9C4) : atas ? Tema.BAHAYA_MUDA : Color.WHITE;
                tepi = Tema.BAHAYA;
                huruf = Tema.BAHAYA;
            } else {
                isi = tekan ? new Color(0xC3E3DB) : atas ? Tema.UTAMA_MUDA : Color.WHITE;
                tepi = Tema.UTAMA;
                huruf = Tema.UTAMA_GELAP;
            }
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setColor(tepi);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            if (isFocusOwner()) {
                g2.setColor(Tema.FOKUS);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(2, 2, w - 5, h - 5, 10, 10);
            }
            g2.setFont(getFont());
            g2.setColor(huruf);
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(getText())) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            BasicGraphicsUtils.drawStringUnderlineCharAt(g2, getText(), getDisplayedMnemonicIndex(), x, y);
            g2.dispose();
        }
    }

    static Tombol tombol(String teks, int gaya, int mnemonic, String tip, ActionListener a) {
        Tombol b = new Tombol(teks, gaya);
        if (mnemonic != 0) {
            b.setMnemonic(mnemonic);
        }
        b.setToolTipText(tip);
        b.addActionListener(a);
        return b;
    }

    /** Kolom isian dengan teks petunjuk yang tampil saat kosong. */
    static class Isian extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String petunjuk;

        Isian(String petunjuk, int kolom) {
            super(kolom);
            this.petunjuk = petunjuk;
            setFont(Tema.f(14));
            setMargin(new Insets(4, 10, 4, 10));
            setToolTipText(petunjuk);
            getAccessibleContext().setAccessibleName(petunjuk);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(38, d.height));
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(super.getMaximumSize().width, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setFont(getFont());
                g2.setColor(new Color(0x66727F));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(petunjuk, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    /** Panel putih bersudut membulat. */
    static class Kartu extends JPanel {
        private static final long serialVersionUID = 1L;
        Kartu(String judul, JComponent isi) {
            super(new BorderLayout(0, 12));
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 18, 18));
            if (judul != null) {
                JLabel l = new JLabel(judul);
                l.setFont(Tema.fb(16));
                l.setForeground(Tema.UTAMA_GELAP);
                add(l, BorderLayout.NORTH);
            }
            if (isi != null) {
                add(isi, BorderLayout.CENTER);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(Tema.KARTU);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
    }

    /** Label kecil berlatar bulat, dipakai untuk menyebut struktur data yang diperagakan halaman. */
    static class Chip extends JLabel {
        private static final long serialVersionUID = 1L;
        Chip(String teks) {
            super(teks);
            setFont(Tema.fb(13));
            setForeground(Tema.UTAMA_GELAP);
            setBorder(new EmptyBorder(6, 14, 6, 14));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(Tema.UTAMA_MUDA);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Menu samping: nama halaman dan satu baris keterangan tentang apa yang bisa dilakukan di sana. */
    static class Nav extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private final String judul;
        private final String ket;

        Nav(String judul, String ket) {
            this.judul = judul;
            this.ket = ket;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(264, 70));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            getAccessibleContext().setAccessibleName(judul);
            getAccessibleContext().setAccessibleDescription(ket);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight();
            g2.setColor(isSelected() ? Tema.UTAMA_MUDA : getModel().isRollover() ? new Color(0xF1F5F7) : Color.WHITE);
            g2.fillRect(0, 0, w, h);
            if (isSelected()) {
                g2.setColor(Tema.UTAMA);
                g2.fillRect(0, 0, 5, h);
            }
            g2.setFont(Tema.fb(15));
            g2.setColor(isSelected() ? Tema.UTAMA_GELAP : Tema.TEKS);
            g2.drawString(judul, 22, 30);
            g2.setFont(Tema.f(12.5f));
            g2.setColor(Tema.REDUP);
            g2.drawString(ket, 22, 52);
            if (isFocusOwner()) {
                g2.setColor(Tema.FOKUS);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRect(4, 3, w - 8, h - 7);
            }
            g2.dispose();
        }
    }

    /**
     * Bilah pesan di bagian atas setiap halaman. Selalu ada isinya: petunjuk, hasil berhasil, atau
     * pesan kesalahan. Jenis pesan dibedakan oleh warna sekaligus kata pembuka agar tidak bergantung pada warna saja.
     */
    static class Notifikasi extends JPanel {
        private static final long serialVersionUID = 1L;
        static final int INFO = 0;
        static final int BERHASIL = 1;
        static final int GAGAL = 2;

        private final JLabel kata = new JLabel();
        private final JTextArea isi = new JTextArea();
        private int jenis = INFO;
        private int lebarTerakhir = -1;

        Notifikasi() {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 18, 10, 16));
            kata.setFont(Tema.fb(14));
            kata.setVerticalAlignment(SwingConstants.TOP);
            kata.setPreferredSize(new Dimension(118, 22));
            isi.setEditable(false);
            isi.setFocusable(false);
            isi.setOpaque(false);
            isi.setBackground(new Color(0, 0, 0, 0));
            isi.setLineWrap(true);
            isi.setWrapStyleWord(true);
            isi.setFont(Tema.f(14));
            isi.setBorder(null);
            add(kata, BorderLayout.WEST);
            add(isi, BorderLayout.CENTER);
            getAccessibleContext().setAccessibleName("Pesan");
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    if (getWidth() != lebarTerakhir) {
                        lebarTerakhir = getWidth();
                        revalidate();
                    }
                }
            });
        }

        void tampil(int jenis, String pesan) {
            this.jenis = jenis;
            Color warna = jenis == BERHASIL ? Tema.SUKSES : jenis == GAGAL ? Tema.BAHAYA : Tema.INFO;
            kata.setForeground(warna);
            kata.setText(jenis == BERHASIL ? "Berhasil" : jenis == GAGAL ? "Belum berhasil" : "Petunjuk");
            isi.setForeground(Tema.TEKS);
            isi.setText(pesan);
            kata.getAccessibleContext().setAccessibleName(kata.getText());
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            int w = getWidth() > 0 ? getWidth() : 760;
            Insets in = getInsets();
            int lebarTeks = Math.max(120, w - in.left - in.right - 118 - 12);
            isi.setSize(lebarTeks, Short.MAX_VALUE);
            int tinggi = isi.getPreferredSize().height;
            return new Dimension(w, Math.max(46, tinggi + in.top + in.bottom));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            Color latar = jenis == BERHASIL ? Tema.SUKSES_MUDA : jenis == GAGAL ? Tema.BAHAYA_MUDA : Tema.INFO_MUDA;
            Color garis = jenis == BERHASIL ? Tema.SUKSES : jenis == GAGAL ? Tema.BAHAYA : Tema.INFO;
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(garis);
            g2.fillRoundRect(0, 0, 6, getHeight() - 1, 6, 6);
            g2.dispose();
        }
    }

    /** Panel isi halaman yang lebarnya mengikuti jendela dan tingginya menggulung bila layar pendek. */
    static class PanelGulung extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        PanelGulung(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
            return 28;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
            return Math.max(80, r.height - 48);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && ((JViewport) getParent()).getHeight() > getPreferredSize().height;
        }
    }

    /** mengisi = true: isi ditarik memenuhi tinggi jendela bila ada ruang (untuk halaman bertabel). */
    static JScrollPane gulung(JComponent isi, boolean mengisi) {
        PanelGulung p = new PanelGulung(new BorderLayout());
        p.add(isi, mengisi ? BorderLayout.CENTER : BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(p, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setViewportBorder(null); // Nimbus melukis garis viewport yang tampak di celah antar kartu
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(28);
        return sp;
    }

    static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(Tema.GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Sel tabel dengan belang baris, perataan konsisten, dan huruf tebal pada baris terpilih. */
    static class Sel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        Sel(int rata) {
            setHorizontalAlignment(rata);
            putClientProperty("html.disable", Boolean.TRUE); // nama yang berisi tanda < tidak ditafsirkan sebagai HTML
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, v, pilih, false, r, c);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setForeground(Tema.TEKS);
            setFont(pilih ? Tema.fb(14) : Tema.f(14));
            setBackground(pilih ? Tema.PILIH : (r % 2 == 0 ? Color.WHITE : Tema.BARIS_GANJIL));
            return this;
        }
    }

    /** Header tabel yang datar dan sewarna dengan tema. */
    static class KepalaTabel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        KepalaTabel(int rata) {
            setHorizontalAlignment(rata);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setBackground(new Color(0xE8EEF1));
            setForeground(Tema.TEKS);
            setFont(Tema.fb(14));
            setBorder(new javax.swing.border.CompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, Tema.GARIS), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    static JTable tabel(DefaultTableModel m) {
        JTable t = new JTable(m) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setFont(Tema.f(14));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(Tema.PILIH);
        t.setSelectionForeground(Tema.TEKS);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(Tema.fb(14));
        t.getTableHeader().setPreferredSize(new Dimension(100, 40));
        t.getTableHeader().setDefaultRenderer(new KepalaTabel(SwingConstants.LEFT));
        t.setDefaultRenderer(Object.class, new Sel(SwingConstants.LEFT));
        return t;
    }

    /** Beberapa kontrol dalam satu baris, rata kiri. */
    static JPanel baris(Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }

    /** Beberapa baris ditumpuk ke bawah dengan jarak antarbaris. */
    static JPanel tumpuk(int jarak, JComponent... baris) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < baris.length; i++) {
            baris[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(baris[i]);
            if (i < baris.length - 1) {
                p.add(Box.createVerticalStrut(jarak));
            }
        }
        return p;
    }

    static JLabel teks(String t, float ukuran, boolean tebal, Color warna) {
        JLabel l = new JLabel(t);
        l.setFont(tebal ? Tema.fb(ukuran) : Tema.f(ukuran));
        l.setForeground(warna);
        return l;
    }

    /**
     * Keterangan (HTML) yang lebar bungkus barisnya selalu mengikuti lebar komponen, sehingga teks tidak
     * terpotong saat jendela dikecilkan. (Atribut width pada body dihormati Swing, tetapi style width tidak.)
     */
    static class Catatan extends JLabel {
        private static final long serialVersionUID = 1L;
        private String html;
        private int lebar;

        Catatan(String html, int lebarAwal) {
            this.html = html;
            setFont(Tema.f(14));
            setForeground(Tema.REDUP);
            setVerticalAlignment(SwingConstants.TOP);
            pasang(lebarAwal);
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    int w = getWidth() - getInsets().left - getInsets().right;
                    if (w > 60 && Math.abs(w - lebar) > 3) {
                        pasang(w);
                        revalidate();
                    }
                }
            });
        }

        void setHtml(String isi) {
            html = isi;
            pasang(lebar);
        }

        private void pasang(int w) {
            lebar = w;
            setText("<html><body width='" + w + "'>" + html + "</body></html>");
        }
    }

    static Catatan catatan(String html, int lebar) {
        return new Catatan(html, lebar);
    }

    /** Kotak teks baca-saja untuk penjelasan langkah-langkah. */
    static JTextArea areaPenjelasan() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Tema.f(14.5f));
        a.setForeground(Tema.TEKS);
        a.setBackground(Color.WHITE);
        a.setBorder(new EmptyBorder(10, 12, 10, 12));
        a.getAccessibleContext().setAccessibleName("Penjelasan langkah");
        return a;
    }

    /** Label yang sejajar vertikal dengan tombol dalam satu baris. */
    static JPanel labelBaris(String teks) {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        JLabel l = teks(teks, 14, true, Tema.TEKS);
        p.add(l);
        p.setPreferredSize(new Dimension(l.getPreferredSize().width, 38));
        return p;
    }

    /** Ikon kotak berwarna kecil untuk legenda. */
    static javax.swing.Icon ikonWarna(final Color isi, final Color tepi) {
        return new javax.swing.Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setColor(isi);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                g2.setColor(tepi);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x, y, 18, 18, 6, 6);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 20;
            }
        };
    }

    /** Satu baris legenda: pasangan (warna isi, warna tepi, keterangan). */
    static JPanel legenda(Object... pasangan) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        p.setOpaque(false);
        for (int i = 0; i < pasangan.length; i += 3) {
            JLabel l = new JLabel((String) pasangan[i + 2], ikonWarna((Color) pasangan[i], (Color) pasangan[i + 1]), SwingConstants.LEFT);
            l.setFont(Tema.f(13.5f));
            l.setForeground(Tema.REDUP);
            l.setIconTextGap(7);
            p.add(l);
        }
        return p;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
