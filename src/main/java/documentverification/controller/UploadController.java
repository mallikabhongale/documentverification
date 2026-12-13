
package documentverification.controller;

import documentverification.model.Document;
import documentverification.repository.DocumentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class UploadController {

    private final DocumentRepository documentRepository;

    public UploadController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @PostMapping("/upload")
    public String uploadDocument(
            @RequestParam String documentType,
            @RequestParam String documentNumber,
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login.html";
        }

        if (file == null || file.isEmpty()) {
            return "redirect:/upload.html?error=empty";
        }

        if (documentRepository.existsByDocumentNumber(documentNumber)) {
            return "redirect:/upload.html?error=duplicate";
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || !originalName.contains(".")) {
            return "redirect:/upload.html?error=invalid";
        }

        String extension = originalName.substring(
                originalName.lastIndexOf(".") + 1
        ).toLowerCase();

        if (!extension.matches("pdf|jpg|jpeg|png")) {
            return "redirect:/upload.html?error=invalid";
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            return "redirect:/upload.html?error=size";
        }

        try {
            Path uploadDirectory = Path.of("uploads")
                    .toAbsolutePath().normalize();

            Files.createDirectories(uploadDirectory);

            String newFileName = UUID.randomUUID() + "." + extension;

            Path targetPath = uploadDirectory.resolve(newFileName);

            Files.copy(file.getInputStream(), targetPath,
                    StandardCopyOption.REPLACE_EXISTING);

            Document document = new Document();
            document.setUserId(userId);
            document.setDocumentType(documentType);
            document.setDocumentNumber(documentNumber);
            document.setFilePath("uploads/" + newFileName);
            document.setStatus("Pending");

            documentRepository.save(document);

            return "redirect:/upload.html?success=true";

        } catch (IOException e) {
            return "redirect:/upload.html?error=upload";
        }
    }
}
