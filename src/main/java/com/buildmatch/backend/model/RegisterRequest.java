package com.buildmatch.backend.model;

import java.util.List;

public class RegisterRequest {
    private String role;
    private String firstname;
    private String lastname;
    private String age;
    private String address;
    private String contact;
    private String email;
    private List<String> skills;
    private String experience;
    private String idType;
    private String idNumber;
    private String idName;
    private String idAddress;

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getIdName() { return idName; }
    public void setIdName(String idName) { this.idName = idName; }

    public String getIdAddress() { return idAddress; }
    public void setIdAddress(String idAddress) { this.idAddress = idAddress; }
}