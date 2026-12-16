package patmal.workshops.student.impl.logic;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.util.List;

interface WorkshopRepository {
    Instructor getInstructor(String id);

    List<Instructor> getInstructors();

    void saveInstructor(Instructor instructor);

    Workshop getWorkshop(Integer id);

    List<Workshop> getWorkshops();

    void saveWorkshop(Workshop workshop);

    Student getStudent(String id);

    List<Student> getStudents();

    void saveStudent(Student student);

    Team getTeam(Integer id);

    List<Team> getTeams();

    void saveTeam(Team team);

    int nextWorkshopId();

    int nextTeamId();
}
