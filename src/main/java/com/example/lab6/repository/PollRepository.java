package com.example.lab6.repository;

import com.example.lab6.model.Poll;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PollRepository extends CrudRepository<Poll, Long> {

    List<Poll> findAllByOrderByIdAsc();

    @Query("SELECT DISTINCT p FROM Poll p LEFT JOIN FETCH p.candidates " +
            "WHERE (:active IS NULL OR p.active = :active) " +
            "AND (:ownerName = '' OR LOWER(p.ownerName) = LOWER(:ownerName)) " +
            "AND (:titlePattern = '' OR LOWER(p.title) LIKE LOWER(:titlePattern)) " +
            "ORDER BY p.id")
    List<Poll> searchByCriteria(
            @Param("active") Boolean active,
            @Param("ownerName") String ownerName,
            @Param("titlePattern") String titlePattern
    );

    List<Poll> findActiveByOwnerNamed(@Param("ownerName") String ownerName);
}