package com.bank.customer.domain;
import jakarta.persistence.*;
@Entity @Table(name="cliente") @PrimaryKeyJoinColumn(name="id")
public class Cliente extends Persona {
 @Column(name="cliente_id",nullable=false,unique=true) private String clienteId; @Column(nullable=false) private String contrasena; @Column(nullable=false) private Boolean estado;
 public String getClienteId(){return clienteId;} public void setClienteId(String v){clienteId=v;} public String getContrasena(){return contrasena;} public void setContrasena(String v){contrasena=v;} public Boolean getEstado(){return estado;} public void setEstado(Boolean v){estado=v;}
}
