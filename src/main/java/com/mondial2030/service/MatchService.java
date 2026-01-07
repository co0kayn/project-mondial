package com.mondial2030.service;

import com.mondial2030.model.Match;
import com.mondial2030.repository.MatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MatchService {
    @Autowired
    private MatchRepository matchRepository;

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    public Match createMatch(Match match) {
        // Here you could add logic to validate the Stadium availability
        return matchRepository.save(match);
    }

    public Match updateMatch(Long id, Match matchDetails) {
        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Match not found"));
            
        match.setEquipeDomicile(matchDetails.getEquipeDomicile());
        match.setEquipeExterieur(matchDetails.getEquipeExterieur());
        match.setDateHeure(matchDetails.getDateHeure());
        match.setStade(matchDetails.getStade());
        match.setStatut(matchDetails.getStatut());
        match.setPrixBase(matchDetails.getPrixBase());
        
        return matchRepository.save(match);
    }
}