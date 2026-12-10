package edu.rnu.parking;

import com.fazecast.jSerialComm.SerialPort;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class SmartParkingApp extends JFrame {
    private final JComboBox<String> portBox = new JComboBox<>();
    private final JButton refreshButton = new JButton("Refresh ports");
    private final JButton connectButton = new JButton("Connect");
    private final JButton disconnectButton = new JButton("Disconnect");
    private final JLabel connectionLabel = new JLabel("Disconnected");
    private final JLabel distanceLabel = new JLabel("-- cm");
    private final JLabel zoneLabel = new JLabel("Waiting for sensor");
    private final JSlider limitSlider = new JSlider(5, 100, 20);
    private final JLabel limitValue = new JLabel("20 cm");
    private final JCheckBox buzzerCheck = new JCheckBox("Enable buzzer", true);
    private final JTextArea logArea = new JTextArea(10, 48);

    private SerialPort serialPort;
    private Thread readerThread;
    private final AtomicBoolean reading = new AtomicBoolean(false);
    private volatile OutputStream output;

    public SmartParkingApp() {
        super("Smart Parking Assistant");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(760, 590);
        setLocationRelativeTo(null);
        buildUi();
        refreshPorts();
        setConnectedUi(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                disconnect();
                dispose();
            }
        });
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JLabel heading = new JLabel("SMART PARKING ASSISTANT");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(new Color(27, 47, 74));
        JLabel subtitle = new JLabel("Ultrasonic distance monitoring • Arduino USB Serial");
        subtitle.setForeground(new Color(90, 105, 125));
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        top.add(heading);
        top.add(subtitle);
        root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);
        root.add(center, BorderLayout.CENTER);

        JPanel monitor = card("LIVE PARKING DISTANCE");
        monitor.setLayout(new BoxLayout(monitor, BoxLayout.Y_AXIS));
        distanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        distanceLabel.setFont(new Font("SansSerif", Font.BOLD, 52));
        distanceLabel.setForeground(new Color(30, 120, 75));
        zoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        zoneLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        zoneLabel.setBorder(new EmptyBorder(8, 0, 18, 0));
        monitor.add(Box.createVerticalGlue());
        monitor.add(distanceLabel);
        monitor.add(zoneLabel);
        monitor.add(new JLabel("Status is based on the configured stop distance."));
        monitor.add(Box.createVerticalGlue());
        center.add(monitor);

        JPanel controls = card("CONNECTION & CONTROLS");
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(new JLabel("Serial port"));
        JPanel portRow = new JPanel(new BorderLayout(6, 0));
        portRow.setOpaque(false);
        portRow.add(portBox, BorderLayout.CENTER);
        portRow.add(refreshButton, BorderLayout.EAST);
        controls.add(portRow);
        controls.add(Box.createVerticalStrut(8));
        JPanel connectionButtons = new JPanel(new GridLayout(1, 2, 6, 0));
        connectionButtons.setOpaque(false);
        connectionButtons.add(connectButton);
        connectionButtons.add(disconnectButton);
        controls.add(connectionButtons);
        controls.add(Box.createVerticalStrut(18));
        controls.add(new JLabel("Stop threshold (5–100 cm)"));
        limitSlider.setMajorTickSpacing(25);
        limitSlider.setMinorTickSpacing(5);
        limitSlider.setPaintTicks(true);
        limitSlider.setPaintLabels(true);
        controls.add(limitSlider);
        limitValue.setFont(new Font("SansSerif", Font.BOLD, 15));
        controls.add(limitValue);
        controls.add(Box.createVerticalStrut(12));
        controls.add(buzzerCheck);
        controls.add(Box.createVerticalStrut(12));
        connectionLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        controls.add(connectionLabel);
        controls.add(Box.createVerticalGlue());
        center.add(controls);

        JPanel logPanel = card("SERIAL EVENT LOG");
        logPanel.setLayout(new BorderLayout());
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setLineWrap(true);
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        root.add(logPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshPorts());
        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        limitSlider.addChangeListener(e -> {
            limitValue.setText(limitSlider.getValue() + " cm");
            if (!limitSlider.getValueIsAdjusting()) sendCommand("LIMIT:" + limitSlider.getValue());
        });
        buzzerCheck.addActionListener(e ->
            sendCommand(buzzerCheck.isSelected() ? "BUZZER:ON" : "BUZZER:OFF"));
    }

    private JPanel card(String title) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 226, 234)),
            BorderFactory.createTitledBorder(title)));
        return p;
    }

    private void refreshPorts() {
        portBox.removeAllItems();
        for (SerialPort p : SerialPort.getCommPorts()) portBox.addItem(p.getSystemPortName());
        if (portBox.getItemCount() == 0) portBox.addItem("No ports found");
        log("Serial ports refreshed.");
    }

    private void connect() {
        String name = (String) portBox.getSelectedItem();
        if (name == null || name.equals("No ports found")) {
            showError("No serial port found. Connect the Arduino and refresh.");
            return;
        }
        SerialPort candidate = SerialPort.getCommPort(name);
        candidate.setComPortParameters(9600, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        candidate.setComPortTimeouts(SerialPort.TIMEOUT_NONBLOCKING, 0, 0);
        if (!candidate.openPort()) {
            showError("Could not open " + name + ". Check the port and close Arduino Serial Monitor.");
            return;
        }
        serialPort = candidate;
        output = serialPort.getOutputStream();
        reading.set(true);
        readerThread = new Thread(this::readLoop, "serial-reader");
        readerThread.setDaemon(true);
        readerThread.start();
        setConnectedUi(true);
        log("Connected to " + name + " at 9600 baud.");
        sendCommand("PING");
        sendCommand("LIMIT:" + limitSlider.getValue());
        sendCommand(buzzerCheck.isSelected() ? "BUZZER:ON" : "BUZZER:OFF");
    }

    private void disconnect() {
        reading.set(false);
        try { if (serialPort != null && serialPort.isOpen()) serialPort.closePort(); }
        catch (Exception ex) { log("Disconnect warning: " + ex.getMessage()); }
        serialPort = null;
        output = null;
        setConnectedUi(false);
        log("Disconnected.");
    }

    private void readLoop() {
        StringBuilder line = new StringBuilder();
        byte[] buffer = new byte[256];
        while (reading.get() && serialPort != null && serialPort.isOpen()) {
            try {
                InputStream in = serialPort.getInputStream();
                int available = in.available();
                if (available <= 0) { Thread.sleep(20); continue; }
                int count = in.read(buffer, 0, Math.min(available, buffer.length));
                for (int i = 0; i < count; i++) {
                    char c = (char) buffer[i];
                    if (c == '\n' || c == '\r') {
                        if (line.length() > 0) {
                            String message = line.toString().trim();
                            line.setLength(0);
                            SwingUtilities.invokeLater(() -> handleMessage(message));
                        }
                    } else if (line.length() < 120) line.append(c);
                    else line.setLength(0);
                }
            } catch (Exception ex) {
                if (reading.get()) SwingUtilities.invokeLater(() -> {
                    log("Serial read error: " + ex.getMessage());
                    disconnect();
                });
                break;
            }
        }
    }

    private void handleMessage(String message) {
        log("Arduino → Java: " + message);
        if (message.startsWith("DIST:")) {
            String value = message.substring(5);
            if (value.equals("OUT_OF_RANGE")) {
                distanceLabel.setText("> 400 cm");
                zoneLabel.setText("No object detected");
                zoneLabel.setForeground(Color.GRAY);
                return;
            }
            try {
                int cm = Integer.parseInt(value);
                distanceLabel.setText(cm + " cm");
                if (cm <= limitSlider.getValue()) {
                    zoneLabel.setText("STOP — TOO CLOSE");
                    zoneLabel.setForeground(new Color(190, 45, 45));
                } else if (cm <= limitSlider.getValue() + 20) {
                    zoneLabel.setText("CAUTION — SLOW DOWN");
                    zoneLabel.setForeground(new Color(190, 130, 20));
                } else {
                    zoneLabel.setText("SAFE — KEEP REVERSING");
                    zoneLabel.setForeground(new Color(30, 135, 80));
                }
            } catch (NumberFormatException ignored) { log("Invalid distance value."); }
        } else if (message.startsWith("STATUS:")) {
            connectionLabel.setText("Device: " + message.substring(7));
        } else if (message.startsWith("ERROR:")) {
            connectionLabel.setText("Device reported an error");
            connectionLabel.setForeground(new Color(190, 45, 45));
        }
    }

    private void sendCommand(String command) {
        if (output == null || serialPort == null || !serialPort.isOpen()) return;
        try {
            output.write((command + "\n").getBytes(StandardCharsets.US_ASCII));
            output.flush();
            log("Java → Arduino: " + command);
        } catch (Exception ex) {
            log("Serial write error: " + ex.getMessage());
            disconnect();
        }
    }

    private void setConnectedUi(boolean connected) {
        connectButton.setEnabled(!connected);
        disconnectButton.setEnabled(connected);
        refreshButton.setEnabled(!connected);
        portBox.setEnabled(!connected);
        connectionLabel.setText(connected ? "Connected • 9600 baud" : "Disconnected");
        connectionLabel.setForeground(connected ? new Color(30, 135, 80) : Color.DARK_GRAY);
    }

    private void log(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> log(message));
            return;
        }
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Connection error", JOptionPane.ERROR_MESSAGE);
        log("ERROR: " + message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartParkingApp().setVisible(true));
    }
}
