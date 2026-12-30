
package com.taskflow.userservice.entity;

import com.taskflow.userservice.entity.AccountStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_users_user_email",
                            columnNames = "user_email"
                    )
                }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "user_email", nullable = false, length = 255)
    private String userEmail;

    @Column(name = "user_password_hash", nullable = false)
    private String userPasswordHash;

    @Column(name = "user_first_name", nullable = false, length = 100)
    private String userFirstName;

    @Column(name = "user_last_name", nullable = false, length = 100)
    private String userLastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_account_status", nullable = false, length = 30)
    private AccountStatus userAccountStatus;

    @Column(name = "user_created_at", nullable = false, updatable = false)
    private LocalDateTime userCreatedAt;

    @Column(name = "user_updated_at", nullable = false)
    private LocalDateTime userUpdatedAt;

    @PrePersist
    protected void onCreate()
    {
        LocalDateTime currentTime = LocalDateTime.now();

        userCreatedAt = currentTime;
        userUpdatedAt = currentTime;

        if (userAccountStatus == null)
        {
            userAccountStatus = AccountStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate()
    {
        userUpdatedAt = LocalDateTime.now();
    }
}
