package com.hecma;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.hecma.service.HecmaService;

@Component
public class DataSeeder implements CommandLineRunner {

	private final HecmaService hecmaService;

	public DataSeeder(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@Override
	public void run(String... args) {
		hecmaService.sembrarSiFalta();
	}
}
