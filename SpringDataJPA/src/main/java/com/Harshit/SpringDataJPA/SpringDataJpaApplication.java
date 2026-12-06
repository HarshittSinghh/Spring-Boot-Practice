package com.Harshit.SpringDataJPA;

import com.Harshit.SpringDataJPA.Model.Student;
import com.Harshit.SpringDataJPA.Repo.StudentRepo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import java.util.List;

@SpringBootApplication
public class SpringDataJpaApplication {

	public static void main(String[] args) {

		ApplicationContext context = SpringApplication.run(SpringDataJpaApplication.class, args);

		StudentRepo repo = context.getBean(StudentRepo.class);


		Student s1 = new Student();
		s1.setRollNo(101);
		s1.setName("Navin");
		s1.setMarks(88);

		Student s2 = new Student();
		s2.setRollNo(102);
		s2.setName("Zlatan");
		s2.setMarks(99);

		Student s3 = new Student();
		s3.setRollNo(103);
		s3.setName("Messi");
		s3.setMarks(100);

		repo.saveAll(List.of(s1, s2, s3));

		repo.delete(s3);

//		System.out.println(repo.findByName("Navin"));
//
//		System.out.println(repo.findByMarks(90));
	}

}
