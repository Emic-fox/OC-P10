package com.ycyw.users;

import java.util.Collection;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/** Accès aux utilisateurs, clients et conseillers, pour les autres modules. */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Retourne l'utilisateur ayant l'email donné
     * @param email l'email recherché
     * @return l'utilisateur
     * @throws ResponseStatusException 404 si aucun utilisateur n'a cet email
     */
    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }

    /**
     * Retourne tous les conseillers, connectés ou non
     * @return les conseillers, ou une liste vide s'il n'y en a aucun
     */
    @Transactional(readOnly = true)
    public List<User> getAdvisors() {
        return userRepository.findByRole(Role.ADVISOR);
    }

    /**
     * Indique si au moins un des emails donnés est celui d'un conseiller
     * @param emails les emails à vérifier
     * @return vrai si l'un d'eux appartient à un conseiller
     */
    @Transactional(readOnly = true)
    public boolean hasAdvisorAmong(Collection<String> emails) {
        return userRepository.existsByRoleAndEmailIn(Role.ADVISOR, emails);
    }
}