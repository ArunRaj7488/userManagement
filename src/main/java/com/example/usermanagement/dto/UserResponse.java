package com.example.usermanagement.dto;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private Long roleId;
    private String roleName;

    public UserResponse(
            Long id,
            String name,
            String email,
            String phone,
            String address,
            Long roleId,
            String roleName) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.roleId = roleId;
        this.roleName = roleName;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public Long getRoleId() {
        return roleId;
    }

    public String getRoleName() {
        return roleName;
    }
}