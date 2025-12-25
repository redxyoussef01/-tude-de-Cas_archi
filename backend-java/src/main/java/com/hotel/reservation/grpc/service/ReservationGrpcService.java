package com.hotel.reservation.grpc.service;

import com.hotel.reservation.grpc.gen.*;
import com.hotel.reservation.service.HotelService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

@GrpcService
public class ReservationGrpcService extends ReservationServiceGrpc.ReservationServiceImplBase {

    @Autowired
    private HotelService hotelService;

    @Override
    public void createReservation(CreateReservationRequest request,
            StreamObserver<ReservationResponse> responseObserver) {
        com.hotel.reservation.model.Reservation entity = new com.hotel.reservation.model.Reservation();
        entity.setDateDebut(request.getDateDebut());
        entity.setDateFin(request.getDateFin());
        entity.setPreferences(request.getPreferences());

        if (request.hasClient()) {
            com.hotel.reservation.model.Client c = new com.hotel.reservation.model.Client();
            c.setNom(request.getClient().getNom());
            c.setPrenom(request.getClient().getPrenom());
            c.setEmail(request.getClient().getEmail());
            c.setTelephone(request.getClient().getTelephone());
            entity.setClient(c);
        }

        com.hotel.reservation.model.Reservation saved = hotelService.createReservation(entity);
        responseObserver.onNext(mapToResponse(saved));
        responseObserver.onCompleted();
    }

    @Override
    public void getReservation(GetReservationRequest request, StreamObserver<ReservationResponse> responseObserver) {
        com.hotel.reservation.model.Reservation res = hotelService.getReservation(request.getId());
        if (res != null) {
            responseObserver.onNext(mapToResponse(res));
            responseObserver.onCompleted();
        } else {
            responseObserver
                    .onError(io.grpc.Status.NOT_FOUND.withDescription("Reservation not found").asRuntimeException());
        }
    }

    @Override
    public void deleteReservation(DeleteReservationRequest request,
            StreamObserver<DeleteReservationResponse> responseObserver) {
        hotelService.deleteReservation(request.getId());
        responseObserver.onNext(DeleteReservationResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }

    private ReservationResponse mapToResponse(com.hotel.reservation.model.Reservation res) {
        ReservationResponse.Builder builder = ReservationResponse.newBuilder()
                .setId(res.getId())
                .setDateDebut(res.getDateDebut())
                .setDateFin(res.getDateFin());

        if (res.getPreferences() != null)
            builder.setPreferences(res.getPreferences());

        if (res.getClient() != null) {
            Client.Builder cb = Client.newBuilder()
                    .setNom(res.getClient().getNom())
                    .setPrenom(res.getClient().getPrenom())
                    .setEmail(res.getClient().getEmail());
            if (res.getClient().getId() != null)
                cb.setId(res.getClient().getId());
            if (res.getClient().getTelephone() != null)
                cb.setTelephone(res.getClient().getTelephone());
            builder.setClient(cb);
        }
        return builder.build();
    }
}
