package com.clubmanagement.model;

import com.clubmanagement.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Abstract base class for all users in the system.
 *
 * Demonstrates:
 * - Abstract Classes (cannot be instantiated directly)
 * - Inheritance (Student, Faculty, ClubHead, FacultyHead extend this)
 * - JPA Single Table Inheritance (all user types in one 'users' table)
 *
 * Concrete subclasses must provide role-specific fields.
 */
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "user_type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Student.class, name = "STUDENT"),
        @JsonSubTypes.Type(value = Faculty.class, name = "FACULTY"),
        @JsonSubTypes.Type(value = ClubHead.class, name = "CLUB_HEAD"),
        @JsonSubTypes.Type(value = FacultyHead.class, name = "FACULTY_HEAD")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * Simulated login action.
     * In a real system, this would integrate with Spring Security.
     *
     * @return a login confirmation message
     */
    public String login() {
        return "User " + name + " (" + role + ") logged in successfully.";
    }

    /**
     * Simulated logout action.
     *
     * @return a logout confirmation message
     */
    public String logout() {
        return "User " + name + " (" + role + ") logged out successfully.";
    }
}
