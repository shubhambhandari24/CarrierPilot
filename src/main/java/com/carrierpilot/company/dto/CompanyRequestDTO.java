package com.carrierpilot.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CompanyRequestDTO {
	@NotBlank(message = "company Name Required: (Eg: Microsoft)")
	@Size(max = 100, message = "Reuired 100 characters")
	private String companyName;
	private String website;
	private String industry;
	private String location;
	@NotBlank(message = "Description Required")
	@Size(max = 200, message = "Max fill 200 characters for Descriptin")
	private String description;
	public CompanyRequestDTO() {
		// TODO Auto-generated constructor stub
	}
	public CompanyRequestDTO(String companyName, String website, String industry, String location, String description) {
		super();
		this.companyName = companyName;
		this.website = website;
		this.industry = industry;
		this.location = location;
		this.description = description;
	}
	public String getCompanyName() {
		return companyName;
	}
	public String getWebsite() {
		return website;
	}
	public String getIndustry() {
		return industry;
	}
	public String getLocation() {
		return location;
	}
	public String getDescription() {
		return description;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public void setWebsite(String website) {
		this.website = website;
	}
	public void setIndustry(String industry) {
		this.industry = industry;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	

}
