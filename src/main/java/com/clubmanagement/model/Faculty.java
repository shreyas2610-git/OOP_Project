package com.clubmanagement.model;

import com.clubmanagement.enums.Role;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a faculty member in the system.
 * Extends the abstract {@link User} class (Inheritance).
 */
@Entity
@DiscriminatorValue("FACULTY")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Faculty extends User {

    @Column(name = "faculty_department")
    private String department;

    @Column(name = "designation")
    private String designation;

    public Faculty(String name, String email, String phone,
                   String department, String designation) {
        super(null, name, email, phone, Role.STUDENT); // Generic faculty — role set contextually
        this.department = department;
        this.designation = designation;
    }
}
