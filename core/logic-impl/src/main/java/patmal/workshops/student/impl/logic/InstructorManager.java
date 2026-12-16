package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.model.InstructorImpl;

import java.util.List;

import static patmal.workshops.student.impl.logic.OperationValidation.rejected;
import static patmal.workshops.student.impl.logic.OperationValidation.validateEmail;

@Component
class InstructorManager {
    private static final Logger LOGGER = LogManager.getLogger(InstructorManager.class);

    private final WorkshopRepository repository;

    @Autowired
    InstructorManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Instructor createInstructor(String id, String name, String email) {
        if (repository.getInstructor(id) != null) {
            throw rejected(
                    "Instructor with ID " + id + " already exists."
            );
        }

        validateEmail(email);

        Instructor instructor = new InstructorImpl(id, name, email);
        repository.saveInstructor(instructor);

        LOGGER.info("Created instructor {}", instructor.getId());
        return instructor;
    }

    Instructor getInstructor(String id) {
        return repository.getInstructor(id);
    }

    List<Instructor> getInstructors() {
        return repository.getInstructors();
    }
}
