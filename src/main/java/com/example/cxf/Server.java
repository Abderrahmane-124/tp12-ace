package com.example.cxf;

import com.example.cxf.api.HelloService;
import com.example.cxf.impl.HelloServiceImpl;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;

public class Server {
    public static void main(String[] args) {
        // Create a factory
        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress("http://localhost:8080/services/hello");
        factory.setServiceBean(new HelloServiceImpl());

        // Publish the service
        factory.create();

        System.out.println("SOAP Web Service is running at http://localhost:8080/services/hello");
        System.out.println("WSDL available at http://localhost:8080/services/hello?wsdl");
    }
}
