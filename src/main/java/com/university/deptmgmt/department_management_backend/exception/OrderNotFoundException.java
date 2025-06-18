package com.university.deptmgmt.department_management_backend.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
        super("Commande non trouvée avec l'identifiant : " + id);
    }
}