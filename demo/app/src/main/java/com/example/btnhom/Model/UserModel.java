package com.example.btnhom.Model;

public class UserModel {
    private String name;
    private String phone;
    private String email;
    private String profileImageUrl;
    private String birthdate; // Trường ngày sinh

    // Constructor trống bắt buộc cho Firebase
    public UserModel() {}

    // Constructor có thêm trường ngày sinh
    public UserModel(String name, String phone, String email, String profileImageUrl, String birthdate) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.profileImageUrl = profileImageUrl;
        this.birthdate = birthdate;
    }

    // Getter & Setter cho name
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    // Getter & Setter cho phone
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Getter & Setter cho email
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter & Setter cho profileImageUrl
    public String getProfileImageUrl() {
        return profileImageUrl;
    }
    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    // Getter & Setter cho birthdate
    public String getBirthdate() {
        return birthdate;
    }
    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }
}
