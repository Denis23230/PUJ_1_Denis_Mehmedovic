import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class glavnaForma {
    private JTextField textField1;
    private JTextField textField2;
    private JTextField textField3;
    private JLabel ime;
    private JComboBox statusCombo;
    private JComboBox velicinaCombo;
    private JButton dodaj;
    private JButton azuriraj;
    private JButton obrisi;
    private JTable tabela;
    private JButton export;
    private JLabel dob;
    private JLabel pasmina;
    private JLabel status;
    private JPanel glavniPanel;
    private JButton udomi;

    private DefaultTableModel tableModel;

    public glavnaForma() {
        popuniComboBoxove();
        postaviTabelu();
        ucitajPse();

        dodaj.addActionListener(e -> dodajPsa());
    }

    public JPanel getGlavniPanel() {
        return glavniPanel;
    }

    private void popuniComboBoxove() {
        statusCombo.addItem("U skloništu");
        statusCombo.addItem("Udomljen");
        statusCombo.addItem("Na liječenju");

        velicinaCombo.addItem("Mali");
        velicinaCombo.addItem("Srednji");
        velicinaCombo.addItem("Veliki");
    }

    private void postaviTabelu() {
        tableModel = new DefaultTableModel(new String[]{"ID", "Ime", "Dob", "Pasmina", "Status", "Veličina"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela.setModel(tableModel);
    }

    private void ucitajPse() {
        tableModel.setRowCount(0);
        MongoCollection<Document> kolekcija = MongoKonekcija.getPsiCollection();
        for (Document doc : kolekcija.find()) {
            tableModel.addRow(new Object[]{
                    doc.getObjectId("_id").toString(),
                    doc.getString("ime"),
                    doc.getInteger("dob"),
                    doc.getString("pasmina"),
                    doc.getString("status"),
                    doc.getString("velicina")
            });
        }
    }

    private void dodajPsa() {
        String imePsa = textField1.getText().trim();
        String dobTekst = textField2.getText().trim();
        String pasminaPsa = textField3.getText().trim();

        if (imePsa.isEmpty() || dobTekst.isEmpty() || pasminaPsa.isEmpty()) {
            JOptionPane.showMessageDialog(glavniPanel, "Sva polja moraju biti popunjena!");
            return;
        }

        int dobPsa;
        try {
            dobPsa = Integer.parseInt(dobTekst);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(glavniPanel, "Dob mora biti cijeli broj!");
            return;
        }

        String statusPsa = statusCombo.getSelectedItem().toString();
        String velicinaPsa = velicinaCombo.getSelectedItem().toString();

        Document noviPas = new Document("ime", imePsa)
                .append("dob", dobPsa)
                .append("pasmina", pasminaPsa)
                .append("status", statusPsa)
                .append("velicina", velicinaPsa);

        MongoKonekcija.getPsiCollection().insertOne(noviPas);

        textField1.setText("");
        textField2.setText("");
        textField3.setText("");
        ucitajPse();
    }
}