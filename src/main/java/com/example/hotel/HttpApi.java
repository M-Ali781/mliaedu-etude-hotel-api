package com.example.hotel;
import org.springframework.web.bind.annotation.*;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
@RestController @RequestMapping("/api/reservations")
public class HttpApi {
 private final Booking b; public HttpApi(Booking b){this.b=b;}
 @GetMapping public java.util.List<Reservation> all(){return b.all();}
 @GetMapping("/{id}") public Reservation get(@PathVariable long id){return b.get(id);}
 @PostMapping public Reservation create(@RequestBody Reservation r){r.id=null;return b.save(r);}
 @PutMapping("/{id}") public Reservation update(@PathVariable long id,@RequestBody Reservation r){b.get(id);r.id=id;return b.save(r);}
 @DeleteMapping("/{id}") public void delete(@PathVariable long id){b.delete(id);}
}
