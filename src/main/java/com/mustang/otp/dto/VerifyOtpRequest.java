package com.mustang.otp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class VerifyOtpRequest {

    @NotBlank(message = "User ID is required")
    @JsonProperty("userid")
    @JsonAlias({"userId", "USERID"})
    private String userid;

    @NotBlank(message = "User role is required")
    @JsonProperty("userrole")
    @JsonAlias({"userRole", "role", "USERROLE"})
    private String userrole;

    @NotBlank(message = "OTP code is required")
    @JsonProperty("otpCode")
    @JsonAlias({"otp", "code", "OTPCODE"})
    private String otpCode;

    public VerifyOtpRequest() {
    }

    public VerifyOtpRequest(String userid, String userrole, String otpCode) {
        this.userid = userid;
        this.userrole = userrole;
        this.otpCode = otpCode;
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

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }
}
