package com.Harshit.JobApp.repo;

import com.Harshit.JobApp.Model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepo extends JpaRepository<JobPost, Integer> {

    @Query("select distinct j from JobPost j left join j.postTechStack tech " +
            "where lower(j.postProfile) like lower(concat('%', :keyword, '%')) " +
            "or lower(j.postDesc) like lower(concat('%', :keyword, '%')) " +
            "or lower(tech) like lower(concat('%', :keyword, '%'))")
    List<JobPost> searchByKeyword(@Param("keyword") String keyword);
}
