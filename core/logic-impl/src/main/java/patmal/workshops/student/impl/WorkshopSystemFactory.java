package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.logic.WorkshopConfiguration;

public final class WorkshopSystemFactory {
    private WorkshopSystemFactory() {
    }

    /**
     * Starts an independent registration system for callers that use the course API.
     */
    public static WorkshopSystem create() {
        var context = new AnnotationConfigApplicationContext(WorkshopConfiguration.class);
        return context.getBean(WorkshopSystem.class);
    }
}
