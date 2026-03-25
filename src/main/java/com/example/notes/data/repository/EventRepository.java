package com.example.notes.data.repository;


import com.example.notes.data.entity.EventEntity;
import com.example.notes.data.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<com.example.notes.data.entity.EventEntity, Long> {
}
