package com.example.coursescheduler;

import com.example.coursescheduler.entity.Student;
import com.example.coursescheduler.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CourseSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseSchedulerApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(StudentRepository studentRepository) {
		return args -> {
			if (studentRepository.findByEmail("admin@college.edu").isEmpty()) {
				Student admin = new Student();
				admin.setName("Admin");
				admin.setEmail("admin@college.edu");
				admin.setPassword("admin123");
				admin.setRole("admin");
				studentRepository.save(admin);
				System.out.println("Admin user initialized in the database!");
			}
		};
	}
}
