package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.User;

public class JugadorDTO {

    private String username;
    private String surname;
    private String age;
    private int partidosJugados;
    private String email;

    public JugadorDTO(User usuario, int partidosJugados) {
        this.username = usuario.getUsername();
        this.email = usuario.getEmail();
        this.surname = usuario.getSurname();
        this.age = usuario.getAge();
        this.partidosJugados = partidosJugados;
    }

    // Getters y Setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public int getPartidosJugados() {
        return partidosJugados;
    }

    public void setPartidosJugados(int partidosJugados) {
        this.partidosJugados = partidosJugados;
    }

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}
}


