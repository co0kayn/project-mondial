package com.mondial2030.repository;

import com.mondial2030.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByProprietaireId(Long utilisateurId);
    Ticket findByCodeUnique(String codeUnique);
}