package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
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
public class ModuleConroller {

    @Autowired
    private ModuleService moduleService;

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

    @GetMapping
    public List<ModuleEntity> getAllModules() {
        return moduleService.getAllModules();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteModule(@PathVariable Long id) {
        boolean deleted = moduleService.deleteModule(id);
        if (deleted) {
            return ResponseEntity.ok("Module supprimé avec succès.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Module non trouvé.");
        }
    }

/*
    @PutMapping("/{id}")
    public ResponseEntity<?> updateModule(@PathVariable Long id, @RequestBody ModuleEntity updatedModule) {
        try {
            ModuleEntity module = moduleService.updateModule(id, updatedModule);
            return new ResponseEntity<>(module, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }*/


}