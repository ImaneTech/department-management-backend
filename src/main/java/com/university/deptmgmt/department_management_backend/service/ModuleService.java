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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ModuleService {
    private static final Logger logger = LoggerFactory.getLogger(ModuleService.class);
    private final ModuleRepository moduleRepository;

    @Autowired
    private FiliereRepository filiereRepository;

    @Autowired
    private ActivityRepository activityRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    @Transactional
    public ModuleEntity addModule(ModuleEntity module, User user) {
        logger.info("Adding new module: {} for user: {}", module.getIntitule(), user.getEmail());
        module.setUser(user);
        return moduleRepository.save(module);
    }

    public List<ModuleEntity> getAllModules(User user) {
        logger.info("Getting all modules for user: {}", user.getEmail());
        return moduleRepository.findByUser(user);
    }

    public ModuleEntity getModuleById(Long id, User user) {
        logger.info("Getting module with id: {} for user: {}", id, user.getEmail());
        return moduleRepository.findById(id)
                .filter(module -> module.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Module not found or access denied"));
    }

    @Transactional
    public ModuleEntity updateModule(Long id, ModuleEntity moduleDetails, User user) {
        logger.info("Updating module with id: {} for user: {}", id, user.getEmail());
        ModuleEntity module = getModuleById(id, user);
        module.setIntitule(moduleDetails.getIntitule());
        module.setCode(moduleDetails.getCode());
        module.setDescription(moduleDetails.getDescription());
        module.setHeuresCours(moduleDetails.getHeuresCours());
        module.setHeuresTD(moduleDetails.getHeuresTD());
        module.setHeuresTP(moduleDetails.getHeuresTP());
        module.setNbrHeurSortie(moduleDetails.getNbrHeurSortie());
        module.setAvecSortie(moduleDetails.isAvecSortie());
        module.setFiliere(moduleDetails.getFiliere());
        return moduleRepository.save(module);
    }

    @Transactional
    public void deleteModule(Long id, User user) {
        logger.info("Deleting module with id: {} for user: {}", id, user.getEmail());
        ModuleEntity module = getModuleById(id, user);
        moduleRepository.delete(module);
    }

    public void saveFromExcel(MultipartFile file) throws Exception {
        List<ModuleEntity> modules = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header

                ModuleEntity module = new ModuleEntity();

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


