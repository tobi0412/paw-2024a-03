package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public class User implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_user_seq")
    @Column(name = "id_user", nullable = false)
    @SequenceGenerator(sequenceName = "users_id_user_seq", name = "users_id_user_seq", allocationSize = 1)
    private int id;

    @Column(name = "first_name", nullable = false, length = 255)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 255)
    private String lastName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 32)
    private String phoneNumber;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "is_chef", nullable = false)
    private boolean isChef;

    @Column(name="language", nullable = false)
    private  String language;

    public User() {
        // Just for Hibernate
    }

    public User(String firstName, String lastName, String email, String phoneNumber, String password, boolean isChef, String language) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.isChef = isChef;
        this.language = language;
    }

    public User(String firstName, String lastName, String email, String phoneNumber, String password, boolean isChef) {
        this(firstName, lastName, email, phoneNumber, password, isChef, "es");
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isIsChef() {
        return isChef;
    }

    public void setChef(boolean chef) {
        isChef = chef;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getLanguage() {return language;}

    public static class Builder {
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private String password;
        private boolean isChef;
        private int userId;

        public Builder(String email, String firstName, String lastName, String password, String phoneNumber,
                boolean isChef) {
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.password = password;
            this.phoneNumber = phoneNumber;
            this.isChef = isChef;
        }

        public Builder userId(int userId) {
            this.userId = userId;
            return this;
        }

        public User build() {
            User user = new User(firstName, lastName, email, phoneNumber, password, isChef);
            user.setId(userId);
            return user;
        }
    }
}
