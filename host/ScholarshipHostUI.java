package host;

import javax.swing.*;
import java.awt.*;

public class ScholarshipHostUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContainer;

    // App Components
    private JLabel lblStudentID, lblType, lblBalance, lblStatus;
    private JTextField txtDebitAmount;
    private JButton btnConsult, btnDebit, btnLogout;
    private MockAPDUCommunicator communicator;

    // Login Components
    private JTextField txtUsername;
    private JPasswordField txtPin;
    private JButton btnLogin;

    public ScholarshipHostUI() {
        communicator = new MockAPDUCommunicator();
        initUI();
    }

    private void initUI() {
        setTitle("Gestion de Bourse Étudiante - Carte Sécurisée");
        setSize(500, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Create Views
        JPanel loginPanel = createLoginPanel();
        JPanel appPanel = createAppPanel();

        mainContainer.add(loginPanel, "LOGIN");
        mainContainer.add(appPanel, "APP");

        add(mainContainer);
        cardLayout.show(mainContainer, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Bourse Sécurisée");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(63, 81, 181));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        panel.add(new JLabel("Utilisateur :"), gbc);

        txtUsername = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Code PIN :"), gbc);

        txtPin = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(txtPin, gbc);

        btnLogin = new JButton("Connexion");
        btnLogin.setBackground(new Color(63, 81, 181));
        btnLogin.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> performLogin());

        return panel;
    }

    private JPanel createAppPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel headerLabel = new JLabel("Espace Étudiant");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));

        btnLogout = new JButton("Déconnexion");
        btnLogout.setFont(new Font("Arial", Font.PLAIN, 12));
        btnLogout.addActionListener(e -> performLogout());

        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contentPanel.add(new JLabel("Identifiant Étudiant :"));
        lblStudentID = new JLabel("-");
        contentPanel.add(lblStudentID);

        contentPanel.add(new JLabel("Type de Bourse :"));
        lblType = new JLabel("-");
        contentPanel.add(lblType);

        contentPanel.add(new JLabel("Solde Disponible :"));
        lblBalance = new JLabel("-");
        contentPanel.add(lblBalance);

        contentPanel.add(new JLabel("Action :"));
        btnConsult = new JButton("Actualiser");
        btnConsult.addActionListener(e -> refreshData());
        contentPanel.add(btnConsult);

        panel.add(contentPanel, BorderLayout.CENTER);

        // Footer / Debit Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        footerPanel.add(new JLabel("Montant à débiter :"));
        txtDebitAmount = new JTextField(8);
        footerPanel.add(txtDebitAmount);
        btnDebit = new JButton("Débiter");
        btnDebit.setBackground(new Color(244, 67, 54));
        btnDebit.setForeground(Color.WHITE);
        btnDebit.addActionListener(e -> performDebit());
        footerPanel.add(btnDebit);

        lblStatus = new JLabel("Statut: Connecté");
        lblStatus.setFont(new Font("Arial", Font.ITALIC, 12));
        lblStatus.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(footerPanel, BorderLayout.CENTER);
        bottomContainer.add(lblStatus, BorderLayout.SOUTH);

        panel.add(bottomContainer, BorderLayout.SOUTH);

        return panel;
    }

    private void performLogin() {
        String username = txtUsername.getText();
        String pin = new String(txtPin.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un nom d'utilisateur.", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (communicator.verifyPIN(pin)) {
            // Login Success
            cardLayout.show(mainContainer, "APP");
            refreshData(); // Load data immediately on login
            lblStatus.setText("Bienvenue, " + username);
        } else {
            JOptionPane.showMessageDialog(this, "Code PIN incorrect !", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtPin.setText("");
        }
    }

    private void performLogout() {
        communicator.reset(); // Lock the card again
        txtPin.setText("");
        cardLayout.show(mainContainer, "LOGIN");
    }

    private void refreshData() {
        String[] info = communicator.getInfo();
        lblStudentID.setText(info[0]);
        lblType.setText(info[1]);
        lblBalance.setText(communicator.getBalance() + " Ar");
    }

    private void performDebit() {
        try {
            short amount = Short.parseShort(txtDebitAmount.getText());
            if (communicator.debit(amount)) {
                lblBalance.setText(communicator.getBalance() + " Ar");
                lblStatus.setText("Statut: Débit de " + amount + " effectué.");
                JOptionPane.showMessageDialog(this, "Transaction réussie !");
                txtDebitAmount.setText("");
            } else {
                lblStatus.setText("Statut: Échec (Fonds insuffisants ou plafond).");
                JOptionPane.showMessageDialog(this, "Échec: Plafond atteint ou solde insuffisant.", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un montant valide.", "Erreur",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }
            new ScholarshipHostUI().setVisible(true);
        });
    }

    // Inner class for Mock communication
    private class MockAPDUCommunicator {
        private short balance = 5000;
        private short ceiling = 1000;
        private String correctPin = "1234";
        private boolean pinValidated = false;

        public boolean verifyPIN(String pin) {
            pinValidated = correctPin.equals(pin);
            return pinValidated;
        }

        public void reset() {
            pinValidated = false;
        }

        public String[] getInfo() {
            if (!pinValidated)
                return new String[] { "N/A", "N/A" };
            return new String[] { "STU12345", "Bourse Totale" };
        }

        public short getBalance() {
            if (!pinValidated)
                return 0;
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
