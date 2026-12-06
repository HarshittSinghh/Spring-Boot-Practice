package com.Harshit.SpringDataJPA.Repo;

import com.Harshit.SpringDataJPA.Model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobPostRepo extends JpaRepository<JobPost, Integer> {

    List<JobPost> findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCase(
            String profileKeyword, String descriptionKeyword);
}
