package com.bytewallet.api.dtos;

import com.bytewallet.api.models.User;
import com.bytewallet.api.models.UserType;

public class UserResponseDTO {
    private Long id;
    private String fullName;
    private String document;
    private String email;
    private UserType userType;
    private WalletResponseDTO wallet;

    public UserResponseDTO() {
    }

    public UserResponseDTO(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.document = user.getDocument();
        this.email = user.getEmail();
        this.userType = user.getUserType();
        if (user.getWallet() != null) {
            this.wallet = new WalletResponseDTO(user.getWallet());
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDocument() {
        return document;
    }

    public void setDocument(String document) {
        this.document = document;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public WalletResponseDTO getWallet() {
        return wallet;
    }

    public void setWallet(WalletResponseDTO wallet) {
        this.wallet = wallet;
    }
}
