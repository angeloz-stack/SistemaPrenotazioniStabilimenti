package boundary;

import controller.ControllerStabilimento;
import entity.Cliente;
import entity.Gestore;
import entity.Utente;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public MainFrame() {
        super("Accesso al Sistema Balneare");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Pannello Titolo
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Lido Gestione - Accesso", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Pannello Campi Input
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 5, 10));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        fieldsPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        fieldsPanel.add(emailField);

        fieldsPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        fieldsPanel.add(passwordField);

        add(fieldsPanel, BorderLayout.CENTER);

        // Pannello Pulsanti
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton loginButton = new JButton("Accedi");
        JButton registerButton = new JButton("Registrati");

        buttonsPanel.add(loginButton);
        buttonsPanel.add(registerButton);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Action Listeners
        loginButton.addActionListener(e -> eseguiLogin());
        registerButton.addActionListener(e -> apriRegistrazione());
    }

    private void eseguiLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Inserisci email e password.", "Avviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Utente utente = ControllerStabilimento.login(email, password);
        if (utente == null) {
            JOptionPane.showMessageDialog(this, "Email o password non corretti.", "Errore di accesso", JOptionPane.ERROR_MESSAGE);
        } else if (utente instanceof Cliente) {
            JOptionPane.showMessageDialog(this, "Accesso eseguito come Cliente: " + utente.getNome() + " " + utente.getCognome());
            this.setVisible(false);
            new FormCliente(utente.getId(), utente.getNome() + " " + utente.getCognome()).setVisible(true);
        } else if (utente instanceof Gestore) {
            JOptionPane.showMessageDialog(this, "Accesso eseguito come Gestore: " + utente.getNome() + " " + utente.getCognome());
            this.setVisible(false);
            new FormGestore().setVisible(true);
        }
    }

    private void apriRegistrazione() {
        JTextField nomeF = new JTextField();
        JTextField cognomeF = new JTextField();
        JTextField telF = new JTextField();
        JTextField emailF = new JTextField();
        JPasswordField passF = new JPasswordField();

        Object[] message = {
                "Nome:", nomeF,
                "Cognome:", cognomeF,
                "Telefono:", telF,
                "Email:", emailF,
                "Password:", passF
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Registrazione Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String nome = nomeF.getText();
            String cognome = cognomeF.getText();
            String tel = telF.getText();
            String email = emailF.getText();
            String pass = new String(passF.getPassword());

            int esito = ControllerStabilimento.registraCliente(nome, cognome, tel, email, pass);
            if (esito == ControllerStabilimento.OPERAZIONE_OK) {
                JOptionPane.showMessageDialog(this, "Registrazione avvenuta con successo! Ora puoi accedere.", "Successo", JOptionPane.INFORMATION_MESSAGE);
                emailField.setText(email);
            } else if (esito == ControllerStabilimento.ERRORE_EMAIL_ESISTENTE) {
                JOptionPane.showMessageDialog(this, "Email già registrata nel sistema.", "Errore", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Dati non validi o mancanti.", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
