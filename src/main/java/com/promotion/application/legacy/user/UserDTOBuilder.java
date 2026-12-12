package com.promotion.application.legacy.user;

public class UserDTOBuilder {
    private String username;
    private String password;
    private String email;
    private Occupation zugehoerigkeit;

    public UserDTOBuilder(){
        this.username = "defaultUser";
        this.password = "defaultPassword123";
        this.email = "default@example.com";
    }

    public UserDTOBuilder withUsername(String username){
        this.username = username;
        return this;
    }

    public UserDTOBuilder withPassword(String password){
        this.password = password;
        return this;
    }

    public UserDTOBuilder withEmail(String email){
        this.email = email;
        return this;
    }

    public UserDTOBuilder withZugehoerigkeit(Occupation zugehoerigkeit) {
        this.zugehoerigkeit = zugehoerigkeit;
        return this;
    }

    public UserDTO build(){
        UserDTO user = new UserDTO();

        user.setUsername(this.username);
        user.setPassword(this.password);
        user.setEmail(this.email);
        user.setZugehoerigkeit(this.zugehoerigkeit);

        return user;
    }
}