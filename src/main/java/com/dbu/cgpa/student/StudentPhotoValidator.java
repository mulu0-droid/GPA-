package com.dbu.cgpa.student;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;

public final class StudentPhotoValidator {
    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int MAX_DIMENSION = 4096;
    private static final long MAX_PIXELS = 16_777_216L;

    private StudentPhotoValidator() {
    }

    public static byte[] read(Path path) throws IOException {
        long size = Files.size(path);
        if (size == 0 || size > MAX_BYTES) {
            throw new IOException("Photo size is invalid.");
        }
        byte[] bytes = Files.readAllBytes(path);
        decode(bytes);
        return bytes;
    }

    public static BufferedImage decode(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new IOException("Photo size is invalid.");
        }
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) {
                throw new IOException("Photo format is unsupported.");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("Photo format is unsupported.");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!format.equals("jpeg") && !format.equals("jpg") && !format.equals("png")) {
                    throw new IOException("Only PNG and JPEG photos are supported.");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_DIMENSION || height > MAX_DIMENSION
                        || (long) width * height > MAX_PIXELS) {
                    throw new IOException("Photo dimensions are too large.");
                }
                BufferedImage image = reader.read(0);
                if (image == null) {
                    throw new IOException("Photo could not be decoded.");
                }
                return image;
            } finally {
                reader.dispose();
            }
        }
    }
}
