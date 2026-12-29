package io.github.tempjunior.rat_gatekeeper_api.web.controller;

import io.github.tempjunior.rat_gatekeeper_api.domain.model.AccessResult;
import io.github.tempjunior.rat_gatekeeper_api.domain.service.AccessService;
import org.apache.coyote.Response;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/access")
public class AccessController {

    private final AccessService accessService;

    public AccessController(AccessService accessService){
        this.accessService = accessService;
    }

    @PostMapping(value = "/check", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AccessResult> check(@RequestParam("email") String email, @RequestParam("file")MultipartFile file){
        var result = accessService.check(email, file);
        return ResponseEntity.ok(result);
    }
}
