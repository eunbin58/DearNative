package com.example.dearnativeagent.diary.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.dearnativeagent.diary.domain.UsefulExpression;

public interface UsefulExpressionRepository extends JpaRepository<UsefulExpression, Long> {
}
