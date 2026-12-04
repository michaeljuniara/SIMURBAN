package com.simurban.simurban.model.orang;

import jakarta.persistence.*;

@Entity 
@Table (name = "admin")
public class Admin {
    @Id
    private String id_admin;

    @Column(length = 255, nullable = false)
    private String nama;

    @Column(length = 255, nullable = false)
    private String email;

    @Column(length = 255, nullable = false)
    private String password;

    @Column(length = 15, nullable = false)
    private String no_telepon;

    public String getId_admin() {
        return id_admin;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setNama(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setNama'");
    }

    public void setId_admin(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setId_admin'");
    }

    public void setEmail(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setEmail'");
    }

    public void setNo_telepon(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setNo_telepon'");
    }    
}
