package host;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ScholarshipHostUI extends JFrame {

    private JLabel lblStudentID, lblType, lblBalance, lblStatus;
    private JTextField txtDebitAmount;
    private JButton btnConsult, btnDebit;
    private MockAPDUCommunicator communicator;

    public ScholarshipHostUI() {
        communicator = new MockAPDUCommunicator();
        initUI();
    }

    private void initUI() {
        setTitle("Gestion de Bourse Étudiante - Carte Sécurisée");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(63, 81, 181));
        JLabel headerLabel = new JLabel("Carte de Bourse Étudiante");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contentPanel.add(new JLabel("Identifiant Étudiant :"));
        lblStudentID = new JLabel("Connectez la carte...");
        contentPanel.add(lblStudentID);

        contentPanel.add(new JLabel("Type de Bourse :"));
        lblType = new JLabel("-");
        contentPanel.add(lblType);

        contentPanel.add(new JLabel("Solde Disponible :"));
        lblBalance = new JLabel("-");
        contentPanel.add(lblBalance);

        contentPanel.add(new JLabel("Action :"));
        btnConsult = new JButton("Consulter Solde");
        contentPanel.add(btnConsult);

        add(contentPanel, BorderLayout.CENTER);

        // Footer / Debit Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        footerPanel.add(new JLabel("Montant à débiter :"));
        txtDebitAmount = new JTextField(8);
        footerPanel.add(txtDebitAmount);
        btnDebit = new JButton("Débiter");
        btnDebit.setBackground(new Color(244, 67, 54));
        btnDebit.setForeground(Color.WHITE);
        footerPanel.add(btnDebit);
        
        lblStatus = new JLabel("Statut: Prêt");
        lblStatus.setFont(new Font("Arial", Font.ITALIC, 12));
        
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(footerPanel, BorderLayout.CENTER);
        bottomContainer.add(lblStatus, BorderLayout.SOUTH);
        
        add(bottomContainer, BorderLayout.SOUTH);

        // Event Listeners
        btnConsult.addActionListener(e -> checkBalance());
        btnDebit.addActionListener(e -> performDebit());

        setLocationRelativeTo(null);
    }

    private void checkBalance() {
        String pin = JOptionPane.showInputDialog(this, "Entrez votre PIN (1234 par défaut):", "Vérification PIN", JOptionPane.QUESTION_MESSAGE);
        if (pin != null && communicator.verifyPIN(pin)) {
            String[] info = communicator.getInfo();
            lblStudentID.setText(info[0]);
            lblType.setText(info[1]);
            lblBalance.setText(communicator.getBalance() + " Ar");
            lblStatus.setText("Statut: Informations mises à jour.");
        } else {
            lblStatus.setText("Statut: PIN incorrect ou accès refusé.");
            JOptionPane.showMessageDialog(this, "PIN incorrect !", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performDebit() {
        try {
            short amount = Short.parseShort(txtDebitAmount.getText());
            if (communicator.debit(amount)) {
                lblBalance.setText(communicator.getBalance() + " Ar");
                lblStatus.setText("Statut: Débit de " + amount + " effectué.");
                JOptionPane.showMessageDialog(this, "Transaction réussie !");
            } else {
                lblStatus.setText("Statut: Échec du débit (Fonds insuffisants ou plafond atteint).");
                JOptionPane.showMessageDialog(this, "Échec: Plafond atteint ou solde insuffisant.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un montant valide.", "Erreur", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ScholarshipHostUI().setVisible(true);
        });
    }

    // Inner class for Mock communication (since we don't have a live simulator environment here)
    private class MockAPDUCommunicator {
        private short balance = 5000;
        private short ceiling = 1000;
        private String correctPin = "1234";
        private boolean pinValidated = false;

        public boolean verifyPIN(String pin) {
            pinValidated = correctPin.equals(pin);
            return pinValidated;
        }

        public String[] getInfo() {
            if (!pinValidated) return new String[]{"N/A", "N/A"};
            return new String[]{"STU12345", "Bourse Totale"};
        }

        public short getBalance() {
            if (!pinValidated) return 0;
            return balance;
        }

        public boolean debit(short amount) {
            if (!pinValidated || amount > ceiling || amount > balance) {
                return false;
            }
            balance -= amount;
            return true;
        }
    }
}
