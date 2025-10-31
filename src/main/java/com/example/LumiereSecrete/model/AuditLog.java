package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "AuditLog")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AuditLogID")
    private Long id;

    private String tableName;
    private String operation;
    private LocalDateTime datetime;
    private String oldValue;
    private String newValue;
    private String field;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private User user;
}
