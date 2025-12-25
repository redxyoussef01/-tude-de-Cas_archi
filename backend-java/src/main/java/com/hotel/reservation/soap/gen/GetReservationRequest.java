package com.hotel.reservation.soap.gen;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "getReservationRequest", namespace = "http://hotel.com/reservation/soap-gen")
@Data
public class GetReservationRequest {
    @XmlElement(namespace = "http://hotel.com/reservation/soap-gen")
    protected long id;
}
