package com.example.picpaysimplificado.dtos;

import com.example.picpaysimplificado.domain.user.UserType;

import java.math.BigDecimal;

public record UserDTO(String firstname, String lastname, String document, BigDecimal balance, String email,  String password, UserType Usertype ) {

}
