package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.dto.BilanResultDto;
import com.university.deptmgmt.department_management_backend.model.Bilan;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BilanRepository extends Repository<Bilan, Long> {

    @Query(value = """
            SELECT
                e.id_enseignent AS enseignantId,
                e.nom AS enseignantNom,
                ch.programme || '_' || f.nom  AS cle,
                SUM(ch.totale_heur_cm) AS heuresCours,
                SUM(ch.totale_heur_td) AS heuresTd,
                SUM(ch.totale_heur_tp) AS heuresTp,
                SUM(ch.totale_heur_sortie) AS heuresSortie,
                SUM(ch.total_heures) AS sousTotal
            FROM enseignant e
            LEFT JOIN charge_horaire ch ON ch.enseignant_id = e.id_enseignent
            LEFT JOIN filiere f ON ch.filiere_id = f.filiere_id
            GROUP BY
                e.id_enseignent,
                e.nom,
                ch.programme,
                ch.filiere_id,
                f.nom;
        """, nativeQuery = true)
    List<BilanResultDto> getBilanGlobal();
}
