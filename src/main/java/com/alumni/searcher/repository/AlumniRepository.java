package com.alumni.searcher.repository;

import com.alumni.searcher.entity.Alumni;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlumniRepository extends JpaRepository<Alumni, Long> {

    List<Alumni> findByUniversityIgnoreCase(String university);

    List<Alumni> findByUniversityIgnoreCaseAndPassoutYear(String university, Integer passoutYear);
}
