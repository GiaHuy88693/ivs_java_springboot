package com.example.demo.model;
 
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import java.time.LocalDateTime;
 
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupPermission {
    private Long id;
    private Long groupId;
    private Long permissionId;
    private AccessLevel accessLevel;
    private LocalDateTime createdAt;
 
    public enum AccessLevel {
        VIEW, EDIT
    }
}
 