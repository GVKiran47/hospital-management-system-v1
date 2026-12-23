package com.project.hospitalmanagementsystem.entity;

import com.project.hospitalmanagementsystem.entity.type.PermissionType;
import com.project.hospitalmanagementsystem.entity.type.RoleType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "app_user", indexes = {
        @Index(name = "idx_provider_id", columnList = "providerId")
})
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String providerId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Set<RoleType> roles = new HashSet<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        for (RoleType role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
            for (PermissionType permission : permissionsFor(role)) {
                authorities.add(new SimpleGrantedAuthority(permission.getPermission()));
            }
        }
        return authorities;
    }

    private static Set<PermissionType> permissionsFor(RoleType role) {
        return switch (role) {
            case ADMIN -> Set.of(
                    PermissionType.PATIENT_READ,
                    PermissionType.PATIENT_WRITE,
                    PermissionType.APPOINTMENT_READ,
                    PermissionType.APPOINTMENT_WRITE,
                    PermissionType.APPOINTMENT_DELETE,
                    PermissionType.USER_MANAGE,
                    PermissionType.REPORT_VIEW
            );
            case DOCTOR -> Set.of(
                    PermissionType.PATIENT_READ,
                    PermissionType.APPOINTMENT_READ,
                    PermissionType.APPOINTMENT_WRITE,
                    PermissionType.APPOINTMENT_DELETE,
                    PermissionType.REPORT_VIEW
            );
            case PATIENT -> Set.of(
                    PermissionType.PATIENT_READ,
                    PermissionType.APPOINTMENT_READ
            );
        };
    }
}
