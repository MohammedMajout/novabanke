package com.novabank.novabank.parametre.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.Audited;
import com.novabank.novabank.shared.entity.AuditableEntity;
@Entity
@Audited.Table(name = "APP_PARAMETER")
public class AppParameter extends AuditableEntity {

    @Id
    @Column(name = "PARAM_KEY", length =100, updatable = false)
    private String Key;

    @Column(name = "PARAM_VALUE" , nullable = false, length = 500)
    private String Value;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    protected AppParameter(){

    }

    public AppParameter(String key, String value, String description) {
        this.Key = key;
        this.Value = value;
        this.description = description;
    }

    public void update(String value, String description) {
        this.Value = value;
        this.description = description;
    }

    public String getKey() { return Key; }
    public String getValue() { return Value; }
    public String getDescription() { return description; }
}
