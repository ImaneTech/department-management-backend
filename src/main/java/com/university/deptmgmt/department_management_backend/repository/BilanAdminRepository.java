package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.dto.BilanAdminDto;
import com.university.deptmgmt.department_management_backend.model.BilanAdmin;
import com.university.deptmgmt.department_management_backend.model.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BilanAdminRepository extends JpaRepository<BilanAdmin, Long> {

    @Query(value = """
            	SELECT
                     e.nom AS nomEnseignant,
                     ch.semester AS semestre,
                     CONCAT(ch.programme, '-', f.nom) AS programmeFiliere,
                     SUM(COALESCE(ch.total_heures, 0)) AS totalHeures
            
                 FROM charge_horaire ch
                 LEFT JOIN filiere f ON ch.filiere_id = f.filiere_id
                 LEFT JOIN enseignant e ON ch.enseignant_id = e.id_enseignent
            
                 GROUP BY e.nom, ch.semester, ch.programme, f.nom
                 ORDER BY e.nom, ch.programme, ch.semester;
            
            
        """, nativeQuery = true)

    List<BilanAdminDto> getBilanAdmin();

    @Query(value = """
    SELECT
        ch.semester AS semestre,
        SUM(COALESCE(ch.total_heures, 0)) AS totalHeures,
        COUNT(DISTINCT ch.enseignant_id) AS nombreEnseignants
    FROM charge_horaire ch
    GROUP BY ch.semester
    ORDER BY ch.semester
""", nativeQuery = true)
    List<Object[]> getSemesterSummary();

    @Query(value = """
            SELECT
                e.nom AS nomEnseignant,
                ch.semester AS semestre,
                CONCAT(ch.programme, '-', f.nom) AS programmeFiliere,
                SUM(COALESCE(ch.total_heures, 0)) AS totalHeures,
                d AS departement,
                EXTRACT(YEAR FROM ch.date_creation) AS annee
            FROM charge_horaire ch
            LEFT JOIN filiere f ON ch.filiere_id = f.filiere_id
            LEFT JOIN enseignant e ON ch.enseignant_id = e.id_enseignent
            LEFT JOIN departement d ON f.departement_id = d.id
            WHERE d = :departement 
            AND EXTRACT(YEAR FROM ch.date_creation) BETWEEN :previousYear AND :currentYear
            GROUP BY e.nom, ch.semester, ch.programme, f.nom, d, EXTRACT(YEAR FROM ch.date_creation)
            ORDER BY e.nom, ch.programme, ch.semester;
        """, nativeQuery = true)
    List<BilanAdminDto> getBilanAdminByDepartmentAndYears(@Param("departement") Departement departement, 
                                                         @Param("currentYear") int currentYear,
                                                         @Param("previousYear") int previousYear);

    @Query(value = """
            SELECT
                e.nom AS nomEnseignant,
                ch.semestre AS semestre,
                ch.programme AS programmeFiliere,
                CAST(COALESCE(SUM(ch.total_heures), 0) AS DOUBLE PRECISION) AS totalHeures,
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
                e.nom,
                ch.semestre,
                ch.programme,
                d.id,
                d.nom,
                EXTRACT(YEAR FROM ch.date_creation)
            ORDER BY
                e.nom,
                ch.semestre,
                ch.programme;
        """, nativeQuery = true)
    List<BilanAdminDto> getBilanAdminByDepartmentAndYears(@Param("departementId") Long departementId,
                                                         @Param("currentYear") int currentYear,
                                                         @Param("previousYear") int previousYear);
}
