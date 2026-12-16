package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static patmal.workshops.student.impl.logic.OperationValidation.rejected;

@Component
class TeamManager {
    private static final Logger LOGGER = LogManager.getLogger(TeamManager.class);

    private final WorkshopRepository repository;

    @Autowired
    TeamManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Team createTeam(String name, Workshop workshop, List<String> members) {
        Set<String> seenIds = new HashSet<>();
        List<Student> studentList = new ArrayList<>();
        List<Team> existingTeams = repository.getTeams();

        // Validate every member before changing any state.
        for (String studentId : members) {
            if (!seenIds.add(studentId)) {
                throw rejected(
                        "Duplicate student ID: " + studentId);
            }

            Student student = repository.getStudent(studentId);
            if (student == null) {
                throw rejected(
                        "Unknown student ID: " + studentId);
            }

            boolean alreadyAssigned = existingTeams.stream()
                    .anyMatch(team -> team.getStudents().contains(student));

            if (alreadyAssigned) {
                throw rejected(
                        "Student already belongs to a team: " + studentId);
            }

            studentList.add(student);
        }

        TeamImpl team = new TeamImpl(repository.nextTeamId(), name, studentList, workshop);

        for (Student student : studentList) {
            ((StudentImpl) student).setTeam(team);
        }

        repository.saveTeam(team);

        LOGGER.info("Created team {}", team.getId());
        return team;
    }

    Team getTeam(Integer id) {
        return repository.getTeam(id);
    }

    List<Team> getTeams() {
        return repository.getTeams();
    }

    List<Student> getStudentsOfInstructor(String instructorId) {
        return repository.getTeams().stream()
                .filter(team -> {
                    Instructor instructor = team.getWorkshop().getInstructor();
                    return instructor != null && Objects.equals(instructor.getId(), instructorId);
                })
                .flatMap(team -> team.getStudents().stream())
                .toList();
    }

    List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return repository.getTeams().stream()
                .filter(team ->
                        Objects.equals(team.getWorkshop().getId(), workshopId))
                .flatMap(team -> team.getStudents().stream())
                .toList();
    }
}
