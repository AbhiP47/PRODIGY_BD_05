package com.example.demo;


import com.example.HotelBookingApp.model.Laptop;
import com.example.HotelBookingApp.service.LaptopService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
@SpringBootApplication
public class DemoSpringBootApplication {

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication.run(DemoSpringBootApplication.class, args);
		//		MyDesktop dt = context.getBean(MyDesktop.class);
//		MyDesktop dt1 = context.getBean( MyDesktop.class);
//		dt.compile();

//		Alien a1 = context.getBean(Alien.class);
//		a1.code();
//		System.out.println(a1.getAge());

		LaptopService service = context.getBean(LaptopService.class);
		Laptop lap = context.getBean(Laptop.class);
		service.addLaptop(lap);


	}
}
