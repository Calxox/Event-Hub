package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Tags;
import java.util.List;

public interface TagsRepository {
    Tags save(Tags tag);
    List<Tags> findByEventId(long eventId);
    void deleteByEventId(long eventId);
    List<String> findAllTagNames();
}
