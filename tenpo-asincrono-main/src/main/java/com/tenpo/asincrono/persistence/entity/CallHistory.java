package com.tenpo.asincrono.persistence.entity;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("call_history")
@Data
public class CallHistory {
    @Id
    private Long id;
    private LocalDateTime timestamp;
    private String endpoint;
    @Column("parameters")
    private String parameters;
    @Column("response")
    private String response;
    private boolean error;
}

