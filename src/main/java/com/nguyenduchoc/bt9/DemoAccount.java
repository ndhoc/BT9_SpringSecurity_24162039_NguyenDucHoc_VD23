package com.nguyenduchoc.bt9;

import java.util.List;

public record DemoAccount(String username, String email, String fullName, String password, String roleName) {
    public static final List<DemoAccount> ALL = List.of(
            new DemoAccount("admin", "admin@example.test", "Quản trị viên", "AdminDemo123!", "ADMIN"),
            new DemoAccount("user", "user@example.test", "Người dùng mẫu", "UserDemo123!", "USER"),
            new DemoAccount("an", "an@example.test", "Nguyễn Minh An", "AnDemo123!", "USER"),
            new DemoAccount("binh", "binh@example.test", "Trần Thanh Bình", "BinhDemo123!", "USER"),
            new DemoAccount("chi", "chi@example.test", "Lê Mai Chi", "ChiDemo123!", "USER")
    );
}
