package com.nguyenduchoc.bt9.examples;

import java.util.Map;
import com.nguyenduchoc.bt9.DemoAccount;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!sqlserver")
class DemoData {
    @Bean
    CommandLineRunner seedUsers(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
            ProductRepository products, ManagedVideoRepository videos, com.nguyenduchoc.bt9.ShopCatalog shop) {
        return args -> {
            Role admin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            Role member = roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));

            Map<String, Role> demoRoles = Map.of("ADMIN", admin, "USER", member);
            for (DemoAccount account : DemoAccount.ALL) {
                if (users.findByEmailIgnoreCase(account.email()).isEmpty()) {
                    users.save(new User(account.username(), account.email(), account.fullName(),
                            encoder.encode(account.password()), demoRoles.get(account.roleName()), true));
                }
            }
            if (products.count() == 0) {
                User owner = users.findByEmailIgnoreCase("admin@example.test").orElseThrow();
                products.saveAll(shop.featured().stream().map(item -> {
                    Product product = new Product();
                    product.setName(item.name());
                    product.setDescription(item.description());
                    product.setPrice(item.price());
                    product.setOwner(owner);
                    product.setImage(item.imageUrl(), null);
                    return product;
                }).toList());
            }
            if (videos.count() == 0) {
                videos.saveAll(java.util.List.of(
                    new ManagedVideo("Dell XPS 13 - Laptop mỏng nhẹ cho công việc", "Video quay thật minh họa thiết kế laptop hiện đại, mỏng nhẹ, phù hợp với dòng Dell XPS 13 đang bán tại shop.", "30ddedae-9520-4581-b2cf-c6fe04eec84e.mp4", true),
                    new ManagedVideo("ASUS ROG Strix G16 - Trải nghiệm laptop hiệu năng cao", "Video quay thật trải nghiệm làm việc trên laptop, minh họa cho ASUS ROG Strix G16 hiệu năng cao tại shop.", "e5c042ff-8e06-4e49-adb1-c7c3a32ba6c8.mp4", true),
                    new ManagedVideo("MacBook Air M3 - Thiết kế mỏng nhẹ hiện đại", "Video quay thật một mẫu laptop tối giản và mỏng nhẹ, minh họa cho MacBook Air M3.", "dfcd7a25-4bd2-4a2c-9df5-f7bb90177b52.mp4", true),
                    new ManagedVideo("Top laptop cho công việc và học tập", "Video quay thật giới thiệu laptop phục vụ công việc, học tập và làm việc tại nhà.", "0847280b-024c-4cd3-9090-f28fe2267f18.mp4", true),
                    new ManagedVideo("iPhone 15 Pro - Khám phá camera smartphone", "Video quay thật cận cảnh camera smartphone, minh họa tính năng chụp ảnh của iPhone 15 Pro.", "1f06fa5b-f205-41bf-8587-23f4652f9b55.mp4", true),
                    new ManagedVideo("Samsung Galaxy S24 - Thiết kế điện thoại hiện đại", "Video quay thật cận cảnh thiết kế và cụm camera điện thoại, minh họa cho Samsung Galaxy S24.", "53e7e46c-74da-4c6c-904e-df1a31b7e645.mp4", true),
                    new ManagedVideo("Google Pixel 8 - Hỗ trợ công việc online", "Video quay thật sử dụng smartphone và laptop để vận hành công việc online, minh họa cho Google Pixel 8.", "8398f3e6-dedc-4233-8957-14091c735e8d.mp4", true),
                    new ManagedVideo("Clean Code - Sách dành cho lập trình viên", "Video quay thật hoạt động đọc sách và học cùng laptop, phù hợp giới thiệu sách Clean Code.", "99d3148a-881d-4057-ac3d-da0c2ebd5d56.mp4", true),
                    new ManagedVideo("Java Căn Bản - Bắt đầu học lập trình", "Video quay thật đọc và ghi chú sách, phù hợp cho người bắt đầu học Java Căn Bản.", "2bb79fb9-64de-499b-b873-42e00094f8c2.mp4", true),
                    new ManagedVideo("Combo laptop và sách lập trình", "Video quay thật kết hợp đọc sách và sử dụng laptop dành cho khách hàng học lập trình.", "778556a1-9d1d-4d92-8daf-aeb605db0949.mp4", true)
                ));
            }
        };
    }
}
