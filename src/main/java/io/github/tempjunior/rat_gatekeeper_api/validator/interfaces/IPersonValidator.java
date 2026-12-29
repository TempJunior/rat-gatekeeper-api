package io.github.tempjunior.rat_gatekeeper_api.validator.interfaces;

import io.github.tempjunior.rat_gatekeeper_api.domain.model.Person;

public interface IPersonValidator {
    void validaEmail(String email);
    void validaAtivo(Person person);
    void validaSeTemEmbedding(Person person);
}
