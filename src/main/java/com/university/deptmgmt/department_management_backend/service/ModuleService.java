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

import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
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

    public ModuleEntity addModule(ModuleEntity module) {
        if (!module.isAvecSortie() && module.getNbrHeurSortie() != null && module.getNbrHeurSortie() > 0) {
            throw new IllegalArgumentException("Vous ne pouvez pas définir des heures de sortie si 'AvecSortie' est false.");
        }

        return moduleRepository.save(module);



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

    public Optional<ModuleEntity> getModuleById(Long id) {
        return moduleRepository.findById(id);
    }

}


