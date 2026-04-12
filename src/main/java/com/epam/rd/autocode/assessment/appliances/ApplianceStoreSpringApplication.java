package com.epam.rd.autocode.assessment.appliances;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class ApplianceStoreSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApplianceStoreSpringApplication.class, args);
    }

//    public static void main(String[] args) {
//        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//
//        System.out.println("111: " + encoder.encode("111"));
//        System.out.println("222: " + encoder.encode("222"));
//        System.out.println("333: " + encoder.encode("333"));
//        System.out.println("444: " + encoder.encode("444"));
//        System.out.println("55555: " + encoder.encode("55555"));
//        System.out.println("666: " + encoder.encode("666"));
//        System.out.println("777: " + encoder.encode("777"));
//        System.out.println("888: " + encoder.encode("888"));
//        System.out.println("4321: " + encoder.encode("4321"));
//        System.out.println("1234: " + encoder.encode("1234"));
//        System.out.println("admin: " + encoder.encode("admin"));
//    }

}
