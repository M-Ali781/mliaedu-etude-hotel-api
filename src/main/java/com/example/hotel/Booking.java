package com.example.hotel;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
@Service public class Booking {
 private final Reservations repo; public Booking(Reservations r){repo=r;}
 public Reservation get(long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 public java.util.List<Reservation> all(){return repo.findAll();}
 @Transactional public Reservation save(Reservation r){
  if(r.client==null || r.room==null || r.startDate==null || r.endDate==null || !LocalDate.parse(r.endDate).isAfter(LocalDate.parse(r.startDate)))
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  return repo.save(r);
 }
 public void delete(long id){repo.delete(get(id));}
}
