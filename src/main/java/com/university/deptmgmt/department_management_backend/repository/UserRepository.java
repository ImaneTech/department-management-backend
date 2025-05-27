    package com.university.deptmgmt.department_management_backend.repository;

    import com.university.deptmgmt.department_management_backend.model.User;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Modifying;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.Optional;

    @Repository
    public interface UserRepository extends JpaRepository<User, Long> {

        Optional<User> findByEmail(String email);
        @Transactional
        @Modifying
        @Query("UPDATE User u SET u.password = :password WHERE u.id = :userId")
        void updatePassword(@Param("userId") Long userId, @Param("password") String password);
    }

