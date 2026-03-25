package com.example.notes.service;


import com.example.notes.data.entity.EventEntity;
import com.example.notes.data.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public List<EventEntity> getAllEvents() {
        return repository.findAll();
    }

    public EventEntity saveEvent(EventEntity event) {
        return repository.save(event);
    }

    public void deleteEvent(Long id) {
        repository.deleteById(id);
    }
}