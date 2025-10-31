package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "UserSettings")
public class UserSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserSettingID")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "Theme")
    private ThemeEnum theme;

    @Column(name = "DateFormat")
    private String dateFormat;

    @Column(name = "PageSize")
    private Integer pageSize;

    @Column(name = "SavedFilters")
    private String savedFilters;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private User user;
}
