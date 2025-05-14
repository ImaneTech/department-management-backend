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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModuleService {

    @Autowired
    private ModuleRepository moduleRepository;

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


}


