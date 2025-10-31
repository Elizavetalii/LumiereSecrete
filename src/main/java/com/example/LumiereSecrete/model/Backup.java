package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Backups")
public class Backup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BackupID")
    private Long id;

    private String createdAt;
    private String type;
    private String filePath;
    private String status;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private User user;
}
