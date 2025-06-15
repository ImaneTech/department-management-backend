package com.university.deptmgmt.department_management_backend.service;
import com.university.deptmgmt.department_management_backend.dto.ReunionDto;
import com.university.deptmgmt.department_management_backend.model.CategorieReunion;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import jakarta.persistence.EntityNotFoundException;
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
//import org.apache.el.stream.Optional;


@Service
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final EnseignantRepository enseignentRepository;
    private final EmailService emailService;


    public ReunionService(ReunionRepository reunionRepository, EnseignantRepository enseignentRepository, EmailService emailService) {
        this.reunionRepository = reunionRepository;
        this.enseignentRepository = enseignentRepository;
        this.emailService = emailService;
    }

    public ReunionEntity creerReunion(ReunionEntity reunion) {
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
        return reunionRepository.findAll();
    }

    public ReunionEntity getReunionById(Long id) {
        return reunionRepository.findById(id).orElse(null);
    }


    public List<ReunionEntity> getReunionsByStatus(etat etat) {
        return reunionRepository.findByEtat(etat);
    }

    public ReunionEntity getDerniereReunion() {
        return reunionRepository.findTopByOrderByDateDescHeureDesc();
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
        ReunionEntity reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable"));

        if (reunion.getEtat() == nouvelEtat) {
            throw new IllegalStateException("Le statut est déjà à " + nouvelEtat);
        }

        reunion.setEtat(nouvelEtat);
        return reunionRepository.save(reunion);  // @Transactional garantit la persistance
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
        ReunionEntity reunion = reunionRepository.findById(reunionId)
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
        ReunionEntity reunion = new ReunionEntity();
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
                    "Bonjour,\n\nJ’ai le plaisir de vous inviter à participer à une réunion organisée par le département de science de la terre  à  la Faculté des Sciences et Techniques  de beni mellal%s.\n\n" +
                            "Voici les détails de la réunion ::\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nCordialement.\n\n",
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
        return reunionRepository.findByEtatOrderByDateAscHeureAsc(etat.avenir);
    }
    public List<ReunionEntity> findUpcomingMeetings() {
        LocalDate today = LocalDate.now();
        // Trouver les 4 prochaines réunions à partir d'aujourd'hui, triées par date et heure
        return reunionRepository.findTop4ByDateGreaterThanEqualOrderByDateAscHeureAsc(today);

    }



    public long getUpcomingReunionsCount() {

        return reunionRepository.countByEtat(etat.avenir);

    }
/*
    public List<ReunionEntity> findUpcomingMeetings() {
        LocalDate today = LocalDate.now();
        // Trouver les 4 prochaines réunions à partir d'aujourd'hui, triées par date et heure
        return reunionRepository.findTop4ByDateGreaterThanEqualOrderByDateAscHeureAsc(today);

    }*/
}





