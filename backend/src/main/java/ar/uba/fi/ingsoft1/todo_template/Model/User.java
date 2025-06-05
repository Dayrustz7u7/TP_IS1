package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Entity(name = "users")
public class User implements UserDetails, UserCredentials {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String age;

    @Column(nullable = false)
    private String genre;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String picture;

    @Column(nullable = false)
    private boolean verified =false;

    @ManyToMany(mappedBy = "miembros")
    private Set<Equipo> equipos;

    public User() {}

    public User(String username, String password, String surname, String email, String age, String genre,String zone, String picture) {
        this.username = username;
        this.password = password;
        this.role = "USER";
        this.surname = surname;
        this.email = email;
        this.age = age;
        this.genre = genre;
        this.picture = picture;
        this.picture = "https://i.postimg.cc/yd3WxQSW/images.jpg"; //para pruebas
        this.verified = true; //para pruebas
        this.email = "mitesting343@gmail.com"; //para pruebas
        this.zone = zone;
    }

    public String username() {
        return this.username;
    }

    @Override
    public String password() {
        return this.password;
    }


    public String email() {
        return this.email;
    }

    public String getSurname() {
        return this.surname;
    }

    public String getGenre() {
        return this.genre;
    }

    public String getAge() {
        return this.age;
    }

    public String getPicture() {
        return picture;
    }
    public String getZone() {
        return this.zone;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    public String getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    public void setVerified(boolean b) {
        this.verified = b;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    public boolean isVerified() {
        return this.verified;
    }

    public void setEquipos(Set<Equipo> equipos) {
        this.equipos = equipos;
    }

    public Set<Equipo> getEquipos() {return this.equipos;}

    public Long getId() {return this.id;}
}