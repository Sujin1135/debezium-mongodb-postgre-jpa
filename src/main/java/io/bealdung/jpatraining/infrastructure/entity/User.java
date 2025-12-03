package io.bealdung.jpatraining.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@NoArgsConstructor
@Getter
@Setter
public class User {

    public User(String email, String name, String password, String provider) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.provider = provider;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.modifiedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.modifiedAt = LocalDateTime.now();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, name = "email")
    private String email;
    
    @Column(nullable = false, name = "name")
    private String name;
    
    @Column(nullable = false, name = "password")
    private String password;
    
    @Column(nullable = false, name = "provider")
    private String provider;
    
    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(nullable = false, name = "modified_at")
    private LocalDateTime modifiedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
