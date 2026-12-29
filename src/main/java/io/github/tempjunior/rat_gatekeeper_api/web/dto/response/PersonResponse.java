package io.github.tempjunior.rat_gatekeeper_api.web.dto.response;

import io.github.tempjunior.rat_gatekeeper_api.domain.model.Person;

public record PersonResponse(
        Long id,
        String name,
        String email,
        boolean active
) {
    public PersonResponse(Person person){
        this(person.getId(), person.getName(), person.getEmail(), person.isActive());
    }
}
