package com.lab6.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name="roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToMany(mappedBy = "roles")
    private Set<User> users = new HashSet<>();

    public Role() {}
    public Role(String name) {
        this.name = name;
    }

    public Set<User> getUsers() {
        return users;
    }
}
