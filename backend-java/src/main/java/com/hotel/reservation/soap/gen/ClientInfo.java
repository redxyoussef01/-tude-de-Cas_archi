package com.hotel.reservation.soap.gen;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "clientInfo", namespace = "http://hotel.com/reservation/soap-gen")
@Data
public class ClientInfo {
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected String nom;
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected String prenom;
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected String email;
}
