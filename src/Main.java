import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("PawPal Kartoteka");
        frame.setContentPane(new glavnaForma().getGlavniPanel());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setSize(850, 550);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
