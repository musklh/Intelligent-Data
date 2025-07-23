package edu.jimei.projecttachy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication//(exclude = {DataSourceAutoConfiguration.class})
public class ProjectTachyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectTachyApplication.class, args);
    }

}
