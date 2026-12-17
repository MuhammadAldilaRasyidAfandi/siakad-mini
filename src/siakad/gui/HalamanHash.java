package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import siakad.model.Mahasiswa;
import siakad.struktur.HashOpenAddressing;

/** Halaman 5: peragaan hash table dengan dua teknik penanganan tabrakan (quadratic probing dan double hashing). */
class HalamanHash extends Halaman {
    private static final long serialVersionUID = 1L;

    private final JRadioButton rKuadrat = new JRadioButton("Quadratic probing");
    private final JRadioButton rGanda = new JRadioButton("Double hashing");
    private final Ui.Isian fNim = new Ui.Isian("Ketik NIM di sini", 20);
    private final TampilanHash gambar = new TampilanHash();
    private final JTextArea jelas = Ui.areaPenjelasan();
    private final Ui.Catatan lblInfo = Ui.catatan(" ", 700);
    private final Ui.Catatan lblAktivitas = Ui.catatan(" ", 700);
    private boolean mengisi;

    HalamanHash(PanelUtama app) {
        super(app, "Tabel Hash", "Lihat cara komputer mencari NIM dengan tabel hash.", "Hash Table");

        ButtonGroup grup = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[] {rKuadrat, rGanda}) {
            r.setFont(Tema.f(14));
            r.setOpaque(false);
            grup.add(r);
        }
        rKuadrat.setMnemonic(KeyEvent.VK_Q);
        rGanda.setMnemonic(KeyEvent.VK_D);
        rKuadrat.setToolTipText("Jika slot terisi, cek slot berikutnya dengan loncatan 1, 4, 9, 16, ... (Alt+Q)");
        rGanda.setToolTipText("Jika slot terisi, loncat sejauh angka yang dihitung dari NIM itu sendiri (Alt+D)");
        rKuadrat.addActionListener(e -> ganti(HashOpenAddressing.QUADRATIC));
        rGanda.addActionListener(e -> ganti(HashOpenAddressing.DOUBLE));

        Ui.Tombol btnCari = Ui.tombol("Cari NIM", Ui.UTAMA, KeyEvent.VK_C, "Cari NIM dan lihat slot yang diperiksa (Enter)", e -> cari());
        Ui.Tombol btnTambah = Ui.tombol("+ Tambah Mahasiswa", Ui.SEKUNDER, KeyEvent.VK_T, "Tambah mahasiswa baru lalu lihat slot tempat ia disimpan", e -> tambah());
        fNim.addActionListener(e -> cari());

        JPanel kontrol = Ui.tumpuk(12,
                Ui.baris(Ui.labelBaris("Jika dua NIM bertabrakan:"), rKuadrat, rGanda),
                Ui.baris(fNim, btnCari, btnTambah));

        JPanel isiTabel = new JPanel(new BorderLayout(0, 8));
        isiTabel.setOpaque(false);
        JPanel atasTabel = new JPanel(new BorderLayout(0, 8));
        atasTabel.setOpaque(false);
        atasTabel.add(Ui.legenda(Tema.UTAMA_MUDA, Tema.UTAMA, "Terisi", Color.WHITE, new Color(0xA7B1BB), "Kosong", new Color(0xE6EAEE), new Color(0x8793A0), "Bekas hapus",
                Tema.SOROT, Tema.SOROT_TEPI, "Diperiksa", Tema.UTAMA, Tema.UTAMA_GELAP, "Ditemukan"), BorderLayout.NORTH);
        atasTabel.add(lblAktivitas, BorderLayout.CENTER);
        isiTabel.add(atasTabel, BorderLayout.NORTH);
        JPanel kotak = new JPanel(new BorderLayout());
        kotak.setBorder(new javax.swing.border.LineBorder(Tema.GARIS));
        kotak.add(gambar, BorderLayout.CENTER);
        isiTabel.add(kotak, BorderLayout.CENTER);
        isiTabel.add(lblInfo, BorderLayout.SOUTH);

        jelas.setText(awal());
        JScrollPane spJelas = Ui.scroll(jelas);
        spJelas.setPreferredSize(new Dimension(100, 190));

