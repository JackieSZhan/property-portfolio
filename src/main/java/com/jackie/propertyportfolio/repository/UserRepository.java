package com.jackie.propertyportfolio.repository;

import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    @Query("""
    SELECT u FROM User u
    WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
       OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<User> searchByKeyword(
            @Param("keyword") String keyword
    );

    List<User> findByRole(String role);

    List<User> findByActive(Boolean active);
}
