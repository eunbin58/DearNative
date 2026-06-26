package com.example.dearnativeagent.diary.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.dearnativeagent.diary.domain.GrammarPoint;

public interface GrammarPointRepository extends JpaRepository<GrammarPoint, Long> {
}