        isi(Ui.tumpuk(14, new Ui.Kartu(null, kontrol), new Ui.Kartu("Isi tabel hash", isiTabel), new Ui.Kartu("Penjelasan langkah", spJelas)), true);
        info("Ketik NIM lalu klik Cari NIM untuk melihat slot mana saja yang diperiksa. Anda juga bisa mengganti teknik penanganan tabrakan di atas.");
    }

    private static String awal() {
        return "Cara membaca tabel ini:\n"
                + "1. Setiap NIM diubah menjadi nomor slot dengan rumus: NIM dibagi ukuran tabel, ambil sisanya.\n"
                + "2. Jika slot itu sudah terisi NIM lain, itu disebut tabrakan. Komputer lalu mencoba slot lain sesuai teknik yang dipilih di atas:\n"
                + "     - Quadratic probing: coba slot berikutnya dengan loncatan 1, 4, 9, 16, ... dari slot awal.\n"
                + "     - Double hashing: besar loncatan dihitung dari NIM itu sendiri, jadi tiap NIM punya pola loncatan sendiri.\n"
                + "3. Saat mencari, komputer menghitung nomor slot dengan rumus yang sama lalu langsung memeriksanya, tanpa memeriksa semua mahasiswa.\n"
                + "4. Aplikasi memakai tabel ini sungguhan: setiap kali perlu menemukan data mahasiswa dari NIM (menambah, mengubah IPK, menghapus, atau memasukkan ke antrian), pencariannya lewat tabel hash. Slot yang dipakai pada operasi terakhir menyala (kuning untuk slot yang diperiksa, hijau tua untuk slot tempat data ditemukan), dan ringkasannya tertulis di atas tabel.\n\n"
                + "Ketik sebuah NIM lalu klik Cari NIM untuk melihat langkah-langkahnya di sini.";
    }

    @Override
    protected JComponent fokusAwal() {
        return fNim;
    }

    @Override
    public void segarkan() {
        HashOpenAddressing h = sis.getIndeks();
        mengisi = true;
        rKuadrat.setSelected(h.getMode() == HashOpenAddressing.QUADRATIC);
        rGanda.setSelected(h.getMode() == HashOpenAddressing.DOUBLE);
        mengisi = false;
        gambar.set(h, sis.getJalurAktivitasHash(), sis.isAktivitasHashKetemu());
        int persen = h.ukuran() == 0 ? 0 : Math.round(100f * h.jumlah() / h.ukuran());
        lblInfo.setHtml("Tabel punya " + h.ukuran() + " slot, terisi " + h.jumlah() + " (" + persen + "%). Tabrakan saat menyimpan sejauh ini: "
                + h.getKolisi() + " kali. Tabel sengaja dijaga terisi kurang dari separuh agar pencarian tetap cepat.");
        lblAktivitas.setHtml("<b>Aktivitas terakhir aplikasi pada tabel ini:</b> " + Ui.esc(sis.getAktivitasHash()));
    }

    private void ganti(final int mode) {
        if (mengisi || mode == sis.getStrategiHash()) {
            return;
        }
        jalankan(() -> {
            sis.setStrategiHash(mode);
            berhasil("Teknik diganti ke " + HashOpenAddressing.namaTeknik(mode) + ". Semua " + sis.getData().size()
                    + " mahasiswa disusun ulang ke tabel baru; tabrakan saat menyusun: " + sis.getIndeks().getKolisi() + " kali.");
            jelas.setText(awal());
        });
    }

    private void cari() {
        long nim;
        try {
            nim = nimDari(fNim.getText());
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            return;
        }
        HashOpenAddressing h = sis.getIndeks();
        int[] jalur = h.jejakSel(nim);
        Mahasiswa m = h.find(nim);
        gambar.set(h, jalur, m != null);
        gambar.tampilkan(jalur);
        jelas.setText(h.jejak(nim));
        jelas.setCaretPosition(0);
        if (m != null) {
            berhasil("Ditemukan: " + m.getNama() + " di slot " + jalur[jalur.length - 1] + ", setelah memeriksa " + jalur.length + " slot (slot yang menyala kuning).");
        } else {
            info("NIM " + nim + " tidak ada di tabel. Pencarian berhenti di slot kosong setelah memeriksa " + jalur.length + " slot.");
        }
    }

    private void tambah() {
        Mahasiswa m = DialogMahasiswa.tambah(this, sis);
        if (m != null) {
            app.segarkanSemua();
            HashOpenAddressing h = sis.getIndeks();
            int[] jalur = h.jejakSel(m.getNim());
            gambar.set(h, jalur, true);
            gambar.tampilkan(jalur);
            jelas.setText(h.jejak(m.getNim()));
            jelas.setCaretPosition(0);
            fNim.setText(String.valueOf(m.getNim()));
            berhasil(m.getNama() + " disimpan di slot " + jalur[jalur.length - 1]
                    + (jalur.length > 1 ? " setelah " + (jalur.length - 1) + " kali tabrakan." : " tanpa tabrakan."));
        }
    }
}
