package org.dbtalk.dbtalkbackend.dto;

import lombok.Data;

@Data
public class LoginCred {
    private String identifier;
    private String secret;
}
