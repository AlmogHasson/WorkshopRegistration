package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.student.impl.model.StudentImpl;

import java.util.List;

import static patmal.workshops.student.impl.logic.OperationValidation.rejected;
import static patmal.workshops.student.impl.logic.OperationValidation.validateEmail;

@Component
class StudentManager {
    private static final Logger LOGGER = LogManager.getLogger(StudentManager.class);

    private final WorkshopRepository repository;

    @Autowired
    StudentManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Student createStudent(String id, String name, String email) {
        if (repository.getStudent(id) != null) {
            throw rejected(
                    "Student with ID " + id + " already exists."
            );
        }

        validateEmail(email);

        Student student = new StudentImpl(id, name, email);
        LOGGER.info("Created student {}", student.getId());
        repository.saveStudent(student);
        return student;
    }

    Student getStudent(String id) {
        return repository.getStudent(id);
    }

    List<Student> getStudents() {
        return repository.getStudents();
    }

    List<Student> getFreeStudents() {
        List<Team> teams = repository.getTeams();
        return repository.getStudents().stream()
                .filter(student -> teams.stream()
                        .noneMatch(team -> team.getStudents().contains(student)))
                .toList();
    }
}
