import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.types.ObjectId;
import java.io.FileWriter;
import java.io.IOException;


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
        uljepsajIzgled();

        dodaj.addActionListener(e -> dodajPsa());
        azuriraj.addActionListener(e -> azurirajPsa());
        obrisi.addActionListener(e -> obrisiPsa());
        udomi.addActionListener(e -> udomiPsa());
        export.addActionListener(e -> izveziCSV());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                popuniPoljaIzTabele();
            }
        });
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

    private void uljepsajIzgled() {
        glavniPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        tabela.setRowHeight(26);
        tabela.getTableHeader().setFont(tabela.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD));

        tabela.getColumnModel().getColumn(0).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(170);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(90);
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
    private void popuniPoljaIzTabele() {
        int red = tabela.getSelectedRow();
        textField1.setText(tableModel.getValueAt(red, 1).toString());
        textField2.setText(tableModel.getValueAt(red, 2).toString());
        textField3.setText(tableModel.getValueAt(red, 3).toString());
        statusCombo.setSelectedItem(tableModel.getValueAt(red, 4).toString());
        velicinaCombo.setSelectedItem(tableModel.getValueAt(red, 5).toString());
    }

    private void azurirajPsa() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            JOptionPane.showMessageDialog(glavniPanel, "Odaberite psa iz tablice!");
            return;

        }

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

        String id = tableModel.getValueAt(red, 0).toString();
        String statusPsa = statusCombo.getSelectedItem().toString();
        String velicinaPsa = velicinaCombo.getSelectedItem().toString();

        MongoKonekcija.getPsiCollection().updateOne(
                Filters.eq("_id", new ObjectId(id)),
                Updates.combine(
                        Updates.set("ime", imePsa),
                        Updates.set("dob", dobPsa),
                        Updates.set("pasmina", pasminaPsa),
                        Updates.set("status", statusPsa),
                        Updates.set("velicina", velicinaPsa)
                )
        );

        textField1.setText("");
        textField2.setText("");
        textField3.setText("");
        ucitajPse();
    }
    private void obrisiPsa() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            JOptionPane.showMessageDialog(glavniPanel, "Odaberite psa iz tablice!");
            return;
        }

        int odgovor = JOptionPane.showConfirmDialog(
                glavniPanel,
                "Jeste li sigurni da želite izbrisati ovaj karton?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION
        );

        if (odgovor == JOptionPane.YES_OPTION) {
            String id = tableModel.getValueAt(red, 0).toString();
            MongoKonekcija.getPsiCollection().deleteOne(Filters.eq("_id", new ObjectId(id)));

            textField1.setText("");
            textField2.setText("");
            textField3.setText("");
            ucitajPse();
        }
    }
    private void udomiPsa() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            JOptionPane.showMessageDialog(glavniPanel, "Odaberite psa iz tablice!");
            return;
        }

        String id = tableModel.getValueAt(red, 0).toString();

        MongoKonekcija.getPsiCollection().updateOne(
                Filters.eq("_id", new ObjectId(id)),
                Updates.set("status", "Udomljen")
        );

        textField1.setText("");
        textField2.setText("");
        textField3.setText("");
        ucitajPse();
    }
    private void izveziCSV() {
        int uSklonistu = 0;
        int udomljeni = 0;
        int naLijecenju = 0;
        int mali = 0;
        int srednji = 0;
        int veliki = 0;

        for (Document doc : MongoKonekcija.getPsiCollection().find()) {
            String s = doc.getString("status");
            String v = doc.getString("velicina");

            if ("U skloništu".equals(s)) uSklonistu++;
            else if ("Udomljen".equals(s)) udomljeni++;
            else if ("Na liječenju".equals(s)) naLijecenju++;

            if ("Mali".equals(v)) mali++;
            else if ("Srednji".equals(v)) srednji++;
            else if ("Veliki".equals(v)) veliki++;
        }

        try (FileWriter writer = new FileWriter("izvjestaj.csv")) {
            writer.write("Kategorija,Broj pasa\n");
            writer.write("U skloništu," + uSklonistu + "\n");
            writer.write("Udomljen," + udomljeni + "\n");
            writer.write("Na liječenju," + naLijecenju + "\n");
            writer.write("Mali," + mali + "\n");
            writer.write("Srednji," + srednji + "\n");
            writer.write("Veliki," + veliki + "\n");

            JOptionPane.showMessageDialog(glavniPanel, "Izvještaj je uspješno izvezen u izvjestaj.csv!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(glavniPanel, "Greška pri izvozu izvještaja!");
        }
    }
}