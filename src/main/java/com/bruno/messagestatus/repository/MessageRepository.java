package com.bruno.messagestatus.repository;

import com.bruno.messagestatus.domain.Message;
import com.bruno.messagestatus.domain.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByStatus(Status status);

    List<Message> findByStatusAndCreatedAtLessThan(Status status, Instant cutoff);
}
