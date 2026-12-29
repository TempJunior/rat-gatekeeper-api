package io.github.tempjunior.rat_gatekeeper_api.domain.service;

import io.github.tempjunior.rat_gatekeeper_api.client.feign_client.FaceEngineClient;
import io.github.tempjunior.rat_gatekeeper_api.client.representation.response.EmbeddingResponse;
import io.github.tempjunior.rat_gatekeeper_api.domain.model.AccessResult;
import io.github.tempjunior.rat_gatekeeper_api.domain.model.Person;
import io.github.tempjunior.rat_gatekeeper_api.repository.PersonRepository;
import io.github.tempjunior.rat_gatekeeper_api.validator.interfaces.IPersonValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
@RequiredArgsConstructor
public class PersonService {

    private final IPersonValidator validator;
    private final PersonRepository repository;
    private final FaceEngineClient faceEngineClient;

    @Transactional
    public Person register(String name, String email, MultipartFile file){
        String normalizedEmail = email.trim().toLowerCase();

        validator.validaEmail(normalizedEmail);

        EmbeddingResponse face = faceEngineClient.createEmbedding(file).getBody();
        return repository.save(new Person(name.trim(), normalizedEmail, face.embedding(), face.model()));
    }

}
