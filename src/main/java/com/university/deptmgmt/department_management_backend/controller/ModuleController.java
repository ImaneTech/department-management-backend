package com.university.deptmgmt.department_management_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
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

/*
    @PostMapping
    public ResponseEntity<?> addModule(@RequestBody ModuleEntity module, @AuthenticationPrincipal User currentUser) {
        try {
            ModuleEntity savedModule = moduleService.addModule(module, currentUser);
            return new ResponseEntity<>(
                    Map.of("message", "Module créé avec succès", "module", savedModule),
                    HttpStatus.CREATED
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }*/

    @PostMapping
    public ResponseEntity<?> addModule(@RequestBody Map<String, Object> payload, @AuthenticationPrincipal User currentUser) {
        try {
            // Convertir les données
            ObjectMapper mapper = new ObjectMapper();
            ModuleEntity module = mapper.convertValue(payload.get("module"), ModuleEntity.class);
            Long filiereId = Long.valueOf(payload.get("filiereId").toString());

            ModuleEntity savedModule = moduleService.addModule(module, filiereId, currentUser);

            return new ResponseEntity<>(Map.of("message", "Module créé avec succès", "module", savedModule), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Erreur serveur"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getModuleById(@PathVariable("id") Long idModule){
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
    public ResponseEntity<String> deleteModule(@PathVariable("id") Long id) {
        boolean deleted = moduleService.deleteModule(id);
        if (deleted) {
            return ResponseEntity.ok("Module supprimé avec succès.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Module non trouvé.");
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateModule(@PathVariable("id") Long id, @RequestBody ModuleEntity updatedModule) {
        try {
            ModuleEntity module = moduleService.updateModule(id, updatedModule);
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