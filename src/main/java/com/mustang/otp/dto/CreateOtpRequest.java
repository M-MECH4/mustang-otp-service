package com.mustang.otp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateOtpRequest {

    @NotBlank(message = "User ID is required")
    @JsonProperty("userid")
    @JsonAlias({"userId", "USERID"})
    private String userid;

    @NotBlank(message = "User role is required")
    @JsonProperty("userrole")
    @JsonAlias({"userRole", "role", "USERROLE"})
    private String userrole;

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    @JsonProperty("email")
    @JsonAlias({"EMAIL"})
    private String email;

    public CreateOtpRequest() {
    }

    public CreateOtpRequest(String userid, String userrole, String email) {
        this.userid = userid;
        this.userrole = userrole;
        this.email = email;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getUserrole() {
        return userrole;
    }

    public void setUserrole(String userrole) {
        this.userrole = userrole;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
