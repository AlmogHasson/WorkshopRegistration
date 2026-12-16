package patmal.workshops.student.impl.logic;

import org.apache.commons.csv.CSVException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static patmal.workshops.student.impl.logic.OperationValidation.rejected;

@Component
class ImportManager {
    private final StudentManager studentManager;

    @Autowired
    ImportManager(StudentManager studentManager) {
        this.studentManager = studentManager;
    }

    List<Student> importStudentDataFromFile(File source) {
        List<Student> imported = new ArrayList<>();

        try (var reader = Files.newBufferedReader(source.toPath(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.parse(reader)) {

            Iterator<CSVRecord> rows = parser.iterator();

            if (!rows.hasNext() || !rows.next().toList().equals(List.of("id", "name", "email"))) {
                throw rejected("Expected CSV header: id,name,email");
            }

            while (rows.hasNext()) {
                CSVRecord row = rows.next();
                if (row.size() != 3) {
                    throw rejected(
                            "Expected 3 values in CSV record " + row.getRecordNumber());
                }

                Student student = studentManager.createStudent(row.get(0), row.get(1), row.get(2));
                imported.add(student);
            }
        } catch (UncheckedIOException e) {
            if (e.getCause() instanceof CSVException) {
                throw rejected("Malformed CSV in " + source, e.getCause());
            }
            throw e;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + source, e);
        }

        return imported;
    }
}
