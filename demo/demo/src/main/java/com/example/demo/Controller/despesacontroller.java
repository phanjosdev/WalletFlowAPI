package com.example.demo.Controller;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Repository.Usuariorepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;

    @RestController 
    @RequestMapping ("/api/wflow/despesas")
    @CrossOrigin (origins = "*")
public class despesacontroller {
    
    @Autowired 
    private despesaService;
    
}
