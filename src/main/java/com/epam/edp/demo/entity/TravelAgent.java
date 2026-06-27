package com.epam.edp.demo.entity;

import com.epam.edp.demo.entity.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "travel_agents")
public class TravelAgent {
    @Id
    private String id;
    private String name;
    private String email;
    private String phone;
    private String messenger;
    
    // New fields for admin dashboard
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.ACTIVE;
    private Instant lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;
}
