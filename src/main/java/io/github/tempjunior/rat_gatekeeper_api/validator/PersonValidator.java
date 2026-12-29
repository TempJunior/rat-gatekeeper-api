package io.github.tempjunior.rat_gatekeeper_api.validator;

import io.github.tempjunior.rat_gatekeeper_api.domain.exceptions.ApiException;
import io.github.tempjunior.rat_gatekeeper_api.domain.model.Person;
import io.github.tempjunior.rat_gatekeeper_api.repository.PersonRepository;
import io.github.tempjunior.rat_gatekeeper_api.validator.interfaces.IPersonValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class PersonValidator implements IPersonValidator {

    private final PersonRepository personRepository;

    @Override
    @Transactional
    public void validaEmail(String email) {

        if (personRepository.existsByEmail(email)){
            throw new ApiException(409, "EMAIL_JA_CADASTRADO", "O email digitado já possui cadastro.");
        }
    }

    @Override
    public void validaAtivo(Person person) {
        if (!person.isActive()){
            throw new ApiException(401, "USUARIO_INATIVO", "Esse usuario nao pode ser autorizado pois esta desativado.");
        }
    }

    @Override
    public void validaSeTemEmbedding(Person person) {
        if (person.getEmbedding() == null){
            throw new ApiException(401, "USUARIO_SEM_EMBEDDING", "Não é possivel contiuar, pois o usuario não tem o Hash facial valido cadastrado.");
        }
    }
}
