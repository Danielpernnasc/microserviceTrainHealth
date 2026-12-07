package com.trainday.health_service.aplication.service;

public class TechLabCpfAlreadyExistsException  extends  RuntimeException {
    public TechLabCpfAlreadyExistsException(String cpf) {
        super("CPF already exists: " + cpf);
    }
}
