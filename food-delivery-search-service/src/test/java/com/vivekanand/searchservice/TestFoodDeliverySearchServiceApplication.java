package com.vivekanand.searchservice;

import org.springframework.boot.SpringApplication;

public class TestFoodDeliverySearchServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(FoodDeliverySearchServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
