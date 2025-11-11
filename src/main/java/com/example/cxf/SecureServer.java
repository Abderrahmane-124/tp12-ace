package com.example.cxf;

import com.example.cxf.impl.HelloServiceImpl;
import com.example.cxf.security.UTPasswordCallback;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

import java.util.HashMap;
import java.util.Map;

public class SecureServer {
    public static void main(String[] args) {
        Map<String,Object> inProps = new HashMap<>();
        inProps.put(WSHandlerConstants.ACTION, WSHandlerConstants.USERNAME_TOKEN);
        inProps.put(WSHandlerConstants.PASSWORD_TYPE, "PasswordText");
        inProps.put(WSHandlerConstants.PW_CALLBACK_REF, new UTPasswordCallback(Map.of("student","secret123")));

        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setAddress("http://localhost:8080/services/hello-secure");

        // Add WS-Security interceptor
        WSS4JInInterceptor wssIn = new WSS4JInInterceptor(inProps);
        factory.getInInterceptors().add(wssIn);

        Server server = factory.create();

        System.out.println("=================================================");
        System.out.println("SECURE SERVER STARTED WITH WS-SECURITY ENABLED");
        System.out.println("=================================================");
        System.out.println("WSDL: http://localhost:8080/services/hello-secure?wsdl");
        System.out.println("Endpoint: " + server.getEndpoint().getEndpointInfo().getAddress());
        System.out.println();
        System.out.println("AUTHENTICATION REQUIRED:");
        System.out.println("  Username: student");
        System.out.println("  Password: secret123");
        System.out.println("=================================================");
    }
}