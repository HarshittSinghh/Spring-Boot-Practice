package com.Harshit.SpringDataJPA.Service;

import com.Harshit.SpringDataJPA.Model.JobPost;
import com.Harshit.SpringDataJPA.Repo.JobPostRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobPostService {

    private final JobPostRepo repo;

    public JobPostService(JobPostRepo repo) {
        this.repo = repo;
    }

    public List<JobPost> search(String keyword) {
        return repo.findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCase(
                keyword, keyword);
    }
}
