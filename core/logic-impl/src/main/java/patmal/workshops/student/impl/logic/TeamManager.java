package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
    private final int minTeamSize;
    private final int maxTeamSize;
    private final int maxStudentsPerInstructor;

    @Autowired
    TeamManager(WorkshopRepository repository,
                @Value("${team.min-students}") int minTeamSize,
                @Value("${team.max-students}") int maxTeamSize,
                @Value("${instructor.max-students}") int maxStudentsPerInstructor) {
        if (minTeamSize <= 0 || maxTeamSize < minTeamSize) {
            throw new IllegalArgumentException(
                    "team.min-students must be positive and at most team.max-students.");
        }
        if (maxStudentsPerInstructor < minTeamSize) {
            throw new IllegalArgumentException(
                    "instructor.max-students must be at least team.min-students.");
        }

        this.repository = repository;
        this.minTeamSize = minTeamSize;
        this.maxTeamSize = maxTeamSize;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;

        LOGGER.info("Team size limits are {} to {} students, with at most {} students per instructor.",
                minTeamSize, maxTeamSize, maxStudentsPerInstructor);
    }

    Team createTeam(String name, Workshop workshop, List<String> members) {
        if (members == null || members.size() < minTeamSize || members.size() > maxTeamSize) {
            throw rejected("Teams must have between " + minTeamSize + " and " + maxTeamSize + " students.");
        }

        Instructor instructor = workshop == null ? null : workshop.getInstructor();
        if (instructor == null) {
            throw rejected("A team can only register for a workshop with an instructor.");
        }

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

        int assignedStudents = getStudentsOfInstructor(instructor.getId()).size();
        if (studentList.size() > maxStudentsPerInstructor - assignedStudents) {
            throw rejected("Instructor " + instructor.getId() + " would exceed the limit of "
                    + maxStudentsPerInstructor + " students.");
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
