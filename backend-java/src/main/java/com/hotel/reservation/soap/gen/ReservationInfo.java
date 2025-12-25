package com.hotel.reservation.soap.gen;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "reservationInfo", namespace = "http://hotel.com/reservation/soap-gen")
@Data
public class ReservationInfo {
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected long id;

    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected ClientInfo client;

    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected String dateDebut;

    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected String dateFin;
}
