package com.dbu.cgpa.swing;

import javax.swing.JFrame;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TextEditorApp extends JFrame {
    private final JTextArea textArea = new JTextArea();
    private Path currentFile;

    private TextEditorApp() {
        setTitle("Text Editor");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.add(menuItem("Open", KeyEvent.VK_O, this::openFile));
        fileMenu.add(menuItem("Save", KeyEvent.VK_S, this::saveFile));
        fileMenu.add(menuItem("Save As...", KeyEvent.VK_A, this::saveFileAs));
        fileMenu.addSeparator();
        fileMenu.add(menuItem("Exit", KeyEvent.VK_E, this::dispose));

        JMenu editMenu = new JMenu("Edit");
        editMenu.add(menuItem("Cut", KeyEvent.VK_X, textArea::cut));
        editMenu.add(menuItem("Copy", KeyEvent.VK_C, textArea::copy));
        editMenu.add(menuItem("Paste", KeyEvent.VK_V, textArea::paste));
        editMenu.add(menuItem("Select All", KeyEvent.VK_UNDEFINED, textArea::selectAll));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(menuItem("About", KeyEvent.VK_UNDEFINED,
                () -> JOptionPane.showMessageDialog(this, "Simple UTF-8 text editor",
                        "About Text Editor", JOptionPane.INFORMATION_MESSAGE)));

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private JMenuItem menuItem(String label, int keyCode, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        if (keyCode != KeyEvent.VK_UNDEFINED) {
            item.setAccelerator(KeyStroke.getKeyStroke(
                    keyCode, InputEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(event -> action.run());
        return item;
    }

    private void openFile() {
        JFileChooser chooser = createTextFileChooser("Open File");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedFile = chooser.getSelectedFile().toPath();
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(selectedFile, StandardCharsets.UTF_8)) {
            char[] buffer = new char[4096];
            int charactersRead;
            while ((charactersRead = reader.read(buffer)) != -1) {
                content.append(buffer, 0, charactersRead);
            }
            textArea.setText(content.toString());
            currentFile = selectedFile;
            updateTitle();
        } catch (IOException e) {
            showFileError("Could not open the selected file.", e);
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
            return;
        }
        writeFile(currentFile);
    }

    private void saveFileAs() {
        JFileChooser chooser = createTextFileChooser("Save File");
        chooser.setSelectedFile(new File("untitled.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedFile = chooser.getSelectedFile().toPath();
        String fileName = selectedFile.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(".txt")) {
            selectedFile = selectedFile.resolveSibling(fileName + ".txt");
        }
        if (Files.exists(selectedFile)) {
            int overwrite = JOptionPane.showConfirmDialog(this,
                    "The file already exists. Replace it?", "Confirm Save",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        writeFile(selectedFile);
    }

    private JFileChooser createTextFileChooser(String dialogTitle) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new TextFileFilter());
        return chooser;
    }

    private void writeFile(Path file) {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(textArea.getText());
            currentFile = file;
            updateTitle();
        } catch (IOException e) {
            showFileError("Could not save the selected file.", e);
        }
    }

    private void updateTitle() {
        setTitle(currentFile == null ? "Text Editor" : "Text Editor - " + currentFile.getFileName());
    }

    private void showFileError(String message, IOException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TextEditorApp().setVisible(true));
    }
}
