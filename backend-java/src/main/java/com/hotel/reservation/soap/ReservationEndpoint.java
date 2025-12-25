package com.hotel.reservation.soap;

import com.hotel.reservation.model.Client;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.soap.gen.*;
import com.hotel.reservation.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class ReservationEndpoint {

    private static final String NAMESPACE_URI = "http://hotel.com/reservation/soap-gen";

    @Autowired
    private HotelService hotelService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getReservationRequest")
    @ResponsePayload
    public GetReservationResponse getReservation(@RequestPayload GetReservationRequest request) {
        GetReservationResponse response = new GetReservationResponse();
        Reservation res = hotelService.getReservation(request.getId());

        if (res != null) {
            response.setReservation(mapToInfo(res));
        }
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "createReservationRequest")
    @ResponsePayload
    public CreateReservationResponse createReservation(@RequestPayload CreateReservationRequest request) {
        Reservation res = new Reservation();
        res.setDateDebut(request.getDateDebut());
        res.setDateFin(request.getDateFin());
        if (request.getClient() != null) {
            Client c = new Client();
            c.setNom(request.getClient().getNom());
            c.setPrenom(request.getClient().getPrenom());
            c.setEmail(request.getClient().getEmail());
            res.setClient(c);
        }

        Reservation saved = hotelService.createReservation(res);

        CreateReservationResponse response = new CreateReservationResponse();
        response.setReservation(mapToInfo(saved));
        return response;
    }

    private ReservationInfo mapToInfo(Reservation res) {
        ReservationInfo info = new ReservationInfo();
        info.setId(res.getId());
        info.setDateDebut(res.getDateDebut());
        info.setDateFin(res.getDateFin());
        if (res.getClient() != null) {
            ClientInfo c = new ClientInfo();
            c.setNom(res.getClient().getNom());
            c.setPrenom(res.getClient().getPrenom());
            c.setEmail(res.getClient().getEmail());
            info.setClient(c);
        }
        return info;
    }
}
