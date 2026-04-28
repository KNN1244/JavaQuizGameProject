package quizGame;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.List;

public class FileLoader {

    public List<String> getFileNames(String directoryPath) {
        try (Stream<Path> list = Files.list(Paths.get(directoryPath))) {
            // Collects names into a List
            return list
                    .filter(Files::isRegularFile) // Filters out directories
                    .map(Path::getFileName)       // Maps Path objects to their file names
                    .map(Path::toString)          // Converts Path objects to Strings
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String, Image> loadImages(String resourceFolder) {
        Map<String, Image> images = new HashMap<>();

        for (String name : getFileNames(resourceFolder)) {
            URL url = getResourceUrl(resourceFolder, name);

            if (url != null) {
                images.put(name, new ImageIcon(url).getImage());
            } else {
                System.err.println("Could not find image: " + resourceFolder + "/" + name);
            }
        }
        return images;
    }

    public Map<String, ImageIcon> loadIcons(String resourceFolder, int width, int height) {
        Map<String, ImageIcon> icons = new HashMap<>();

        for (String name : getFileNames(resourceFolder)) {
            ImageIcon icon = loadIcon(resourceFolder, name, width, height);
            if (icon != null) {
                icons.put(name, icon);
            } else {
                System.err.println("Could not find icon: " + resourceFolder + "/" + name);
            }
        }

        return icons;
    }

    public Image loadImage(String resourceFolder, String fileName) {
        URL url = getResourceUrl(resourceFolder, fileName);
        return url == null ? null : new ImageIcon(url).getImage();
    }

    public ImageIcon loadIcon(String resourceFolder, String fileName, int width, int height) {
        URL url = getResourceUrl(resourceFolder, fileName);
        if (url == null) {
            return null;
        }

        Image raw = new ImageIcon(url).getImage();
        Image scaled = raw.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private URL getResourceUrl(String resourceFolder, String fileName) {
        Objects.requireNonNull(resourceFolder, "resourceFolder");
        resourceFolder = resourceFolder.replaceFirst("src/quizGame/", "");
        String path = resourceFolder + "/" + fileName;
        return getClass().getResource(path);
    }
}
