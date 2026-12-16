package patmal.workshops.student.impl.logic;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackageClasses = WorkshopConfiguration.class)
@PropertySource("classpath:application.properties")
public class WorkshopConfiguration {
}
