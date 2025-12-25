package com.hotel.reservation.soap.gen;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "getReservationResponse", namespace = "http://hotel.com/reservation/soap-gen")
@Data
public class GetReservationResponse {
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected ReservationInfo reservation;
}
