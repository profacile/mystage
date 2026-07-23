package be.smc.education.mystage.infrastructure.filestorage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir
    Path uploadDir;

    @Test
    void store_validPdf_usesRandomFilenameWithoutOriginalName() throws Exception {
        FileStorageService service = service();
        MockMultipartFile file = new MockMultipartFile(
                "file", "private-name.pdf", "application/pdf", "%PDF-1.7 content".getBytes());

        String url = service.store(file);
        String filename = url.substring(url.lastIndexOf('/') + 1);

        assertThat(filename)
                .matches("[0-9a-f-]{36}\\.pdf")
                .doesNotContain("private-name");
        assertThat(Files.readString(uploadDir.resolve(filename))).startsWith("%PDF-");
    }

    @Test
    void store_spoofedPdf_isRejected() {
        FileStorageService service = service();
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "not a pdf".getBytes());

        assertThatThrownBy(() -> service.store(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF valide");
    }

    @Test
    void load_pathTraversal_isRejected() {
        FileStorageService service = service();

        assertThatThrownBy(() -> service.load("../secret.pdf"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void load_legacyStoredFilename_isAllowed() {
        FileStorageService service = service();
        String filename = "5da7f645-8f3c-41a9-9284-8f741cfacd37_cv-stage.pdf";

        assertThat(service.load(filename)).isEqualTo(uploadDir.resolve(filename));
    }

    private FileStorageService service() {
        FileStorageService service = new FileStorageService();
        ReflectionTestUtils.setField(service, "uploadDir", uploadDir.toString());
        return service;
    }
}
