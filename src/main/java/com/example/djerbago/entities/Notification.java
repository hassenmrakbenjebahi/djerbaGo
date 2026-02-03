package com.example.djerbago.entities;

import com.example.djerbago.entities.enumirations.NotificationType;
import com.example.djerbago.entities.users.User;
import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private NotificationType type;
    private String title;
    private String message;
    private Boolean isRead;
    private Date createdAt;
    private Date readAt;

    @ManyToOne
    private User user;
}
