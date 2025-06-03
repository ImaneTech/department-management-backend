package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/*
@RestController
@RequestMapping("/modules")
@CrossOrigin(origins="*")
public class ModuleConroller {

@Autowired
private ModuleService moduleService;

@PostMapping
public ModuleEntity addModule(@RequestBody ModuleEntity module) {
    return moduleService .addModule(module);}

    @GetMapping
    public List<ModuleEntity> getAllModules()
    {
        return moduleService.getAllModules();
    }
}
*/

@RestController
@RequestMapping("/modules")
@CrossOrigin(origins="http://localhost:3000")
public class ModuleController {


    private final ModuleRepository moduleRepository;
    private final ModuleService moduleService;

    @Autowired
    public  ModuleController(ModuleRepository moduleRepository,ModuleService moduleService ) {
        this.moduleRepository = moduleRepository;
        this.moduleService  = moduleService;

    }


    @PostMapping
    public ResponseEntity<?> addModule(@RequestBody ModuleEntity module) {
        try {
            ModuleEntity savedModule = moduleService.addModule(module);
            return new ResponseEntity<>(savedModule, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Retourner un code d'erreur si la validation échoue
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getModuleById(@PathVariable Long idModule) {
        try {
            ModuleEntity module = moduleService.getModuleById(idModule);
            return new ResponseEntity<>(module, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping
    public List<ModuleEntity> getAllModules() {
        return moduleService.getAllModules();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteModule(@PathVariable Long idModule) {
        boolean deleted = moduleService.deleteModule(idModule);
        if (deleted) {
            return ResponseEntity.ok("Module supprimé avec succès.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Module non trouvé.");
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateModule(@PathVariable Long idModule, @RequestBody ModuleEntity updatedModule) {
        try {
            ModuleEntity module = moduleService.updateModule(idModule, updatedModule);
            return new ResponseEntity<>(module, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }


    @PostMapping("/import")
    public ResponseEntity<?> importModules(@RequestBody List<ModuleEntity> modules) {
        try {
            List<ModuleEntity> savedModules = moduleService.importModules(modules);
            return ResponseEntity.ok(savedModules);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'import: " + e.getMessage());
        }
    }

}