import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class PasswordGeneratorGUI implements ActionListener {
    private static final String HURUF_KECIL = "abcdefghijklmnopqrstuvwxyz";
    private static final String HURUF_BESAR = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ANGKA = "0123456789";
    private static final String SIMBOL = "!@#$%^&*";

    private final Random random = new Random();

    private JComboBox<Integer> cmbPanjang;
    private JCheckBox chkBesar;
    private JCheckBox chkAngka;
    private JCheckBox chkSimbol;
    private JTextField txtHasil;
    private JLabel lblInfo;
    private JButton btnBuat;
    private JButton btnSalin;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PasswordGeneratorGUI().tampilkanGUI());
    }

    private void tampilkanGUI() {
        // Top-Level Container
        JFrame frame = new JFrame("Generator Password");
        frame.setSize(380, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Intermediate Containers + Layout Managers (BorderLayout, GridLayout, FlowLayout)
        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Atomic Components
        JLabel lblJudul = new JLabel("Generator Password", JLabel.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 17));

        JPanel opsiPanel = new JPanel(new GridLayout(4, 1, 0, 6));
        JPanel panjangPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cmbPanjang = new JComboBox<>(new Integer[] {8, 12, 16, 20});
        cmbPanjang.setSelectedItem(12);
        panjangPanel.add(new JLabel("Panjang Password:  "));
        panjangPanel.add(cmbPanjang);

        chkBesar = new JCheckBox("Huruf Besar (A-Z)", true);
        chkAngka = new JCheckBox("Angka (0-9)", true);
        chkSimbol = new JCheckBox("Simbol (!@#$%^&*)", false);

        opsiPanel.add(panjangPanel);
        opsiPanel.add(chkBesar);
        opsiPanel.add(chkAngka);
        opsiPanel.add(chkSimbol);

        JPanel bawahPanel = new JPanel(new BorderLayout(0, 8));
        txtHasil = new JTextField();
        txtHasil.setEditable(false);
        txtHasil.setHorizontalAlignment(JTextField.CENTER);
        txtHasil.setFont(new Font("Monospaced", Font.BOLD, 16));

        lblInfo = new JLabel("Klik 'Buat Password' untuk memulai.", JLabel.CENTER);

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnBuat = new JButton("Buat Password");
        btnSalin = new JButton("Salin");
        btnBuat.addActionListener(this);
        btnSalin.addActionListener(this);
        tombolPanel.add(btnBuat);
        tombolPanel.add(btnSalin);

        bawahPanel.add(txtHasil, BorderLayout.NORTH);
        bawahPanel.add(lblInfo, BorderLayout.CENTER);
        bawahPanel.add(tombolPanel, BorderLayout.SOUTH);

        root.add(lblJudul, BorderLayout.NORTH);
        root.add(opsiPanel, BorderLayout.CENTER);
        root.add(bawahPanel, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    // Event Method Override from ActionListener Interface
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBuat) {
            buatPassword();
        } else if (e.getSource() == btnSalin) {
            salinPassword();
        }
    }

    private void buatPassword() {
        String karakter = HURUF_KECIL
            + (chkBesar.isSelected() ? HURUF_BESAR : "")
            + (chkAngka.isSelected() ? ANGKA : "")
            + (chkSimbol.isSelected() ? SIMBOL : "");

        int panjang = (Integer) cmbPanjang.getSelectedItem();
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < panjang; i++) {
            hasil.append(karakter.charAt(random.nextInt(karakter.length())));
        }

        txtHasil.setText(hasil.toString());
        lblInfo.setText(hitungKekuatan(panjang, chkBesar.isSelected(), chkAngka.isSelected(), chkSimbol.isSelected()));
    }

    private void salinPassword() {
        if (txtHasil.getText().isEmpty()) {
            lblInfo.setText("Buat password terlebih dahulu!");
            return;
        }
        txtHasil.selectAll();
        txtHasil.copy();
        lblInfo.setText("Password berhasil disalin!");
    }

    private String hitungKekuatan(int panjang, boolean besar, boolean angka, boolean simbol) {
        int variasi = (besar ? 1 : 0) + (angka ? 1 : 0) + (simbol ? 1 : 0);
        if (panjang >= 12 && variasi >= 2) {
            return "Kekuatan: Kuat";
        }
        if (panjang >= 8 && variasi >= 1) {
            return "Kekuatan: Sedang";
        }
        return "Kekuatan: Lemah";
    }
}
