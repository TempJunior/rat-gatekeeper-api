package io.github.tempjunior.rat_gatekeeper_api.web.controller;

import io.github.tempjunior.rat_gatekeeper_api.domain.service.PersonService;
import io.github.tempjunior.rat_gatekeeper_api.web.dto.response.PersonResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/people")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService){
        this.personService = personService;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PersonResponse> register(@RequestParam("name") String name, @RequestParam("email") String email ,@RequestParam("file")MultipartFile file){
        var person = personService.register(name, email, file);

        return ResponseEntity.ok(new PersonResponse(person));
    }
}
