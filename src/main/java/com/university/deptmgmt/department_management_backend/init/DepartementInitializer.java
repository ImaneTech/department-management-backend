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
                    new Departement("Physique"),
                    new Departement("Informatique"),
                    new Departement("Mathématiques"),
                    new Departement("Langue et Communication"),
                    new Departement("Mécanique"),
                    new Departement("Sciences de la Vie"),
                    new Departement("Chimie et Environnement"),
                    new Departement("Électrique"),
                    new Departement("Science de la Terre")
            );

            departementRepository.saveAll(departements);
            System.out.println("Départements insérés avec succès.");
        }
    }
}

