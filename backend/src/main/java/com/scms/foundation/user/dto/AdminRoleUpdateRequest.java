package com.scms.foundation.user.dto;

import com.scms.foundation.user.domain.UserRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminRoleUpdateRequest {

    @NotNull(message = "Role is required")
    private UserRole role;
}
