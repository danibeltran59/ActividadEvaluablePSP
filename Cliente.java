package ActividadEvaluable;

// MEJORA 1: Interfaz Swing Gamer - imports de la interfaz grafica
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// MEJORA 1: Interfaz Swing Gamer - ventana principal del cliente
public class Cliente extends JFrame {
    private JTextArea terminal;
    private JTextField campoChat;
    private JButton botonA;
    private JButton botonB;
    private JButton botonC;
    private JButton botonD;
    private JButton botonListo;
    private JButton botonEnviar;
    private PrintWriter out;

    public Cliente(String nick, PrintWriter out) {
        this.out = out;

        // MEJORA 1: Interfaz Swing Gamer - configuracion de la ventana
        setTitle("TRIVIA EN RED - " + nick);
        setSize(750, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // MEJORA 1: Interfaz Swing Gamer - panel principal con fondo negro
        JPanel contenedor = new JPanel(new BorderLayout(5, 5));
        contenedor.setBackground(Color.BLACK);
        contenedor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(contenedor);

        // MEJORA 1: Interfaz Swing Gamer - titulo superior estilo terminal
        JLabel titulo = new JLabel("[ TRIVIA EN RED - TERMINAL DE COMBATE ]", JLabel.CENTER);
        titulo.setFont(new Font("Monospaced", Font.BOLD, 18));
        titulo.setForeground(new Color(0, 255, 255));
        titulo.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        contenedor.add(titulo, BorderLayout.NORTH);

        // MEJORA 1: Interfaz Swing Gamer - area de terminal (JTextArea negro con texto verde)
        terminal = new JTextArea();
        terminal.setEditable(false);
        terminal.setBackground(Color.BLACK);
        terminal.setForeground(new Color(0, 255, 0));
        terminal.setFont(new Font("Monospaced", Font.PLAIN, 14));
        terminal.setCaretColor(new Color(0, 255, 0));
        terminal.setLineWrap(true);
        terminal.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(terminal);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 0)));
        scroll.getViewport().setBackground(Color.BLACK);
        contenedor.add(scroll, BorderLayout.CENTER);

        // MEJORA 3: Chat de Sala - panel de escritura de chat
        JPanel panelChat = new JPanel(new BorderLayout(5, 0));
        panelChat.setBackground(Color.BLACK);

        campoChat = new JTextField();
        campoChat.setBackground(new Color(20, 20, 20));
        campoChat.setForeground(new Color(0, 255, 0));
        campoChat.setCaretColor(new Color(0, 255, 0));
        campoChat.setFont(new Font("Monospaced", Font.PLAIN, 14));
        campoChat.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 0)));

        botonEnviar = crearBoton("TRANSMITIR", new Color(0, 60, 0), new Color(0, 255, 0));

        panelChat.add(campoChat, BorderLayout.CENTER);
        panelChat.add(botonEnviar, BorderLayout.EAST);

        // MEJORA 1: Interfaz Swing Gamer - panel de botones de respuesta
        JPanel panelBotones = new JPanel(new GridLayout(1, 5, 5, 5));
        panelBotones.setBackground(Color.BLACK);

        botonA = crearBoton("[ A ]", new Color(0, 60, 0), new Color(0, 255, 0));
        botonB = crearBoton("[ B ]", new Color(0, 60, 0), new Color(0, 255, 0));
        botonC = crearBoton("[ C ]", new Color(0, 60, 0), new Color(0, 255, 0));
        botonD = crearBoton("[ D ]", new Color(0, 60, 0), new Color(0, 255, 0));
        // MEJORA 2: Sistema Ready Check - boton para confirmar que estas listo
        botonListo = crearBoton("LISTO PARA COMBATE", new Color(0, 40, 60), new Color(0, 255, 255));

        panelBotones.add(botonA);
        panelBotones.add(botonB);
        panelBotones.add(botonC);
        panelBotones.add(botonD);
        panelBotones.add(botonListo);

        // Panel sur que agrupa chat y botones
        JPanel panelSur = new JPanel(new BorderLayout(0, 5));
        panelSur.setBackground(Color.BLACK);
        panelSur.add(panelChat, BorderLayout.NORTH);
        panelSur.add(panelBotones, BorderLayout.SOUTH);
        contenedor.add(panelSur, BorderLayout.SOUTH);

        // Botones de respuesta desactivados hasta que llegue una pregunta
        habilitarRespuestas(false);

        // Configurar eventos de los botones
        configurarAcciones();

        setVisible(true);

        // Mensaje de bienvenida en la terminal
        agregarTexto("=================================");
        agregarTexto("  TRIVIA EN RED - TERMINAL");
        agregarTexto("  Conectado como: " + nick);
        agregarTexto("=================================");
        agregarTexto("");
    }

    // MEJORA 1: Interfaz Swing Gamer - metodo para crear botones con estilo
    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(textoColor);
        boton.setFont(new Font("Monospaced", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(textoColor.darker()));
        return boton;
    }

    // Configurar las acciones de cada boton
    private void configurarAcciones() {
        // Botones de respuesta A, B, C, D
        botonA.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarRespuesta("A");
            }
        });
        botonB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarRespuesta("B");
            }
        });
        botonC.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarRespuesta("C");
            }
        });
        botonD.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarRespuesta("D");
            }
        });

        // MEJORA 2: Sistema Ready Check - boton de listo
        botonListo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                out.println("READY");
                botonListo.setText("PREPARADO");
                botonListo.setEnabled(false);
                agregarTexto("> Has confirmado que estas listo para el combate.");
            }
        });

        // MEJORA 3: Chat de Sala - boton de enviar chat
        botonEnviar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarChat();
            }
        });

        // MEJORA 3: Chat de Sala - enviar chat pulsando Enter en el campo de texto
        campoChat.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarChat();
            }
        });
    }

    // Enviar respuesta al servidor con el formato del protocolo
    private void enviarRespuesta(String letra) {
        out.println("RESPUESTA|" + letra);
        habilitarRespuestas(false);
        agregarTexto("> Respuesta enviada: " + letra);
    }

    // MEJORA 3: Chat de Sala - enviar mensaje de chat
    private void enviarChat() {
        String texto = campoChat.getText();
        if (!texto.equals("")) {
            out.println("CHAT:" + texto);
            campoChat.setText("");
        }
    }

    // Agregar texto a la terminal grafica
    public void agregarTexto(String texto) {
        terminal.append(texto + "\n");
        terminal.setCaretPosition(terminal.getDocument().getLength());
    }

    // MEJORA 1: Interfaz Swing Gamer - activar o desactivar botones de respuesta
    public void habilitarRespuestas(boolean habilitado) {
        botonA.setEnabled(habilitado);
        botonB.setEnabled(habilitado);
        botonC.setEnabled(habilitado);
        botonD.setEnabled(habilitado);
    }

    public static void main(String[] args) {
        // MEJORA 1: Interfaz Swing Gamer - usar look and feel multiplataforma
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {}

        // Pedir nick al jugador con dialogo grafico
        String nick = JOptionPane.showInputDialog(null,
            "Introduce tu nick de combate:",
            "IDENTIFICACION DE JUGADOR",
            JOptionPane.PLAIN_MESSAGE);

        if (nick == null || nick.equals("")) {
            return;
        }

        try {
            Socket socket = new Socket("localhost", 5000);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Enviar nick al servidor
            out.println("NICK:" + nick);

            // Crear la ventana grafica
            Cliente cliente = new Cliente(nick, out);

            // MEJORA 1: Interfaz Swing Gamer - hilo receptor con actualizacion Swing
            ClienteReceptor receptor = new ClienteReceptor(in, cliente);
            receptor.start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error de conexion: " + e.getMessage());
        }
    }
}
