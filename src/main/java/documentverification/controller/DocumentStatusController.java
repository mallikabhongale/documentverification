
package documentverification.controller;

import documentverification.model.Document;
import documentverification.repository.DocumentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Controller
public class DocumentStatusController {

    private final DocumentRepository documentRepository;

    public DocumentStatusController(
            DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @GetMapping("/my-documents")
    @ResponseBody
    public ResponseEntity<?> getMyDocuments(HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(401).body("Please login first.");
        }

        List<Document> documents =
                documentRepository.findByUserId(userId);

        return ResponseEntity.ok(documents);
    }
}
