package be.smc.education.mystage.infrastructure.filestorage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Slf4j
public class FileStorageService {

    private static final byte[] PDF_SIGNATURE = {'%', 'P', 'D', 'F', '-'};
    private static final Pattern STORED_FILENAME =
            Pattern.compile("^[0-9a-fA-F-]{36}(?:_[a-zA-Z0-9._-]+)?\\.(pdf|png|jpg|jpeg|webp)$",
                    Pattern.CASE_INSENSITIVE);

    @Value("${app.upload.dir}")
    private String uploadDir;

    public String store(MultipartFile file) {
        validatePdf(file);

        try {
            Path uploadPath = getUploadPath();
            Files.createDirectories(uploadPath);

            String filename = UUID.randomUUID() + ".pdf";
            Path targetPath = resolveStoredFile(uploadPath, filename);

            Files.copy(file.getInputStream(), targetPath);

            return "/api/v1/files/" + filename;
        } catch (IOException e) {
            log.error("Unable to store uploaded PDF", e);
            throw new RuntimeException("Erreur lors du stockage du fichier");
        }
    }

    public String storeImage(MultipartFile file) {
        String extension = validateImage(file);

        try {
            Path uploadPath = getUploadPath();
            Files.createDirectories(uploadPath);

            String filename = UUID.randomUUID() + "." + extension;
            Path targetPath = resolveStoredFile(uploadPath, filename);

            Files.copy(file.getInputStream(), targetPath);

            return "/api/v1/files/" + filename;
        } catch (IOException e) {
            log.error("Unable to store uploaded image", e);
            throw new RuntimeException("Erreur lors du stockage de l'image");
        }
    }

    public Path load(String filename) {
        if (filename == null || !STORED_FILENAME.matcher(filename).matches()) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }

        return resolveStoredFile(getUploadPath(), filename);
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier PDF est vide");
        }

        try (InputStream input = file.getInputStream()) {
            byte[] signature = input.readNBytes(PDF_SIGNATURE.length);
            if (!java.util.Arrays.equals(signature, PDF_SIGNATURE)) {
                throw new IllegalArgumentException("Le contenu du fichier n'est pas un PDF valide");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le fichier PDF", e);
        }
    }

    private String validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier image est vide");
        }

        String contentType = file.getContentType();
        String extension = switch (contentType == null ? "" : contentType) {
            case "image/png" -> "png";
            case "image/jpeg" -> "jpg";
            case "image/webp" -> "webp";
            default -> throw new IllegalArgumentException("Seules les images PNG, JPG ou WebP sont acceptées");
        };

        try (InputStream input = file.getInputStream()) {
            byte[] signature = input.readNBytes(12);
            if (!hasValidImageSignature(signature, extension)) {
                throw new IllegalArgumentException("Le contenu du fichier n'est pas une image valide");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire l'image", e);
        }

        return extension;
    }

    private boolean hasValidImageSignature(byte[] signature, String extension) {
        if ("png".equals(extension)) {
            return signature.length >= 8
                    && signature[0] == (byte) 0x89
                    && signature[1] == 0x50
                    && signature[2] == 0x4E
                    && signature[3] == 0x47
                    && signature[4] == 0x0D
                    && signature[5] == 0x0A
                    && signature[6] == 0x1A
                    && signature[7] == 0x0A;
        }
        if ("jpg".equals(extension)) {
            return signature.length >= 3
                    && signature[0] == (byte) 0xFF
                    && signature[1] == (byte) 0xD8
                    && signature[2] == (byte) 0xFF;
        }
        if ("webp".equals(extension)) {
            return signature.length >= 12
                    && signature[0] == 0x52
                    && signature[1] == 0x49
                    && signature[2] == 0x46
                    && signature[3] == 0x46
                    && signature[8] == 0x57
                    && signature[9] == 0x45
                    && signature[10] == 0x42
                    && signature[11] == 0x50;
        }
        return false;
    }

    private Path getUploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    private Path resolveStoredFile(Path uploadPath, String filename) {
        Path resolved = uploadPath.resolve(filename).normalize();
        if (!resolved.startsWith(uploadPath)) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }
        return resolved;
    }
}
