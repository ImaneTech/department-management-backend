/*package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
/*
public class ModuleService {
    @Autowired
    private ModuleRepository moduleRepository;
public ModuleEntity addModule(ModuleEntity module){
    return moduleRepository.save(module);
}

public List<ModuleEntity> getAllModules (){
    return moduleRepository.findAll();
}***********


public class ModuleService {
    @Autowired
    private ModuleRepository moduleRepository;

    public ModuleEntity addModule(ModuleEntity module) {
        // Vérification de la condition avant de sauvegarder l'entité
        if (!module.isAvecSortie() && module.getNbr_heur_SORTIE() != null) {
            throw new IllegalArgumentException("Vous ne pouvez pas entrer de nombre d'heures de sortie si 'AvecSortie' est false.");
        }

        return moduleRepository.save(module);
    }

    public List<ModuleEntity> getAllModules() {
        return moduleRepository.findAll();
    }
}
*/
package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ModuleService {

    @Autowired
    private final ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }
/*
    @Autowired
    private ActivityRepository activityRepository;

    public ModuleEntity addModule(ModuleEntity module, User currentUser) {
        if (!module.isAvecSortie() && module.getNbrHeurSortie() != null && module.getNbrHeurSortie() > 0) {
            throw new IllegalArgumentException("Vous ne pouvez pas définir des heures de sortie si 'AvecSortie' est false.");
        }

        ModuleEntity savedModule = moduleRepository.save(module);

        // Créer et enregistrer l'activité
        activity newActivity = new activity();
        newActivity.setDescription("Nouveau module ajouté : " + module.getIntitule());
        newActivity.setTime(LocalDateTime.now());
        newActivity.setUser(currentUser);
        newActivity.setDepartment(currentUser.getDepartement());
        activityRepository.save(newActivity);

        return savedModule;
    }
*/



    @Autowired
    private FiliereRepository filiereRepository;

    @Autowired
    private ActivityRepository activityRepository;

    public ModuleEntity addModule(ModuleEntity module, Long filiereId, User currentUser) {
        if (!module.isAvecSortie() && module.getNbrHeurSortie() != null && module.getNbrHeurSortie() > 0) {
            throw new IllegalArgumentException("Vous ne pouvez pas définir des heures de sortie si 'AvecSortie' est false.");
        }

        FiliereEntity filiere = filiereRepository.findById(filiereId)
                .orElseThrow(() -> new IllegalArgumentException("Filière non trouvée"));

        module.setFiliere(filiere);

        ModuleEntity savedModule = moduleRepository.save(module);

        // Enregistrer une activité
        activity newActivity = new activity();
        newActivity.setDescription("Nouveau module ajouté : " + module.getIntitule());
        newActivity.setTime(LocalDateTime.now());
        newActivity.setUser(currentUser);
        newActivity.setDepartment(currentUser.getDepartement());
        activityRepository.save(newActivity);

        return savedModule;
    }

    public ModuleEntity getModuleById(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé avec id " + id));
    }


    public ModuleEntity updateModule(Long id , ModuleEntity updatedModule) {
        ModuleEntity existingModule = moduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Module non trouvé avec l'id " + id));

        if (updatedModule.getIntitule() != null) existingModule.setIntitule(updatedModule.getIntitule());
        if (updatedModule.getHeuresTotales() != null) existingModule.setHeuresTotales(updatedModule.getHeuresTotales());
        if (updatedModule.getHeuresCours() != null) existingModule.setHeuresCours(updatedModule.getHeuresCours());
        if (updatedModule.getHeuresTD() != null) existingModule.setHeuresTD(updatedModule.getHeuresTD());
        if (updatedModule.getHeuresTP() != null) existingModule.setHeuresTP(updatedModule.getHeuresTP());
        if (updatedModule.getNbrHeurSortie() != null) existingModule.setNbrHeurSortie(updatedModule.getNbrHeurSortie());
        if (updatedModule.getSemestre() != null) existingModule.setSemestre(updatedModule.getSemestre());


        existingModule.setAvecSortie(updatedModule.isAvecSortie());

        return moduleRepository.save(existingModule);
    }


    public List<ModuleEntity> getAllModules() {
        return moduleRepository.findAll();
    }

    public boolean deleteModule(Long id) {
        if (moduleRepository.existsById(id)) {
            moduleRepository.deleteById(id);
            return true; // Suppression réussie
        }
        return false; // Module non trouvé
    }

    public void saveFromExcel(MultipartFile file) throws Exception {
        List<ModuleEntity> modules = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header

                ModuleEntity module = new ModuleEntity();

//                // Assume columns: code (0), title (1), filiereId (2)
//                Cell idCell = row.getCell(0);
//                Cell titleCell = row.getCell(1);
//                Cell filiereIdCell = row.getCell(2);
//
//                if (idCell != null) {
//                    module.setIdModule(idCell.getStringCellValue());
//                }
//                if (titleCell != null) {
//                    module.setTitle(titleCell.getStringCellValue());
//                }
//                if (filiereIdCell != null) {
//                    // If filiereId is numeric
//                    module.setFiliereId((long) filiereIdCell.getNumericCellValue());
//                }

                modules.add(module);
            }
        }
        moduleRepository.saveAll(modules);
    }

    // import
    public List<ModuleEntity> importModules(List<ModuleEntity> modules) {
        List<ModuleEntity> savedModules = new ArrayList<>();

        for (ModuleEntity module : modules) {
            // Validation
            if (module.getIntitule() == null || module.getIntitule().trim().isEmpty()) {
                throw new IllegalArgumentException("L'intitulé du module est obligatoire");
            }

            // Check if module already exists
            Optional<ModuleEntity> existingModule = moduleRepository
                    .findByIntitule(module.getIntitule());

            if (existingModule.isPresent()) {
                // Update existing module
                ModuleEntity existing = existingModule.get();
                existing.setSemestre(module.getSemestre());
                existing.setHeuresCours(module.getHeuresCours());
                existing.setHeuresTD(module.getHeuresTD());
                existing.setHeuresTP(module.getHeuresTP());
                existing.setAvecSortie(module.isAvecSortie());
                existing. setNbrHeurSortie(module.getNbrHeurSortie());
                existing.setHeuresTotales(module.getHeuresTotales());
                savedModules.add(moduleRepository.save(existing));
            } else {
                // Create new module
                savedModules.add(moduleRepository.save(module));
            }
        }

        return savedModules;
    }

}


