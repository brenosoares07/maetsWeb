package com.mycompany.maets.modelo.entidade;

public class Usuario {
    private Integer id;
    private String nomeusuario;
    private String senhahash;
    private String email;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNomeusuario() { return nomeusuario; }
    public void setNomeusuario(String nomeusuario) { this.nomeusuario = nomeusuario; }
    public String getSenhahash() { return senhahash; }
    public void setSenhahash(String senhahash) { this.senhahash = senhahash; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
