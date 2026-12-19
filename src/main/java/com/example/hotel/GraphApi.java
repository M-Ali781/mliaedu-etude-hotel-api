package com.example.hotel;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
@Controller public class GraphApi {
 private final Booking b; public GraphApi(Booking b){this.b=b;}
 @QueryMapping public java.util.List<Reservation> reservations(){return b.all();}
 @QueryMapping public Reservation reservation(@Argument long id){return b.get(id);}
 @MutationMapping public Reservation saveReservation(@Argument ReservationInput input){
  Reservation r=new Reservation();r.id=input.id();r.client=input.client();r.room=input.room();r.startDate=input.startDate();r.endDate=input.endDate();r.details=input.details();return b.save(r);
 }
 @MutationMapping public boolean deleteReservation(@Argument long id){b.delete(id);return true;}
 public record ReservationInput(Long id,String client,String room,String startDate,String endDate,String details){}
}
