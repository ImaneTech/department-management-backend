package com.university.deptmgmt.department_management_backend.service;
import com.university.deptmgmt.department_management_backend.dto.ReunionDto;
import com.university.deptmgmt.department_management_backend.model.CategorieReunion;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ReunionService {
    private static final Logger logger = LoggerFactory.getLogger(ReunionService.class);
    
    private final ReunionRepository reunionRepository;
    private final EnseignantRepository enseignentRepository;
    private final EmailService emailService;

    public ReunionService(ReunionRepository reunionRepository, EnseignantRepository enseignentRepository, EmailService emailService) {
        this.reunionRepository = reunionRepository;
        this.enseignentRepository = enseignentRepository;
        this.emailService = emailService;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        logger.debug("Authentication object: {}", authentication);
        
        if (authentication == null) {
            logger.error("No authentication found in SecurityContext");
            throw new IllegalStateException("Utilisateur non authentifié");
        }
        
        Object principal = authentication.getPrincipal();
        logger.debug("Principal type: {}", principal.getClass().getName());
        
        if (principal instanceof User) {
            User user = (User) principal;
            logger.debug("User found: {}", user.getId());
            return user;
        } else {
            logger.error("Principal is not a User instance: {}", principal);
            throw new IllegalStateException("Type d'utilisateur non supporté");
        }
    }

    public ReunionEntity creerReunion(ReunionEntity reunion) {
        User currentUser = getCurrentUser();
        reunion.setUser(currentUser);
        
        if (reunion.getEnseignants() != null && !reunion.getEnseignants().isEmpty()) {
            List<Long> ids = reunion.getEnseignants().stream()
                    .map(EnseignantEntity::getIdEnseignent)
                    .collect(Collectors.toList());

            List<EnseignantEntity> enseignants = enseignentRepository.findAllById(ids);
            reunion.setEnseignants(enseignants);
        }

        ReunionEntity saved = reunionRepository.save(reunion);

        if (reunion.isEnvoyerEmail() && reunion.getEnseignants() != null) {
            String contenu = String.format(
                    "Bonjour,\n\nVous êtes invité à une réunion.\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nCordialement.",
                    reunion.getSujet(),
                    reunion.getDate(),
                    reunion.getHeure(),
                    reunion.getLieu(),
                    reunion.getDescription()
            );
            emailService.envoyerInvitation(reunion.getEnseignants(), "Invitation à une réunion", contenu);
        }

        return saved;
    }

    public List<EnseignantEntity> getAllEnseignants() {
        return enseignentRepository.findAll();
    }


    public List<ReunionEntity> getAllReunions() {
        User currentUser = getCurrentUser();
        return reunionRepository.findByUser(currentUser);
    }

    public ReunionEntity getReunionById(Long id) {
        logger.debug("Trying to get reunion with id: {}", id);
        User currentUser = getCurrentUser();
        logger.debug("Current user: {}", currentUser.getId());
        
        return reunionRepository.findById(id)
                .filter(reunion -> {
                    // Vérifier que la réunion appartient à l'utilisateur courant
                    if (reunion.getUser() == null) {
                        logger.warn("Reunion {} has no user associated", id);
                        return false;
                    }
                    boolean isAuthorized = reunion.getUser().getId().equals(currentUser.getId());
                    if (!isAuthorized) {
                        logger.warn("User {} is not authorized to access reunion {}", currentUser.getId(), id);
                    }
                    return isAuthorized;
                })
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable ou accès non autorisé"));
    }


    public List<ReunionEntity> getReunionsByStatus(etat etat) {
        User currentUser = getCurrentUser();
        return reunionRepository.findByUserAndEtatOrderByDateAscHeureAsc(currentUser, etat);
    }

    public ReunionEntity getDerniereReunion() {
        User currentUser = getCurrentUser();
        return reunionRepository.findByUser(currentUser)
                .stream()
                .max((r1, r2) -> {
                    int dateCompare = r2.getDate().compareTo(r1.getDate());
                    if (dateCompare == 0) {
                        return r2.getHeure().compareTo(r1.getHeure());
                    }
                    return dateCompare;
                })
                .orElse(null);
    }

  /*  // Ajoutez cette méthode
    public ReunionEntity updateReunionEtat(Long id, etat nouvelEtat) {
        ReunionEntity reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        reunion.setEtat(nouvelEtat);
        return reunionRepository.save(reunion);
    }*/

    @Transactional
    public ReunionEntity updateReunionEtat(Long id, etat nouvelEtat) {
        logger.debug("Updating reunion {} status to {}", id, nouvelEtat);
        User currentUser = getCurrentUser();
        
        ReunionEntity reunion = reunionRepository.findById(id)
                .filter(r -> {
                    if (r.getUser() == null) {
                        logger.warn("Reunion {} has no user associated", id);
                        return false;
                    }
                    boolean isAuthorized = r.getUser().getId().equals(currentUser.getId());
                    if (!isAuthorized) {
                        logger.warn("User {} is not authorized to update reunion {}", currentUser.getId(), id);
                    }
                    return isAuthorized;
                })
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable ou accès non autorisé"));

        if (reunion.getEtat() == nouvelEtat) {
            logger.warn("Attempt to set same status {} for reunion {}", nouvelEtat, id);
            throw new IllegalStateException("Le statut est déjà à " + nouvelEtat);
        }

        logger.info("Updating reunion {} status from {} to {}", id, reunion.getEtat(), nouvelEtat);
        reunion.setEtat(nouvelEtat);
        return reunionRepository.save(reunion);
    }


/*

    @Transactional
    public ReunionEntity uploadPvFile(Long reunionId, MultipartFile file) {
        ReunionEntity reunion = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        try {
            String uploadDir = "uploads/pv";
            Files.createDirectories(Paths.get(uploadDir));

            String fileName = "pv_" + reunionId + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Pour accès via HTTP
            reunion.setPvFilePath("/uploads/pv/" + fileName);

            return reunionRepository.save(reunion);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'upload du PV : " + e.getMessage(), e);
        }
    }
*/


    @Transactional
    public ReunionEntity uploadPvFile(Long reunionId, MultipartFile file) {
        User currentUser = getCurrentUser();
        ReunionEntity reunion = reunionRepository.findById(reunionId)
                .filter(r -> r.getUser().equals(currentUser))
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        try {
            reunion.setPvFileData(file.getBytes());
            reunion.setPvFileName(file.getOriginalFilename());
            reunion.setPvFileType(file.getContentType());

            return reunionRepository.save(reunion);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier : " + e.getMessage(), e);
        }
    }


/*
    public ReunionEntity creerReunionDepuisDto(ReunionDto dto) {
        ReunionEntity reunion = new ReunionEntity();
        reunion.setSujet(dto.getSujet());
        reunion.setDate(LocalDate.parse(dto.getDate()));
        reunion.setHeure(LocalTime.parse(dto.getHeure()));
        reunion.setLieu(dto.getLieu());
        reunion.setDescription(dto.getDescription());
        reunion.setCategorie(CategorieReunion.valueOf(dto.getCategorie().toUpperCase()));
        reunion.setEnvoyerEmail(dto.isEnvoyerEmail());

        // Récupérer les enseignants depuis la base
        List<EnseignantEntity> enseignants = dto.getEnseignants().stream()
                .map(e -> enseignentRepository.findById(e.getIdEnseignent()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        reunion.setEnseignants(enseignants);

        // Sauvegarde
        ReunionEntity saved = reunionRepository.save(reunion);

        // Envoi email
        if (dto.isEnvoyerEmail()) {
            String message = String.format(
                    "Bonjour,\n\nVous êtes invité à une réunion :\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nMerci.",
                    dto.getSujet(), dto.getDate(), dto.getHeure(), dto.getLieu(), dto.getDescription()
            );

            emailService.envoyerInvitation(enseignants, "Invitation à une réunion", message);
        }

        return saved;
    }*/
/*
    @Transactional
    public ReunionEntity creerReunionDepuisDto(ReunionDto dto) {
        ReunionEntity reunion = new ReunionEntity();
        reunion.setSujet(dto.getSujet());
        reunion.setDate(LocalDate.parse(dto.getDate()));
        reunion.setHeure(LocalTime.parse(dto.getHeure()));
        reunion.setLieu(dto.getLieu());
        reunion.setDescription(dto.getDescription());
        reunion.setCategorie(CategorieReunion.valueOf(dto.getCategorie().toUpperCase()));
        reunion.setEnvoyerEmail(dto.isEnvoyerEmail());
        reunion.setEtat(etat.avenir); // Définir l'état par défaut

        // Récupérer les enseignants depuis la base
        List<EnseignantEntity> enseignants = dto.getEnseignants().stream()
                .map(e -> enseignentRepository.findById(e.getIdEnseignent())
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList()));

        reunion.setEnseignants(enseignants);

        // Sauvegarde
        ReunionEntity saved = reunionRepository.save(reunion);

        // Envoi email si demandé
        if (dto.isEnvoyerEmail() && !enseignants.isEmpty()) {
            String message = String.format(
                    "Bonjour,\n\nVous êtes invité à une réunion :\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nCordialement.",
                    dto.getSujet(), dto.getDate(), dto.getHeure(), dto.getLieu(), dto.getDescription()
            );

            try {
                emailService.envoyerInvitation(enseignants, "Invitation à une réunion: " + dto.getSujet(), message);
            } catch (Exception e) {
                // Log l'erreur mais ne pas interrompre le processus
                System.err.println("Erreur lors de l'envoi des emails: " + e.getMessage());
            }
        }

        return saved;
    }
*/

    @Transactional
    public ReunionEntity creerReunionDepuisDto(ReunionDto dto) {
        User currentUser = getCurrentUser();
        ReunionEntity reunion = new ReunionEntity();
        reunion.setUser(currentUser);
        reunion.setSujet(dto.getSujet());
        reunion.setDate(LocalDate.parse(dto.getDate()));
        reunion.setHeure(LocalTime.parse(dto.getHeure()));
        reunion.setLieu(dto.getLieu());
        reunion.setDescription(dto.getDescription());
        reunion.setCategorie(CategorieReunion.valueOf(dto.getCategorie().toUpperCase()));
        reunion.setEnvoyerEmail(dto.isEnvoyerEmail());
        reunion.setEtat(etat.avenir);

        List<EnseignantEntity> enseignants = Optional.ofNullable(dto.getEnseignants())
                .orElse(Collections.emptyList())  // si null, on remplace par une liste vide
                .stream()
                .map(e -> enseignentRepository.findById(e.getIdEnseignent()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        reunion.setEnseignants(enseignants);

        // ... reste du code inchangé
        // Sauvegarde
        ReunionEntity saved = reunionRepository.save(reunion);

        String nomDepartement = "";
        if (reunion.getDepartement() != null) {
            nomDepartement = reunion.getDepartement().getName();
        }
        // Envoi email si demandé
        if (dto.isEnvoyerEmail() && !enseignants.isEmpty()) {

            String message = String.format(
                    "Bonjour,\n\nJ'ai le plaisir de vous inviter à participer à une réunion organisée par le département %s.\n\n" +
                            "Voici les détails de la réunion ::\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nCordialement.",
                    nomDepartement,
                    dto.getSujet(),
                    dto.getDate(),
                    dto.getHeure(),
                    dto.getLieu(),
                    dto.getDescription()
            );

            try {
                emailService.envoyerInvitation(enseignants, "Invitation à une réunion: " + dto.getSujet(), message);
            } catch (Exception e) {
                // Log l'erreur mais ne pas interrompre le processus
                System.err.println("Erreur lors de l'envoi des emails: " + e.getMessage());
            }
        }

        return saved;
    }

    public List<ReunionEntity> getAllUpcomingReunions() {
        User currentUser = getCurrentUser();
        return reunionRepository.findByUserAndEtatOrderByDateAscHeureAsc(currentUser, etat.avenir);
    }

    public long getUpcomingReunionsCount() {
        User currentUser = getCurrentUser();
        return reunionRepository.findByUserAndEtatOrderByDateAscHeureAsc(currentUser, etat.avenir).size();
    }

    public List<ReunionEntity> findUpcomingMeetings() {
        User currentUser = getCurrentUser();
        LocalDate today = LocalDate.now();
        return reunionRepository.findByUserAndEtatOrderByDateAscHeureAsc(currentUser, etat.avenir)
                .stream()
                .filter(reunion -> reunion.getDate().isAfter(today) || reunion.getDate().equals(today))
                .limit(4)
                .collect(Collectors.toList());
    }
}