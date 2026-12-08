package com.dbu.cgpa.student;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentPhotoValidatorTest {
    @Test
    void acceptsPngPhotoAndRejectsUnsupportedImageData() throws IOException {
        BufferedImage source = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(source, "png", output);

        BufferedImage decoded = StudentPhotoValidator.decode(output.toByteArray());

        assertEquals(2, decoded.getWidth());
        assertEquals(2, decoded.getHeight());
        assertThrows(IOException.class, () -> StudentPhotoValidator.decode("not an image".getBytes()));
    }
}
