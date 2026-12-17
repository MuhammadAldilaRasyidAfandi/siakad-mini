package siakad.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Warna dan huruf seluruh aplikasi. Semua pasangan warna teks/latar dipilih agar kontrasnya
 * cukup tinggi (minimal sekitar 4,5 : 1) sehingga mudah dibaca.
 */
final class Tema {
    private Tema() {}

    static final Color LATAR = new Color(0xF3F5F7);
    static final Color KARTU = Color.WHITE;
    static final Color GARIS = new Color(0xD0D7DE);
    static final Color TEKS = new Color(0x1D2733);
    static final Color REDUP = new Color(0x4F5D6B);
    static final Color UTAMA = new Color(0x0E6B5C);
    static final Color UTAMA_GELAP = new Color(0x0A4F44);
    static final Color UTAMA_MUDA = new Color(0xDDF0EB);
    static final Color PILIH = new Color(0xC7E6DD);
    static final Color SOROT = new Color(0xFBE3A0);
    static final Color SOROT_TEPI = new Color(0xB7791F);
    static final Color SOROT_TEKS = new Color(0x7A4E08);
    static final Color BAHAYA = new Color(0xB42318);
    static final Color BAHAYA_MUDA = new Color(0xFDECEA);
    static final Color SUKSES = new Color(0x05603A);
    static final Color SUKSES_MUDA = new Color(0xE3F5EA);
    static final Color INFO = new Color(0x1849A9);
    static final Color INFO_MUDA = new Color(0xE8F0FD);
    static final Color BARIS_GANJIL = new Color(0xF7F9FA);
    static final Color FOKUS = new Color(0x1D4ED8);

    private static String keluarga = "SansSerif";

    static Font f(float ukuran) {
        return new Font(keluarga, Font.PLAIN, 12).deriveFont(ukuran);
    }

    static Font fb(float ukuran) {
        return new Font(keluarga, Font.BOLD, 12).deriveFont(ukuran);
    }

    static void pasang() {
        String[] pilihan = {"Segoe UI", "Inter", "SF Pro Text", "Noto Sans", "Helvetica Neue", "Arial"};
        Set<String> ada = new HashSet<String>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String p : pilihan) {
            if (ada.contains(p)) {
                keluarga = p;
                break;
            }
        }
        try {
            UIManager.put("control", LATAR);
            UIManager.put("nimbusBase", new Color(0xB8CCC6));
            UIManager.put("nimbusBlueGrey", new Color(0x9AAAB3));
            UIManager.put("nimbusFocus", FOKUS);
            UIManager.put("nimbusSelectionBackground", UTAMA);
            UIManager.put("nimbusLightBackground", Color.WHITE);
            UIManager.put("text", TEKS);
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(i.getName())) {
                    UIManager.setLookAndFeel(i.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // tetap memakai tampilan bawaan
        }
        for (Enumeration<Object> k = UIManager.getDefaults().keys(); k.hasMoreElements();) {
            Object key = k.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(f(14)));
            }
        }
        ToolTipManager.sharedInstance().setInitialDelay(350);
        ToolTipManager.sharedInstance().setDismissDelay(12000);
    }
}
