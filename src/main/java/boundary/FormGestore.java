package boundary;

import controller.ControllerStabilimento;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class FormGestore extends JFrame {

    private JTextField nameField;
    private JTextField rowsField;
    private JTextField colsField;

    private JTextField pAltaPF, pBassaPF;
    private JTextField pAltaFI, pBassaFI;
    private JTextField pAltaUF, pBassaUF;

    private JTable bookingsTable;
    private DefaultTableModel tableModel;

    private JLabel activeBookingsLabel;
    private JLabel cancelledBookingsLabel;
    private JLabel occupancyLabel;
    private JLabel topServiceLabel;

    public FormGestore() {
        super("Pannello Gestore");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Configurazione Spiaggia", creaPannelloConfigurazione());
        tabbedPane.addTab("Definizione Tariffe", creaPannelloTariffe());
        tabbedPane.addTab("Elenco Prenotazioni", creaPannelloElenco());
        tabbedPane.addTab("Monitoraggio Stabilimento", creaPannelloMonitoraggio());

        // Logout Panel al Sud
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Torna al Login");
        logoutButton.addActionListener(e -> {
            this.setVisible(false);
            new MainFrame().setVisible(true);
        });
        southPanel.add(logoutButton);

        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        // Caricamento Dati
        caricaDatiConfigurazione();
        aggiornaTabellaPrenotazioni();
        aggiornaMonitoraggio();
    }

    private JPanel creaPannelloConfigurazione() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nome Stabilimento:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(15);
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Numero di Righe:"), gbc);
        gbc.gridx = 1;
        rowsField = new JTextField(5);
        panel.add(rowsField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Numero di Colonne:"), gbc);
        gbc.gridx = 1;
        colsField = new JTextField(5);
        panel.add(colsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton saveConfigBtn = new JButton("Salva Configurazione e Rigenera Ombrelloni");
        panel.add(saveConfigBtn, gbc);

        saveConfigBtn.addActionListener(e -> salvaConfigurazione());

        return panel;
    }

    private JPanel creaPannelloTariffe() {
        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Tariffe Ombrelloni
        JPanel ombPanel = new JPanel(new GridLayout(4, 3, 5, 5));
        ombPanel.setBorder(BorderFactory.createTitledBorder("Tariffe Giornaliere Ombrelloni"));

        ombPanel.add(new JLabel("Fila"));
        ombPanel.add(new JLabel("Alta Stagione (€)"));
        ombPanel.add(new JLabel("Bassa Stagione (€)"));

        ombPanel.add(new JLabel("Prima Fila:"));
        pAltaPF = new JTextField("30");
        pBassaPF = new JTextField("20");
        ombPanel.add(pAltaPF);
        ombPanel.add(pBassaPF);

        ombPanel.add(new JLabel("Fila Intermedia:"));
        pAltaFI = new JTextField("25");
        pBassaFI = new JTextField("15");
        ombPanel.add(pAltaFI);
        ombPanel.add(pBassaFI);

        ombPanel.add(new JLabel("Ultima Fila:"));
        pAltaUF = new JTextField("20");
        pBassaUF = new JTextField("12");
        ombPanel.add(pAltaUF);
        ombPanel.add(pBassaUF);

        // Bottone salvataggio in un pannello a parte
        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(ombPanel, BorderLayout.CENTER);
        JButton saveOmbTariffBtn = new JButton("Salva Tariffe Ombrelloni");
        saveOmbTariffBtn.addActionListener(e -> salvaTariffeOmbrelloni());
        topContainer.add(saveOmbTariffBtn, BorderLayout.SOUTH);

        mainPanel.add(topContainer);

        // 2. Tariffe Servizi
        JPanel srvPanel = new JPanel(new BorderLayout(5, 5));
        srvPanel.setBorder(BorderFactory.createTitledBorder("Tariffe Servizi Aggiuntivi"));
        JTextArea infoText = new JTextArea("Tariffe Standard Servizi di Test (configurate nel setup):\n" +
                "- Lettino supplementare: Alta €7.0, Bassa €4.0\n" +
                "- Cabina privata: Alta €15.0, Bassa €8.0\n\n" +
                "Per configurare nuovi valori, utilizza la classe setup o imposta le tariffe nel DB.");
        infoText.setEditable(false);
        infoText.setBackground(mainPanel.getBackground());
        srvPanel.add(infoText, BorderLayout.CENTER);

        mainPanel.add(srvPanel);

        return mainPanel;
    }

    private JPanel creaPannelloElenco() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Data", "Email Cliente", "Ombrellone n.", "Servizi", "Stato"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Aggiorna Elenco");
        refreshBtn.addActionListener(e -> aggiornaTabellaPrenotazioni());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel creaPannelloMonitoraggio() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 20, 20));
        panel.setBorder(BorderFactory.createTitledBorder("Statistiche dello Stabilimento"));

        panel.add(new JLabel("Prenotazioni Attive:"));
        activeBookingsLabel = new JLabel("0");
        activeBookingsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(activeBookingsLabel);

        panel.add(new JLabel("Prenotazioni Annullate:"));
        cancelledBookingsLabel = new JLabel("0");
        cancelledBookingsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(cancelledBookingsLabel);

        panel.add(new JLabel("Tasso Occupazione Odierno:"));
        occupancyLabel = new JLabel("0%");
        occupancyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(occupancyLabel);

        panel.add(new JLabel("Servizio Più Richiesto:"));
        topServiceLabel = new JLabel("Nessuno");
        topServiceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(topServiceLabel);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.add(panel, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Aggiorna Statistiche");
        refreshBtn.addActionListener(e -> aggiornaMonitoraggio());
        mainPanel.add(refreshBtn, BorderLayout.SOUTH);

        return mainPanel;
    }

    private void caricaDatiConfigurazione() {
        String[] info = ControllerStabilimento.getInfoStabilimento();
        if (info != null) {
            nameField.setText(info[0]);
            rowsField.setText(info[1]);
            colsField.setText(info[2]);
        }
    }

    private void salvaConfigurazione() {
        String nome = nameField.getText();
        String rStr = rowsField.getText();
        String cStr = colsField.getText();

        try {
            int righe = Integer.parseInt(rStr);
            int colonne = Integer.parseInt(cStr);

            int esito = ControllerStabilimento.configuraStabilimento(nome, righe, colonne);
            if (esito == ControllerStabilimento.OPERAZIONE_OK) {
                JOptionPane.showMessageDialog(this, "Stabilimento configurato correttamente e griglia ombrelloni rigenerata!", "Successo", JOptionPane.INFORMATION_MESSAGE);
                aggiornaMonitoraggio();
            } else {
                JOptionPane.showMessageDialog(this, "Errore nella configurazione dello stabilimento.", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "I campi righe e colonne devono essere numeri interi.", "Avviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void salvaTariffeOmbrelloni() {
        try {
            double pAPF = Double.parseDouble(pAltaPF.getText());
            double pBPF = Double.parseDouble(pBassaPF.getText());
            double pAFI = Double.parseDouble(pAltaFI.getText());
            double pBFI = Double.parseDouble(pBassaFI.getText());
            double pAUF = Double.parseDouble(pAltaUF.getText());
            double pBUF = Double.parseDouble(pBassaUF.getText());

            ControllerStabilimento.impostaTariffaOmbrellone("PRIMA_FILA", "ALTA", pAPF);
            ControllerStabilimento.impostaTariffaOmbrellone("PRIMA_FILA", "BASSA", pBPF);
            ControllerStabilimento.impostaTariffaOmbrellone("FILA_INTERMEDIA", "ALTA", pAFI);
            ControllerStabilimento.impostaTariffaOmbrellone("FILA_INTERMEDIA", "BASSA", pBFI);
            ControllerStabilimento.impostaTariffaOmbrellone("ULTIMA_FILA", "ALTA", pAUF);
            ControllerStabilimento.impostaTariffaOmbrellone("ULTIMA_FILA", "BASSA", pBUF);

            JOptionPane.showMessageDialog(this, "Tariffe degli ombrelloni salvate correttamente!", "Successo", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Inserisci dei prezzi validi (es. 25 o 25.5).", "Avviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aggiornaTabellaPrenotazioni() {
        tableModel.setRowCount(0);
        List<String[]> prenotazioni = ControllerStabilimento.getPrenotazioniStabilimento();
        for (String[] p : prenotazioni) {
            tableModel.addRow(p);
        }
    }

    private void aggiornaMonitoraggio() {
        Map<String, Object> stats = ControllerStabilimento.getStatisticheMonitoraggio();
        activeBookingsLabel.setText(stats.get("totalePrenotazioniAttive").toString());
        cancelledBookingsLabel.setText(stats.get("totalePrenotazioniAnnullate").toString());
        occupancyLabel.setText(stats.get("tassoOccupazioneOggi").toString());
        topServiceLabel.setText(stats.get("servizioPiuRichiesto").toString());
    }
}
