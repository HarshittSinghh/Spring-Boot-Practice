package com.Harshit.SpringDataJPA.Repo;

import com.Harshit.SpringDataJPA.Model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepo extends JpaRepository<Student, Integer> {

    List<Student> findByName(String name);

    @Query("select s from Student s where s.marks > ?1")
    List<Student> findByMarks(int marks);
}
