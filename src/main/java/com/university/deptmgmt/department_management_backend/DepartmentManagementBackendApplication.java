package com.university.deptmgmt.department_management_backend;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DepartmentManagementBackendApplication {

	public static void main(String[] args)
	{
		Dotenv dotenv = Dotenv.load();


		SpringApplication.run(DepartmentManagementBackendApplication.class, args);
		System.out.println("Hello imane!");

	}

}
