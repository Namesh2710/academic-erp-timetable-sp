package edu.iiitb.erp.security;

import java.io.Serializable;

public record ErpPrincipal(String role, String name, String email, String detail, Integer studentId) implements Serializable {}
