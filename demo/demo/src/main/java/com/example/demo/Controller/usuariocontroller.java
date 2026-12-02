package com.example.demo.Controller;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Repository.Usuariorepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;

    @RestController 
    @RequestMapping 
    @CrossOrigin (origins = "*")
public class usuariocontroller {
    
    @Autowired 
    private Usuariorepository usuariorepository;
    
}
