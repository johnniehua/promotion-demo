package com.promotion.application.legacy.user;

public class UserDTOFactory {

    public static UserDTO createValidUser() {
        UserDTO user = new UserDTO();
        user.setUsername("MaxMustermann");
        user.setPassword("SicheresPasswort123!");
        user.setEmail("max.mustermann@example.com");
        return user;
    }

    public static UserDTO createInvalidUser_MissingUsername() {
        UserDTO user = new UserDTO();
        user.setUsername(null);
        user.setPassword("SicheresPasswort123!");
        user.setEmail("max.mustermann@example.com");
        return user;
    }

    public static UserDTO createInvalidUser_missingPassword() {
        UserDTO user = new UserDTO();
        user.setUsername("TestUser");
        user.setPassword(null);
        user.setEmail("test@example.com");
        return user;
    }

    public static UserDTO createInvalidUser_ShortPassword() {
        UserDTO user = new UserDTO();
        user.setUsername("TestUser");
        user.setPassword("123456");
        user.setEmail("test@example.com");
        return user;
    }

    public static UserDTO createInvalidUser_InvalidEmail() {
        UserDTO user = new UserDTO();
        user.setUsername("EmailUser");
        user.setPassword("SicheresPasswort123!");
        user.setEmail("keine-gueltige-email");
        return user;
    }

    public static UserDTO createInvalidUser_MultipleErrors() {
        UserDTO user = new UserDTO();
        user.setUsername("");
        user.setPassword("kurz");
        user.setEmail("invalid");
        return user;
    }
}