package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.repositories.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository repo;
    private final EmailService emailService;
    public FeedbackServiceImpl(FeedbackRepository repo, EmailService emailService) {

        this.repo = repo;
        this.emailService = emailService;
    }

    @Override
    public Collection<Feedback> listAll() throws SQLException {
        return repo.findAll();
    }

    @Override
    public Collection<Feedback> listByEvent(long eventId) throws SQLException {
        return repo.findByEventId(eventId);
    }

    @Override
    public Optional<Feedback> get(long id) throws SQLException {
        return repo.findById(id);
    }

    @Override
    @Transactional
    public Optional<Feedback> create(long eventId, long userId, String name, String message) throws SQLException {
        // ID & CREATED_AT are DB-generated; pass null for created_At
        Feedback toInsert = new Feedback(0L, eventId, userId, name, message, (LocalDateTime) null);
        emailService.sendCommentEmail(toInsert);
        return repo.create(toInsert);
    }

    @Override
    @Transactional
    public Optional<Feedback> update(Feedback feedback) throws SQLException {
        // created_At remains unchanged by updates
        return repo.update(feedback);
    }

    @Override
    @Transactional
    public boolean delete(long id) throws SQLException {
        return repo.delete(id);
    }
}
