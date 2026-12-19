package com.example.hotel;
import org.springframework.context.annotation.*;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.core.io.ClassPathResource;
@EnableWs @Configuration public class SoapConfig extends WsConfigurerAdapter {
 @Bean ServletRegistrationBean<MessageDispatcherServlet> soap(ApplicationContext c){MessageDispatcherServlet s=new MessageDispatcherServlet();s.setApplicationContext(c);s.setTransformWsdlLocations(true);return new ServletRegistrationBean<>(s,"/ws/*");}
 @Bean SimpleXsdSchema bookingSchema(){return new SimpleXsdSchema(new ClassPathResource("booking.xsd"));}
 @Bean DefaultWsdl11Definition hotel(SimpleXsdSchema bookingSchema){DefaultWsdl11Definition d=new DefaultWsdl11Definition();d.setPortTypeName("BookingPort");d.setLocationUri("/ws");d.setTargetNamespace("http://example.com/hotel");d.setSchema(bookingSchema);return d;}
}
