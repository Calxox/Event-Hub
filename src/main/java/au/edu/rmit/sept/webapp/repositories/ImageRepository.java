package au.edu.rmit.sept.webapp.repositories;
import au.edu.rmit.sept.webapp.models.ImageData;
import java.util.List;
import java.util.Optional;

public interface ImageRepository {
    int save(String name, byte[] data, Long eventId);
    Optional<ImageData> findById(Long id);
    List<ImageData> findByEventId(Long eventId);
    void deleteById(Long id);
    void deleteByEventId(Long eventId);

}