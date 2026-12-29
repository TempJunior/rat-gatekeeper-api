package io.github.tempjunior.rat_gatekeeper_api.domain.service;

import io.github.tempjunior.rat_gatekeeper_api.client.feign_client.FaceEngineClient;
import io.github.tempjunior.rat_gatekeeper_api.client.representation.response.VerifyResponse;
import io.github.tempjunior.rat_gatekeeper_api.domain.exceptions.ApiException;
import io.github.tempjunior.rat_gatekeeper_api.domain.model.AccessResult;
import io.github.tempjunior.rat_gatekeeper_api.repository.PersonRepository;
import io.github.tempjunior.rat_gatekeeper_api.validator.interfaces.IPersonValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Array;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final PersonRepository personRepository;
    private final IPersonValidator validator;
    private final FaceEngineClient engineClient;

    public AccessResult check(String email, MultipartFile file){
        var normalized = email.trim().toLowerCase();
        var person = personRepository.findByEmail(normalized)
                .orElseThrow(() -> new ApiException(404, "USUARIO_NOT_FOUND", "Não foi encontrado o usuario com o email informado."));
        validator.validaAtivo(person);
        validator.validaSeTemEmbedding(person);

        var embedding = Arrays.toString(person.getEmbedding());

        VerifyResponse result = engineClient.verify(file, embedding, person.getModel()).getBody();

        return result.match() ? new AccessResult(true, "ROSTO_CONFERE") : new AccessResult(false, "ROSTO_NAO_CONFERE");
    }
}
