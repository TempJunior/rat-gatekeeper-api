package io.github.tempjunior.rat_gatekeeper_api.repository;

import io.github.tempjunior.rat_gatekeeper_api.domain.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {
    boolean existsByEmail(String email);
    Optional<Person> findByEmail(String email);
}
