package boundary;

import controller.ControllerStabilimento;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FormCliente extends JFrame {

    private final Long clienteId;
    private final String clienteNome;

    private JTextField dateField;
    private JPanel mapPanel;
    private JPanel servicesPanel;
    private List<JCheckBox> serviceCheckBoxes;
    private List<Long> serviceIds;

    private Long selectedUmbrellaId = null;
    private int selectedUmbrellaNum = -1;
    private JLabel selectionLabel;

    private JTable bookingsTable;
    private DefaultTableModel tableModel;

    public FormCliente(Long clienteId, String clienteNome) {
        super("Pannello Cliente - " + clienteNome);
        this.clienteId = clienteId;
        this.clienteNome = clienteNome;
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // TAB 1: PRENOTAZIONE
        tabbedPane.addTab("Effettua Prenotazione", creaPannelloPrenotazione());

        // TAB 2: MIE PRENOTAZIONI
        tabbedPane.addTab("Le Mie Prenotazioni", creaPannelloPrenotazioni());

        add(tabbedPane);

        // Caricamento dati iniziale
        aggiornaMappaEServizi();
        aggiornaTabellaPrenotazioni();
    }

    private JPanel creaPannelloPrenotazione() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Pannello Superiore: Data e controlli
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Data (gg/mm/aaaa):"));
        String oggiStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        dateField = new JTextField(oggiStr, 10);
        topPanel.add(dateField);
        JButton loadButton = new JButton("Aggiorna");
        topPanel.add(loadButton);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Pannello Centrale: Mappa ombrelloni (Sinistra) e Servizi (Destra)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);

        // Mappa Ombrelloni
        mapPanel = new JPanel();
        JScrollPane mapScroll = new JScrollPane(mapPanel);
        mapScroll.setBorder(BorderFactory.createTitledBorder("Mappa Ombrelloni (Verde = Libero, Rosso = Occupato)"));
        splitPane.setLeftComponent(mapScroll);

        // Servizi Aggiuntivi
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        servicesPanel = new JPanel();
        servicesPanel.setLayout(new BoxLayout(servicesPanel, BoxLayout.Y_AXIS));
        JScrollPane servicesScroll = new JScrollPane(servicesPanel);
        servicesScroll.setBorder(BorderFactory.createTitledBorder("Servizi Aggiuntivi"));
        rightPanel.add(servicesScroll, BorderLayout.CENTER);

        // Selezione e Bottone Prenota
        JPanel orderPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        selectionLabel = new JLabel("Nessun ombrellone selezionato", JLabel.CENTER);
        selectionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        orderPanel.add(selectionLabel);

        JButton bookButton = new JButton("Conferma Prenotazione");
        orderPanel.add(bookButton);

        JButton logoutButton = new JButton("Torna al Login");
        orderPanel.add(logoutButton);

        rightPanel.add(orderPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(rightPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        // Listeners
        loadButton.addActionListener(e -> aggiornaMappaEServizi());
        bookButton.addActionListener(e -> eseguiPrenotazione());
        logoutButton.addActionListener(e -> {
            this.setVisible(false);
            new MainFrame().setVisible(true);
        });

        return mainPanel;
    }

    private JPanel creaPannelloPrenotazioni() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tabella prenotazioni
        String[] columns = {"ID", "Data", "Postazione", "Servizi", "Stato"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Pannello Pulsanti
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Aggiorna Elenco");
        JButton cancelButton = new JButton("Annulla Prenotazione Selezionata");

        bottomPanel.add(refreshButton);
        bottomPanel.add(cancelButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        refreshButton.addActionListener(e -> aggiornaTabellaPrenotazioni());
        cancelButton.addActionListener(e -> eseguiAnnullamento());

        return mainPanel;
    }

    private void aggiornaMappaEServizi() {
        String dataStr = dateField.getText().trim();
        try {
            LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Formato data non valido. Usa il formato gg/mm/aaaa.", "Errore formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        selectedUmbrellaId = null;
        selectedUmbrellaNum = -1;
        selectionLabel.setText("Nessun ombrellone selezionato");

        // 1. Carica Mappa Ombrelloni
        mapPanel.removeAll();
        List<String[]> ombrelloni = ControllerStabilimento.getOmbrelloniMappa(dataStr);


        // Leggi dimensioni stabilimento
        String[] info = ControllerStabilimento.getInfoStabilimento();
        int righe = 5;
        int colonne = 10;
        if (info != null) {
            righe = Integer.parseInt(info[1]);
            colonne = Integer.parseInt(info[2]);
        }

        mapPanel.setLayout(new GridLayout(righe, colonne, 5, 5));

        for (String[] o : ombrelloni) {
            Long id = Long.parseLong(o[0]);
            int num = Integer.parseInt(o[1]);
            String tipo = o[4];
            String stato = o[5];

            JButton btn = new JButton(String.valueOf(num));
            btn.setFont(new Font("Arial", Font.PLAIN, 10));
            if (stato.equals("LIBERO")) {
                btn.setBackground(Color.GREEN);
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                btn.addActionListener(e -> {
                    selectedUmbrellaId = id;
                    selectedUmbrellaNum = num;
                    selectionLabel.setText("Ombrellone n. " + num + " (" + tipo + ")");
                });
            } else {
                btn.setBackground(Color.RED);
                btn.setForeground(Color.WHITE);
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                btn.setEnabled(false);
            }
            mapPanel.add(btn);
        }

        // 2. Carica Servizi Aggiuntivi
        servicesPanel.removeAll();
        serviceCheckBoxes = new ArrayList<>();
        serviceIds = new ArrayList<>();

        List<String[]> servizi = ControllerStabilimento.getServiziDisponibili(dataStr);
        for (String[] s : servizi) {
            Long id = Long.parseLong(s[0]);
            String nome = s[1];
            int disp = Integer.parseInt(s[2]);
            double prezzoAlta = Double.parseDouble(s[3]);
            
            JCheckBox cb = new JCheckBox(nome + " (€" + prezzoAlta + ") - Disp: " + disp);
            if (disp <= 0) {
                cb.setEnabled(false);
            }
            servicesPanel.add(cb);
            serviceCheckBoxes.add(cb);
            serviceIds.add(id);
        }

        mapPanel.revalidate();
        mapPanel.repaint();
        servicesPanel.revalidate();
        servicesPanel.repaint();
    }
    private void eseguiPrenotazione() {
        if (selectedUmbrellaId == null) {
            JOptionPane.showMessageDialog(this, "Seleziona prima un ombrellone verde sulla mappa.", "Avviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dataStr = dateField.getText().trim();
        try {
            LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Formato data non valido. Usa il formato gg/mm/aaaa.", "Errore formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Long> scelti = new ArrayList<>();
        for (int i = 0; i < serviceCheckBoxes.size(); i++) {
            if (serviceCheckBoxes.get(i).isSelected()) {
                scelti.add(serviceIds.get(i));
            }
        }

        int esito = ControllerStabilimento.effettuaPrenotazione(clienteId, selectedUmbrellaId, scelti, dataStr);

        if (esito == ControllerStabilimento.OPERAZIONE_OK) {
            JOptionPane.showMessageDialog(this, "Prenotazione salvata con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);
            aggiornaMappaEServizi();
            aggiornaTabellaPrenotazioni();
        } else if (esito == ControllerStabilimento.ERRORE_OMBRELLONE_OCCUPATO) {
            JOptionPane.showMessageDialog(this, "L'ombrellone selezionato è già stato occupato.", "Errore", JOptionPane.ERROR_MESSAGE);
            aggiornaMappaEServizi();
        } else if (esito == ControllerStabilimento.ERRORE_SERVIZIO_ESAURITO) {
            JOptionPane.showMessageDialog(this, "Uno dei servizi aggiuntivi selezionati è esaurito.", "Errore", JOptionPane.ERROR_MESSAGE);
            aggiornaMappaEServizi();
        } else {
            JOptionPane.showMessageDialog(this, "Impossibile effettuare la prenotazione. Controlla il formato della data.", "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aggiornaTabellaPrenotazioni() {
        tableModel.setRowCount(0);
        List<String[]> prenotazioni = ControllerStabilimento.getPrenotazioniCliente(clienteId);
        for (String[] p : prenotazioni) {
            tableModel.addRow(p);
        }
    }

    private void eseguiAnnullamento() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona una prenotazione dalla tabella.", "Avviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long pId = Long.parseLong(tableModel.getValueAt(selectedRow, 0).toString());
        String stato = tableModel.getValueAt(selectedRow, 4).toString();

        if (stato.equals("ANNULLATA")) {
            JOptionPane.showMessageDialog(this, "La prenotazione è già annullata.", "Avviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this, "Sei sicuro di voler annullare questa prenotazione?", "Conferma Annullamento", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            int esito = ControllerStabilimento.annullaPrenotazione(pId);
            if (esito == ControllerStabilimento.OPERAZIONE_OK) {
                JOptionPane.showMessageDialog(this, "Prenotazione annullata con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);
                aggiornaTabellaPrenotazioni();
                aggiornaMappaEServizi();
            } else if (esito == ControllerStabilimento.ERRORE_TEMPO_SCADUTO) {
                JOptionPane.showMessageDialog(this, "Tempo limite per l'annullamento scaduto (puoi annullare solo fino al giorno prima).", "Errore", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Errore nell'annullamento della prenotazione.", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
