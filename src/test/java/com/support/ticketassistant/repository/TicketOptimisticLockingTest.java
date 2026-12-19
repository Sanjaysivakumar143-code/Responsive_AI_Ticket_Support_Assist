package com.support.ticketassistant.repository;

import com.support.ticketassistant.domain.Priority;
import com.support.ticketassistant.domain.Ticket;
import com.support.ticketassistant.domain.TicketStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies @Version against the real database. Deliberately NOT @Transactional:
 * each repository call runs in its own transaction, so the two loads below return
 * two independent (detached) copies - just like two concurrent requests would.
 */
@SpringBootTest
class TicketOptimisticLockingTest {

    @Autowired private TicketRepository ticketRepository;

    @Test
    void newTicket_startsAtVersionZero_andIncrementsOnUpdate() {
        Ticket saved = ticketRepository.save(newTicket());
        assertEquals(0L, saved.getVersion());

        saved.setStatus(TicketStatus.PROCESSING);
        Ticket updated = ticketRepository.save(saved);
        assertEquals(1L, updated.getVersion());
    }

    @Test
    void staleUpdate_isRejected() {
        Integer id = ticketRepository.save(newTicket()).getId();

        Ticket copyA = ticketRepository.findById(id).orElseThrow();
        Ticket copyB = ticketRepository.findById(id).orElseThrow();

        copyA.setStatus(TicketStatus.COMPLETED);
        ticketRepository.save(copyA);                    // version 0 -> 1

        copyB.setStatus(TicketStatus.FAILED);            // still holds version 0
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> ticketRepository.save(copyB));

        // The first writer's change survived.
        assertEquals(TicketStatus.COMPLETED, ticketRepository.findById(id).orElseThrow().getStatus());
    }

    private Ticket newTicket() {
        Ticket t = new Ticket();
        t.setCustomerId("TEST-CUST");
        t.setSubject("Locking test");
        t.setDescription("Synthetic ticket for optimistic locking test");
        t.setPriority(Priority.LOW);
        t.setProduct("Test");
        t.setStatus(TicketStatus.PENDING);
        t.setCreatedAt(Instant.now());
        t.setUpdatedAt(Instant.now());
        return t;
    }
}
