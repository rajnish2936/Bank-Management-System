package com.vbank;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javax.imageio.ImageIO;

/** Choosing, resizing and showing client photos. */
public final class Photos {

    private static final int SIZE = 200;
    /** XAMPP's MySQL refuses more than 1 MB at a time by default. */
    private static final int MAX_BYTES = 900 * 1024;

    /** small: square copy for the screen. original: your file, unchanged. type: jpg, png... */
    public record Photo(byte[] small, byte[] original, String type) {
    }

    private Photos() {
    }

    /** Opens the file window. Returns null if the user cancels. */
    public static Photo choose(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Pictures", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.bmp",
                        "*.JPG", "*.JPEG", "*.PNG", "*.GIF", "*.BMP"));
        File file = chooser.showOpenDialog(owner);
        return file == null ? null : read(file);
    }

    /** Cuts the middle square of the picture and makes it small, so MySQL can store it. */
    public static Photo read(File file) {
        try {
            if (file.length() > MAX_BYTES) {
                throw new BankException("Photo is too big. Choose one under 900 KB.");
            }
            byte[] original = Files.readAllBytes(file.toPath());
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(original));
            if (source == null) {
                throw new BankException("Choose a JPG, PNG, GIF or BMP picture.");
            }
            int side = Math.min(source.getWidth(), source.getHeight());
            int x = (source.getWidth() - side) / 2;
            int y = (source.getHeight() - side) / 2;
            BufferedImage small = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = small.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source.getSubimage(x, y, side, side), 0, 0, SIZE, SIZE, Color.WHITE, null);
            g.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(small, "jpg", out);
            String name = file.getName();
            String type = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
            return new Photo(out.toByteArray(), original, type);
        } catch (IOException e) {
            throw new BankException("Could not open this picture.", e);
        }
    }

    /** Saves the client's photo in the format it was uploaded. Returns false on cancel. */
    public static boolean download(Window owner, int clientId, String payeeAddress) {
        Photo photo = BankDao.originalPhoto(clientId);
        if (photo == null) {
            throw new BankException("This client has no photo.");
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Download Photo");
        chooser.setInitialFileName(payeeAddress.replace("@", "") + "-photo." + photo.type());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                photo.type().toUpperCase(Locale.ROOT) + " picture", "*." + photo.type()));
        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return false;
        }
        try {
            Files.write(file.toPath(), photo.original());
            return true;
        } catch (IOException e) {
            throw new BankException("Could not save the photo.", e);
        }
    }

    /** Shows the photo, or a plain person picture when there is none. */
    public static void show(ImageView view, byte[] photo) {
        view.setImage(photo == null
                ? new Image(Photos.class.getResourceAsStream("images/user.png"))
                : new Image(new ByteArrayInputStream(photo)));
    }
}
