package com.trainday.health_service.domain.models;

import com.trainday.health_service.domain.models.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "LogintecLab")
public class LoginTecLab {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    private String id;
    @Indexed(unique = true)
    private String name;
    public String cpf;
    private String email;
    @Indexed(unique = true)
    private String password;
    @NotNull(message = "Role cannot be null")
    private Role role;
}
