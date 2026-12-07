package com.simurban.simurban.controller;

import jakarta.servlet.http.HttpSession;

public class Sesi {
    public static boolean role(HttpSession s, String role) {
        return role.equals(s.getAttribute("role"));
    }

    public static String id(HttpSession s) {
        return (String) s.getAttribute("id");
    }

    public static String email(HttpSession s) {
        return (String) s.getAttribute("email");
    }
}