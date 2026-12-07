package com.trainday.health_service.domain.models;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import com.trainday.health_service.domain.models.enums.Role;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tecLab")
public class TecLab {
    private String id;
    private String name;
    private String cpf;
    private LocalDateTime bornDate;
    private String address;
    private String email;
    private String phone;
    private Boolean active;
    private String userId;
    private Role role;
}
