package com.example.hotel;
import org.springframework.ws.server.endpoint.annotation.*;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
@Endpoint public class SoapApi {
 private static final String NS="http://example.com/hotel";
 private final Booking b; public SoapApi(Booking b){this.b=b;}
 private String field(Element e,String n){NodeList l=e.getElementsByTagNameNS(NS,n);return l.getLength()==0?"":l.item(0).getTextContent();}
 private Reservation map(Element e){Reservation r=new Reservation();r.client=field(e,"client");r.room=field(e,"room");r.startDate=field(e,"startDate");r.endDate=field(e,"endDate");r.details=field(e,"details");return r;}
 private Element response(String name,String value) throws Exception {Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();Element e=d.createElementNS(NS,name);d.appendChild(e);e.setTextContent(value);return e;}
 @PayloadRoot(namespace=NS,localPart="createRequest") @ResponsePayload public Element create(@RequestPayload Element e)throws Exception{return response("createResponse",b.save(map(e)).id.toString());}
 @PayloadRoot(namespace=NS,localPart="getRequest") @ResponsePayload public Element get(@RequestPayload Element e)throws Exception{
  Reservation r=b.get(Long.parseLong(e.getTextContent()));Element x=response("getResponse","");
  for(String n:new String[]{"client","room","startDate","endDate","details"}){Element c=x.getOwnerDocument().createElementNS(NS,n);try{c.setTextContent(String.valueOf(Reservation.class.getField(n).get(r)));}catch(Exception ex){throw new IllegalStateException(ex);}x.appendChild(c);}return x;
 }
 @PayloadRoot(namespace=NS,localPart="updateRequest") @ResponsePayload public Element update(@RequestPayload Element e)throws Exception{long id=Long.parseLong(field(e,"id"));b.get(id);Reservation r=map(e);r.id=id;return response("updateResponse",b.save(r).id.toString());}
 @PayloadRoot(namespace=NS,localPart="deleteRequest") @ResponsePayload public Element delete(@RequestPayload Element e)throws Exception{b.delete(Long.parseLong(e.getTextContent()));return response("deleteResponse","true");}
}
