package com.bank.customer.domain;
import jakarta.persistence.*;
@Entity @Table(name="persona") @Inheritance(strategy=InheritanceType.JOINED)
public class Persona {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String nombre; @Column(nullable=false) private String genero; @Column(nullable=false) private Integer edad;
 @Column(nullable=false,unique=true) private String identificacion; @Column(nullable=false) private String direccion; @Column(nullable=false) private String telefono;
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;} public String getGenero(){return genero;} public void setGenero(String v){genero=v;} public Integer getEdad(){return edad;} public void setEdad(Integer v){edad=v;} public String getIdentificacion(){return identificacion;} public void setIdentificacion(String v){identificacion=v;} public String getDireccion(){return direccion;} public void setDireccion(String v){direccion=v;} public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;}
}
