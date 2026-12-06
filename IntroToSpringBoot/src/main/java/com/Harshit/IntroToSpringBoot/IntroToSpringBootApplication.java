package com.Harshit.IntroToSpringBoot;

import com.Harshit.IntroToSpringBoot.model.Student;
import com.Harshit.IntroToSpringBoot.service.StudentService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;

@SpringBootApplication
public class IntroToSpringBootApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(IntroToSpringBootApplication.class, args);

		Student s = context.getBean(Student.class);
		s.setRollNo(102);
		s.setName("Navin");
		s.setMarks(88);

		StudentService service = context.getBean(StudentService.class);
		service.addStudent(s);

		List<Student> students = service.getStudents();
		System.out.println(students);
	}

}
