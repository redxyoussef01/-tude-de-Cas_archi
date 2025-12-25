package com.hotel.reservation.service;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.repository.ClientRepository;
import com.hotel.reservation.repository.ReservationRepository;
import com.hotel.reservation.repository.ChambreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HotelService {

    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ChambreRepository chambreRepository;

    @Transactional
    public Reservation createReservation(Reservation reservation) {
        if (reservation.getClient() != null) {
            // Save client if it doesn't have an ID
            if (reservation.getClient().getId() == null) {
                reservation.setClient(clientRepository.save(reservation.getClient()));
            }
        }

        if (reservation.getChambre() != null && reservation.getChambre().getId() == null) {
            reservation.setChambre(chambreRepository.save(reservation.getChambre()));
        }

        return reservationRepository.save(reservation);
    }

    public Reservation getReservation(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Transactional
    public Reservation updateReservation(Long id, Reservation newDetails) {
        return reservationRepository.findById(id).map(res -> {
            res.setDateDebut(newDetails.getDateDebut());
            res.setDateFin(newDetails.getDateFin());
            res.setPreferences(newDetails.getPreferences());
            // Also update client if needed, logic simplified here
            return reservationRepository.save(res);
        }).orElse(null);
    }

    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
}
