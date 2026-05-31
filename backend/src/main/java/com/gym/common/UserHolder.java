package com.gym.common;

public class UserHolder {
    private static final ThreadLocal<LoginUser> TL = new ThreadLocal<>();

    public static void set(LoginUser user) { TL.set(user); }
    public static LoginUser get() { return TL.get(); }
    public static void clear() { TL.remove(); }

    public static class LoginUser {
        private Long id;
        private String username;
        private String role;
        public LoginUser(Long id, String username, String role) {
            this.id = id; this.username = username; this.role = role;
        }
        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }
}
