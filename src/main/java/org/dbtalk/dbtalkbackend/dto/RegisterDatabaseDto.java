package org.dbtalk.dbtalkbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterDatabaseDto {

    @NotBlank(message = "Database name is required")
    private String dbName;

    @NotBlank(message = "Database type is required")
    private String dbType; // mysql, postgres

    @NotBlank(message = "Host is required")
    private String host;

    @NotNull(message = "Port is required")
    private Integer port;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    private Boolean savePassword = true; // allow user choice

    private String databaseAlias; // user-friendly name (e.g., "Production DB")
}