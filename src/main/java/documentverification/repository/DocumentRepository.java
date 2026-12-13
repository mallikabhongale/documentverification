
package documentverification.repository;

import documentverification.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Integer> {

    List<Document> findByUserId(Integer userId);

    boolean existsByDocumentNumber(String documentNumber);
}