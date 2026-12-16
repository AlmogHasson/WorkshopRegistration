package patmal.workshops.student.impl.logic;

import org.springframework.stereotype.Repository;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
class InMemoryWorkshopRepository implements WorkshopRepository {
    private final Map<String, Instructor> instructors = new LinkedHashMap<>();
    private final Map<Integer, Workshop> workshops = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Team> teams = new LinkedHashMap<>();
    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    @Override
    public Instructor getInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return List.copyOf(instructors.values());
    }

    @Override
    public void saveInstructor(Instructor instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return List.copyOf(workshops.values());
    }

    @Override
    public void saveWorkshop(Workshop workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public Student getStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return List.copyOf(students.values());
    }

    @Override
    public void saveStudent(Student student) {
        students.put(student.getId(), student);
    }

    @Override
    public Team getTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Team> getTeams() {
        return List.copyOf(teams.values());
    }

    @Override
    public void saveTeam(Team team) {
        teams.put(team.getId(), team);
    }

    @Override
    public int nextWorkshopId() {
        return nextWorkshopId++;
    }

    @Override
    public int nextTeamId() {
        return nextTeamId++;
    }
}
