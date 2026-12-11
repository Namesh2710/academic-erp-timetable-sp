package edu.iiitb.erp.controller;
import org.springframework.stereotype.Controller;import org.springframework.web.bind.annotation.*;
@Controller public class ErrorPageController { @GetMapping("/error-page") public String error(){return "forward:/error.html";} }
