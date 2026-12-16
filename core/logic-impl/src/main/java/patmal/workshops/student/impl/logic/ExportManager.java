package patmal.workshops.student.impl.logic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Person;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

@Component
class ExportManager {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private final WorkshopRepository repository;

    @Autowired
    ExportManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    void exportInstructorsDataToJson(File targetFileName) {
        JsonArray result = new JsonArray();
        List<Workshop> workshops = repository.getWorkshops();
        List<Team> teams = repository.getTeams();

        for (Instructor instructor : repository.getInstructors()) {
            JsonObject instructorJson = personDetails(instructor);
            JsonArray workshopArray = new JsonArray();

            for (Workshop workshop : workshops) {
                if (!instructor.equals(workshop.getInstructor())) {
                    continue;
                }

                JsonObject workshopJson = workshopDetails(workshop);
                JsonArray teamArray = new JsonArray();
                for (Team team : teams) {
                    if (workshop.getId().equals(team.getWorkshop().getId())) {
                        teamArray.add(teamWithStudents(team));
                    }
                }
                workshopJson.add("teams", teamArray);
                workshopArray.add(workshopJson);
            }

            instructorJson.add("workshops", workshopArray);
            result.add(instructorJson);
        }

        writeJson(targetFileName, result);
    }

    void exportStudentsDataToJson(File targetFileName) {
        JsonArray result = new JsonArray();
        List<Team> teams = repository.getTeams();

        for (Student student : repository.getStudents()) {
            JsonObject studentJson = personDetails(student);
            studentJson.add("team", JsonNull.INSTANCE);

            for (Team team : teams) {
                if (!team.getStudents().contains(student)) {
                    continue;
                }

                JsonObject teamJson = new JsonObject();
                teamJson.addProperty("id", team.getId());
                teamJson.addProperty("name", team.getName());

                JsonArray studentIds = new JsonArray();
                for (Student member : team.getStudents()) {
                    studentIds.add(member.getId());
                }

                teamJson.add("studentIds", studentIds);
                teamJson.add("workshop", workshopWithInstructor(team.getWorkshop()));
                studentJson.add("team", teamJson);
                break;
            }

            result.add(studentJson);
        }

        writeJson(targetFileName, result);
    }

    void exportTeamsDataToJson(File targetFileName) {
        JsonArray result = new JsonArray();

        for (Team team : repository.getTeams()) {
            JsonObject teamJson = teamWithStudents(team);
            teamJson.add("workshop", workshopWithInstructor(team.getWorkshop()));
            result.add(teamJson);
        }

        writeJson(targetFileName, result);
    }

    private static void writeJson(File targetFile, JsonArray data) {
        try {
            Files.writeString(targetFile.toPath(), GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write JSON to " + targetFile, e);
        }
    }

    private static JsonObject personDetails(Person person) {
        JsonObject json = new JsonObject();
        json.addProperty("id", person.getId());
        json.addProperty("name", person.getName());
        json.addProperty("email", person.getEmail());
        return json;
    }

    private static JsonObject workshopDetails(Workshop workshop) {
        JsonObject json = new JsonObject();
        json.addProperty("id", workshop.getId());
        json.addProperty("name", workshop.getName());
        json.addProperty("description", workshop.getDescription());
        return json;
    }

    private static JsonObject teamWithStudents(Team team) {
        JsonObject json = new JsonObject();
        json.addProperty("id", team.getId());
        json.addProperty("name", team.getName());

        JsonArray members = new JsonArray();
        for (Student student : team.getStudents()) {
            members.add(personDetails(student));
        }
        json.add("students", members);
        return json;
    }

    private static JsonObject workshopWithInstructor(Workshop workshop) {
        JsonObject json = workshopDetails(workshop);
        Instructor instructor = workshop.getInstructor();
        json.add("instructor", instructor == null ? JsonNull.INSTANCE : personDetails(instructor));
        return json;
    }
}
