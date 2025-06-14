package com.university.deptmgmt.department_management_backend.init;

import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DepartementInitializer implements CommandLineRunner {

    @Autowired
    private DepartementRepository departementRepository;

    @Override
    public void run(String... args) throws Exception {
        if (departementRepository.count() == 0) {

            List<Departement> departements = List.of(
                    new Departement(1L, "Physique"),
                    new Departement(2L, "informatique"),
                    new Departement(3L, "Mathématiques"),
                    new Departement(4L, "Langue et Communication"),
                    new Departement(5L, "Mécanique"),
                    new Departement(6L, "Sciences de la Vie"),
                    new Departement(7L, "Chimie et Environnement"),
                    new Departement(8L, "Électrique"),
                    new Departement(9L, "Science de la Terre")
            );

            departementRepository.saveAll(departements);
            System.out.println("Départements insérés avec succès.");
        }
    }
}
