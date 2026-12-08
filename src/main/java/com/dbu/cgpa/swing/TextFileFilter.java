package com.dbu.cgpa.swing;

import javax.swing.filechooser.FileFilter;
import java.io.File;

public class TextFileFilter extends FileFilter {
    @Override
    public boolean accept(File file) {
        return file.isDirectory() || file.getName().toLowerCase().endsWith(".txt");
    }

    @Override
    public String getDescription() {
        return "Text files (*.txt)";
    }
}
