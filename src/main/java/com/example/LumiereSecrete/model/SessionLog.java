package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "SessionLog")
public class SessionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SessionLogID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private User user;

    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;
}
