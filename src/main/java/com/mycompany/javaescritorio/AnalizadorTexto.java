package com.mycompany.javaescritorio;
import javax.swing.*;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class AnalizadorTexto extends JFrame {

    private final JTextArea txtPrincipal;
    private final JTextArea txtTraduccion;
    private final JLabel valLongitud;
    private final JLabel valTotalPalabras;
    private final JLabel valPrimeraLetra;

    private JLabel valUltimaLetra,
            valLetraCentral, valPrimeraPalabra, valPalabraCentral, valUltimaPalabra;
    private JLabel valRepA, valRepE, valRepI, valRepO, valRepU, valPares, valImpares;

    private File archivoActual = null;

    private final Map<Character, Character> murcielago = new HashMap<>();

    public AnalizadorTexto() {
        cargarMapaMurcielago();
        setTitle("PROGRAMACION II");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 720);
        setLocationRelativeTo(null);

        setJMenuBar(crearMenu());

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        JLabel lblTitulo = new JLabel("MANEJO DE CADENAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelTexto = new JPanel(new BorderLayout(2, 2));
        panelTexto.add(new JLabel("Ingrese un texto o abra un archivo"), BorderLayout.NORTH);
        txtPrincipal = new JTextArea(8, 40);
        txtPrincipal.setLineWrap(true);
        txtPrincipal.setWrapStyleWord(true);
        panelTexto.add(new JScrollPane(txtPrincipal), BorderLayout.CENTER);
        panelSuperior.add(panelTexto, BorderLayout.CENTER);

        JButton btnProcesar = new JButton("Procesar");
        btnProcesar.addActionListener(e -> procesar());
        JPanel panelBoton = new JPanel();
        panelBoton.add(btnProcesar);
        panelSuperior.add(panelBoton, BorderLayout.SOUTH);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

        JPanel panelResultados = new JPanel(new GridLayout(1, 2, 15, 0));
        panelResultados.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JPanel panelIzq = new JPanel(new GridLayout(8, 2, 5, 5));
        panelIzq.add(new JLabel("Longitud del texto......:"));
        valLongitud = new JLabel("0");
        panelIzq.add(valLongitud);
        panelIzq.add(new JLabel("Total de palabras......:"));
        valTotalPalabras = new JLabel("0");
        panelIzq.add(valTotalPalabras);
        panelIzq.add(new JLabel("Primer letra del texto.:"));
        valPrimeraLetra = new JLabel("");
        panelIzq.add(valPrimeraLetra);
        panelIzq.add(new JLabel("\u00daltima letra del texto.:"));
        valUltimaLetra = new JLabel("");
        panelIzq.add(valUltimaLetra);
        panelIzq.add(new JLabel("Letra central del texto:"));
        valLetraCentral = new JLabel("");
        panelIzq.add(valLetraCentral);
        panelIzq.add(new JLabel("Primera palabra.........:"));
        valPrimeraPalabra = new JLabel("");
        panelIzq.add(valPrimeraPalabra);
        panelIzq.add(new JLabel("Palabra central..........:"));
        valPalabraCentral = new JLabel("");
        panelIzq.add(valPalabraCentral);
        panelIzq.add(new JLabel("\u00daltima palabra..........:"));
        valUltimaPalabra = new JLabel("");
        panelIzq.add(valUltimaPalabra);

        JPanel panelDer = new JPanel(new GridLayout(8, 2, 5, 5));
        panelDer.add(new JLabel("Repeticiones de \"A\", \"a\" \u00f3 \"\u00e1\":"));
        valRepA = new JLabel("0");
        panelDer.add(valRepA);
        panelDer.add(new JLabel("Repeticiones de \"E\", \"e\" \u00f3 \"\u00e9\":"));
        valRepE = new JLabel("0");
        panelDer.add(valRepE);
        panelDer.add(new JLabel("Repeticiones de \"I\", \"i\" \u00f3 \"\u00ed\":"));
        valRepI = new JLabel("0");
        panelDer.add(valRepI);
        panelDer.add(new JLabel("Repeticiones de \"O\", \"o\" \u00f3 \"\u00f3\":"));
        valRepO = new JLabel("0");
        panelDer.add(valRepO);
        panelDer.add(new JLabel("Repeticiones de \"\u00da\", \"u\" \u00f3 \"\u00fa\":"));
        valRepU = new JLabel("0");
        panelDer.add(valRepU);
        panelDer.add(new JLabel("Palabras con cantidad de caracteres par:"));
        valPares = new JLabel("0");
        panelDer.add(valPares);
        panelDer.add(new JLabel("Palabras con cantidad de caracteres impar:"));
        valImpares = new JLabel("0");
        panelDer.add(valImpares);
        panelDer.add(new JLabel(""));
        panelDer.add(new JLabel(""));

        panelResultados.add(panelIzq);
        panelResultados.add(panelDer);
        panelPrincipal.add(panelResultados, BorderLayout.CENTER);

        JPanel panelTraduccion = new JPanel(new BorderLayout(5, 5));
        JLabel lblTraduccion = new JLabel("TRADUCCI\u00d3N A CLAVE MURCIELAGO", SwingConstants.CENTER);
        lblTraduccion.setFont(new Font("Arial", Font.BOLD, 14));
        panelTraduccion.add(lblTraduccion, BorderLayout.NORTH);
        txtTraduccion = new JTextArea(4, 40);
        txtTraduccion.setEditable(false);
        txtTraduccion.setLineWrap(true);
        txtTraduccion.setWrapStyleWord(true);
        JScrollPane scrollTraduccion = new JScrollPane(txtTraduccion);
        scrollTraduccion.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelTraduccion.add(scrollTraduccion, BorderLayout.CENTER);
        panelPrincipal.add(panelTraduccion, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private void cargarMapaMurcielago() {
        murcielago.put('m', '0');
        murcielago.put('u', '1');
        murcielago.put('r', '2');
        murcielago.put('c', '3');
        murcielago.put('i', '4');
        murcielago.put('e', '5');
        murcielago.put('l', '6');
        murcielago.put('a', '7');
        murcielago.put('g', '8');
        murcielago.put('o', '9');
        murcielago.put('\u00e1', '7');
        murcielago.put('\u00e9', '5');
        murcielago.put('\u00ed', '4');
        murcielago.put('\u00f3', '9');
        murcielago.put('\u00fa', '1');
    }

    private JMenuBar crearMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemAbrir = new JMenuItem("Abrir");
        itemAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        itemAbrir.addActionListener(e -> abrirArchivo());

        JMenuItem itemGuardar = new JMenuItem("Guardar");
        itemGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        itemGuardar.addActionListener(e -> guardarArchivo());

        JMenuItem itemGuardarComo = new JMenuItem("Guardar como");
        itemGuardarComo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0));
        itemGuardarComo.addActionListener(e -> guardarComo());

        menuArchivo.add(itemAbrir);
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);

        JMenu menuEditar = new JMenu("Editar");
        JMenuItem itemCopiar = new JMenuItem("Copiar");
        itemCopiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        itemCopiar.addActionListener(e -> txtPrincipal.copy());

        JMenuItem itemCortar = new JMenuItem("Cortar");
        itemCortar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        itemCortar.addActionListener(e -> txtPrincipal.cut());

        JMenuItem itemPegar = new JMenuItem("Pegar");
        itemPegar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK));
        itemPegar.addActionListener(e -> txtPrincipal.paste());

        JMenuItem itemBuscar = new JMenuItem("Buscar");
        itemBuscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK));
        itemBuscar.addActionListener(e -> buscarPalabra());

        JMenuItem itemReemplazar = new JMenuItem("Reemplazar");
        itemReemplazar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        itemReemplazar.addActionListener(e -> reemplazarPalabra());

        menuEditar.add(itemCopiar);
        menuEditar.add(itemCortar);
        menuEditar.add(itemPegar);
        menuEditar.addSeparator();
        menuEditar.add(itemBuscar);
        menuEditar.add(itemReemplazar);

        menuBar.add(menuArchivo);
        menuBar.add(menuEditar);
        return menuBar;
    }

    private void abrirArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        int resultado = fileChooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            try {
                String contenido = new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8);
                txtPrincipal.setText(contenido);
                archivoActual = archivo;
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir el archivo: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo() {
        if (archivoActual != null) {
            escribirArchivo(archivoActual);
        } else {
            guardarComo();
        }
    }

    private void guardarComo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        int resultado = fileChooser.showSaveDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".txt")) {
                archivo = new File(archivo.getAbsolutePath() + ".txt");
            }
            escribirArchivo(archivo);
            archivoActual = archivo;
        }
    }

    private void escribirArchivo(File archivo) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            writer.write(txtPrincipal.getText());
            JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPalabra() {
        String palabra = JOptionPane.showInputDialog(this, "Palabra a buscar:");
        if (palabra == null || palabra.isEmpty()) return;

        Highlighter highlighter = txtPrincipal.getHighlighter();
        highlighter.removeAllHighlights();
        String texto = txtPrincipal.getText();
        String textoLower = texto.toLowerCase();
        String palabraLower = palabra.toLowerCase();

        int contador = 0;
        int index = 0;
        try {
            while ((index = textoLower.indexOf(palabraLower, index)) != -1) {
                highlighter.addHighlight(index, index + palabra.length(),
                        new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW));
                index += palabra.length();
                contador++;
            }
        } catch (Exception ignored) {
        }

        JOptionPane.showMessageDialog(this, "Se encontraron " + contador + " coincidencia(s).");
    }

    private void reemplazarPalabra() {
        String buscar = JOptionPane.showInputDialog(this, "Palabra a buscar:");
        if (buscar == null || buscar.isEmpty()) return;
        String reemplazo = JOptionPane.showInputDialog(this, "Reemplazar por:");
        if (reemplazo == null) return;

        String texto = txtPrincipal.getText();
        String resultado = texto.replaceAll("(?i)" + java.util.regex.Pattern.quote(buscar), java.util.regex.Matcher.quoteReplacement(reemplazo));
        txtPrincipal.setText(resultado);
    }

    private void procesar() {
        String texto = txtPrincipal.getText();

        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un texto primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String textoSinEspacios = texto.trim();
        String[] palabras = textoSinEspacios.isEmpty() ? new String[0] : textoSinEspacios.split("\\s+");

        valLongitud.setText(String.valueOf(texto.length()));
        valTotalPalabras.setText(String.valueOf(palabras.length));
        valPrimeraLetra.setText(String.valueOf(texto.charAt(0)));
        valUltimaLetra.setText(String.valueOf(texto.charAt(texto.length() - 1)));
        valLetraCentral.setText(String.valueOf(texto.charAt(texto.length() / 2)));

        if (palabras.length > 0) {
            valPrimeraPalabra.setText(palabras[0]);
            valUltimaPalabra.setText(palabras[palabras.length - 1]);
            valPalabraCentral.setText(palabras[palabras.length / 2]);
        } else {
            valPrimeraPalabra.setText("");
            valUltimaPalabra.setText("");
            valPalabraCentral.setText("");
        }

        valRepA.setText(String.valueOf(contarLetra(texto, 'a', '\u00e1')));
        valRepE.setText(String.valueOf(contarLetra(texto, 'e', '\u00e9')));
        valRepI.setText(String.valueOf(contarLetra(texto, 'i', '\u00ed')));
        valRepO.setText(String.valueOf(contarLetra(texto, 'o', '\u00f3')));
        valRepU.setText(String.valueOf(contarLetra(texto, 'u', '\u00fa')));

        int pares = 0, impares = 0;
        for (String palabra : palabras) {
            if (palabra.length() % 2 == 0) pares++;
            else impares++;
        }
        valPares.setText(String.valueOf(pares));
        valImpares.setText(String.valueOf(impares));

        txtTraduccion.setText(traducirMurcielago(texto));
    }

    private int contarLetra(String texto, char base, char tilde) {
        int contador = 0;
        String textoLower = texto.toLowerCase();
        for (char c : textoLower.toCharArray()) {
            if (c == base || c == tilde) contador++;
        }
        return contador;
    }

    private String traducirMurcielago(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (char c : texto.toCharArray()) {
            char minuscula = Character.toLowerCase(c);
            if (murcielago.containsKey(minuscula)) {
                resultado.append(murcielago.get(minuscula));
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalizadorTexto().setVisible(true));
    }
}