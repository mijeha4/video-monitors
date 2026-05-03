package chsu.example.sports_medicine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.spring.annotation.EnableVaadin;

@SpringBootApplication(scanBasePackages = "chsu.example")
@EnableVaadin("chsu.example") 
public class VideoMonitorsApplication {

    public static void main(String[] args) {
        SpringApplication.run(VideoMonitorsApplication.class, args);
    }
}