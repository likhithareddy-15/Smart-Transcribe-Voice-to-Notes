package com.smarttranscribe.repository;

import com.smarttranscribe.entity.Keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {
    List<Keyword> findByNote_Id(Long noteId);
    void deleteByNote_Id(Long noteId);
}
