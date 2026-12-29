package io.github.tempjunior.rat_gatekeeper_api.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "db_person")
@Data
@NoArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "email", unique = true, nullable = false)
    private String email;
    @Column(name = "embedding", nullable = false)
    private float[] embedding;
    @Column(name = "engine_model", nullable = false)
    private String model;
    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Person(String name, String email, float[] embedding, String model){
        this.name = name;
        this.email = email;
        this.embedding = embedding;
        this.model = model;
    }
}
