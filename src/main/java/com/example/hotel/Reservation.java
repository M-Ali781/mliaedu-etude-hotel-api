package com.example.hotel;
import jakarta.persistence.*;
@Entity public class Reservation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String client; public String room; public String startDate; public String endDate; @Lob public String details;
 public Reservation(){}
}
