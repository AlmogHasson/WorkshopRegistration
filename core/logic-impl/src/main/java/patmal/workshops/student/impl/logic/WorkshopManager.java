package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkShopImpl;

import java.util.List;

@Component
class WorkshopManager {
    private static final Logger LOGGER = LogManager.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    WorkshopManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    Workshop createWorkshop(String name, String description) {
        Workshop workshop = new WorkShopImpl(repository.nextWorkshopId(), name, description, null);
        repository.saveWorkshop(workshop);
        LOGGER.info("Created workshop {}", workshop.getId());
        return workshop;
    }

    void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        ((WorkShopImpl) workshop).setInstructor(instructor);
        ((InstructorImpl) instructor).addWorkshop(workshop);
    }

    Workshop getWorkshop(Integer id) {
        return repository.getWorkshop(id);
    }

    List<Workshop> getWorkshops() {
        return repository.getWorkshops();
    }
}
