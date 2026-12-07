package com.bruno.messagestatus.repository;

import com.bruno.messagestatus.TestConfig;
import com.bruno.messagestatus.domain.DocType;
import com.bruno.messagestatus.domain.Message;
import com.bruno.messagestatus.domain.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestConfig.class)
class MessageRepositoryTest {

    @Autowired
    private MessageRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void clearSeedData() {
        repository.deleteAll();
    }

    @Test
    void findByStatusReturnsOnlyMatchingMessages() {
        Message received = repository.save(newMessage("A"));
        Message failed = newMessage("B");
        failed.changeStatus(Status.FAILED);
        repository.save(failed);

        List<Message> result = repository.findByStatus(Status.RECEIVED);

        assertThat(result).extracting(Message::getId).containsExactly(received.getId());
    }

    @Test
    void statusIsStoredAsString() {
        Message saved = repository.save(newMessage("A"));
        entityManager.flush();

        Object raw = entityManager.getEntityManager()
                .createNativeQuery("select status from message where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(raw).isEqualTo("RECEIVED");
    }

    private static Message newMessage(String sender) {
        return new Message("UNH+1", sender, "RETAIL_AG", DocType.INVOICE, Instant.now());
    }
}
