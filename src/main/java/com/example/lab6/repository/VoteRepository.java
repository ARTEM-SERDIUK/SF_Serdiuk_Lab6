package com.example.lab6.repository;

import com.example.lab6.model.Vote;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoteRepository extends CrudRepository<Vote, Long> {
    boolean existsByPollIdAndVoterNameIgnoreCase(Long pollId, String voterName);
}