package com.simurban.simurban.controller;

import jakarta.servlet.http.HttpSession;

//untuk cek role user yang login
public class Sesi {

    //cek role user yang login
    public static boolean role(HttpSession s, String role) {
        return role.equals(s.getAttribute("role"));
    }

    //ambil id user yang login
    public static String id(HttpSession s) {
        return (String) s.getAttribute("id");
    }
}
