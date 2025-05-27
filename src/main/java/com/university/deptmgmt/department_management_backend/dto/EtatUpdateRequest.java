
package com.university.deptmgmt.department_management_backend.dto;

import com.university.deptmgmt.department_management_backend.model.etat;

public class EtatUpdateRequest {
    private etat etat;

    public etat getEtat() {
        return etat;
    }

    public void setEtat(etat etat) {
        this.etat = etat;
    }
}
