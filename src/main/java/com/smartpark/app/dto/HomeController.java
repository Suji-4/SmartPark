package com.smartpark.app.dto;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public final class HomeController {
	
	
	@RequestMapping
	public String m1()
	{
		return "Welcome to Smart Park Application";
	}
	

}
