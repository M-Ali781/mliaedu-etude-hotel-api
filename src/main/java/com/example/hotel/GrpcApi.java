package com.example.hotel;
import com.example.hotel.proto.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
@GrpcService public class GrpcApi extends HotelBookingsGrpc.HotelBookingsImplBase {
 private final Booking b; public GrpcApi(Booking b){this.b=b;}
 private BookingReply reply(Reservation r){return BookingReply.newBuilder().setReservation(BookingRequest.newBuilder().setId(r.id).setClient(r.client).setRoom(r.room).setStartDate(r.startDate).setEndDate(r.endDate).setDetails(r.details==null?"":r.details)).build();}
 private Reservation map(BookingRequest q){Reservation r=new Reservation();r.client=q.getClient();r.room=q.getRoom();r.startDate=q.getStartDate();r.endDate=q.getEndDate();r.details=q.getDetails();return r;}
 public void create(BookingRequest q,StreamObserver<BookingReply> o){o.onNext(reply(b.save(map(q))));o.onCompleted();}
 public void get(BookingId q,StreamObserver<BookingReply> o){o.onNext(reply(b.get(q.getId())));o.onCompleted();}
 public void update(BookingRequest q,StreamObserver<BookingReply> o){b.get(q.getId());Reservation r=map(q);r.id=q.getId();o.onNext(reply(b.save(r)));o.onCompleted();}
 public void delete(BookingId q,StreamObserver<EmptyReply> o){b.delete(q.getId());o.onNext(EmptyReply.getDefaultInstance());o.onCompleted();}
}
