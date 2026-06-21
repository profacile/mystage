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
            Pattern.compile("^[0-9a-fA-F-]{36}(?:_[a-zA-Z0-9._-]+)?\\.pdf$",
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
