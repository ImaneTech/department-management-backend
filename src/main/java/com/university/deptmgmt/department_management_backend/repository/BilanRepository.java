package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.dto.BilanResultDto;
import com.university.deptmgmt.department_management_backend.model.Bilan;
import com.university.deptmgmt.department_management_backend.model.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BilanRepository extends JpaRepository<Bilan, Long> {

    @Query(value = """
            SELECT
                CAST(e.id_enseignent AS BIGINT) AS enseignantId,
                e.nom AS enseignantNom,
                ch.programme || '_' || f.nom AS cle,
                CAST(COALESCE(SUM(ch.totale_heur_cm), 0) AS DOUBLE PRECISION) AS heuresCours,
                CAST(COALESCE(SUM(ch.totale_heur_td), 0) AS DOUBLE PRECISION) AS heuresTd,
                CAST(COALESCE(SUM(ch.totale_heur_tp), 0) AS DOUBLE PRECISION) AS heuresTp,
                CAST(COALESCE(SUM(ch.totale_heur_sortie), 0) AS DOUBLE PRECISION) AS heuresSortie,
                CAST(COALESCE(SUM(ch.total_heures), 0) AS DOUBLE PRECISION) AS sousTotal,
                CAST(d.id AS BIGINT) AS departementId,
                d.nom AS departementNom,
                CAST(EXTRACT(YEAR FROM ch.date_creation) AS INTEGER) AS annee
            FROM enseignant e
            LEFT JOIN charge_horaire ch ON ch.enseignant_id = e.id_enseignent
            LEFT JOIN filiere f ON ch.filiere_id = f.filiere_id
            LEFT JOIN departement d ON f.departement_id = d.id
            WHERE d.id = :departementId 
            AND EXTRACT(YEAR FROM ch.date_creation) BETWEEN :previousYear AND :currentYear
            GROUP BY
                e.id_enseignent,
                e.nom,
                ch.programme,
                ch.filiere_id,
                f.nom,
                d.id,
                d.nom,
                EXTRACT(YEAR FROM ch.date_creation);
        """, nativeQuery = true)
    List<BilanResultDto> getBilanGlobalByDepartmentAndYears(@Param("departementId") Long departementId, 
                                                           @Param("currentYear") int currentYear,
                                                           @Param("previousYear") int previousYear);
}
