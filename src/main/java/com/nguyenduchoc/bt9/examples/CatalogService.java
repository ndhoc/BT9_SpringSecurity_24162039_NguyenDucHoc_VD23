package com.nguyenduchoc.bt9.examples;


import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
class CatalogService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final ProductRepository products;
    private final OtpRepository tokens;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final Images images;
    private final PasswordEncoder passwords;

    CatalogService(UserRepository users, RoleRepository roles, ProductRepository products, OtpRepository tokens,
            UserMapper userMapper, ProductMapper productMapper, Images images, PasswordEncoder passwords) {
        this.users = users;
        this.roles = roles;
        this.products = products;
        this.tokens = tokens;
        this.userMapper = userMapper;
        this.productMapper = productMapper;
        this.images = images;
        this.passwords = passwords;
    }

    User user(long id) {
        return users.findById(id).orElseThrow(CatalogService::missing);
    }

    User owner(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(CatalogService::missing);
    }

    Product product(long id, long ownerId) {
        return products.findByIdAndOwnerId(id, ownerId).orElseThrow(CatalogService::missing);
    }

    @Transactional
    void saveProduct(Long id, long ownerId, ProductForm form, MultipartFile image) {
        Product product = id == null ? new Product() : product(id, ownerId);
        persistProduct(product, ownerId, form, image);
    }

    Product adminProduct(long id) {
        return products.findById(id).orElseThrow(CatalogService::missing);
    }

    @Transactional
    void saveAdminProduct(Long id, long adminId, ProductForm form, MultipartFile image) {
        persistProduct(id == null ? new Product() : adminProduct(id), adminId, form, image);
    }

    @Transactional
    void deleteAdminProduct(long id) {
        Product product = adminProduct(id);
        products.delete(product);
        images.deleteAfterCommit(product.getImageId());
    }

    private void persistProduct(Product product, long ownerId, ProductForm form, MultipartFile image) {
        productMapper.update(form, product);
        if (product.getId() == null) {
            product.setOwner(user(ownerId));
        }
        Images.Image upload = images.upload(image);
        if (upload != null) {
            images.deleteAfterCommit(product.getImageId());
            product.setImage(upload.url(), upload.id());
        }
        products.saveAndFlush(product);
    }

    @Transactional
    void deleteProduct(long id, long ownerId) {
        Product product = product(id, ownerId);
        products.delete(product);
        images.deleteAfterCommit(product.getImageId());
    }

    @Transactional
    void changeAvatar(String email, MultipartFile image) {
        User user = users.lockByEmail(email).orElseThrow(CatalogService::missing);
        Images.Image upload = images.upload(image);
        if (upload != null) {
            images.deleteAfterCommit(user.getImageId());
            user.setImage(upload.url(), upload.id());
        }
    }

    @Transactional
    void saveUser(Long id, UserForm form, String signedInEmail) {
        String email = form.email().strip().toLowerCase(Locale.ROOT);
        String username = form.username().strip().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).filter(existing -> !existing.getId().equals(id)).isPresent()
                || users.findByUsernameIgnoreCase(username).filter(existing -> !existing.getId().equals(id)).isPresent()) {
            throw new FormProblem("Email hoặc tên đăng nhập đã được sử dụng.");
        }
        Role role = roles.findByName(form.roleName()).orElseThrow(() -> new FormProblem("Vai trò không hợp lệ."));
        User user = id == null ? new User() : user(id);
        if (signedInEmail.equalsIgnoreCase(user.getEmail())) {
            throw new FormProblem("Dùng tài khoản quản trị khác để sửa tài khoản đang đăng nhập.");
        }
        if (id == null || form.password() != null && !form.password().isEmpty()) {
            AccountService.checkPassword(form.password());
            user.setPassword(passwords.encode(form.password()));
        }
        userMapper.update(form, user);
        user.invalidateSessions();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        users.saveAndFlush(user);
    }

    @Transactional
    void deleteUser(long id, String signedInEmail) {
        User user = user(id);
        if (signedInEmail.equalsIgnoreCase(user.getEmail())) {
            throw new FormProblem("Không thể xóa tài khoản đang đăng nhập.");
        }
        for (Product product : products.findByOwnerId(id)) {
            images.deleteAfterCommit(product.getImageId());
            products.delete(product);
        }
        tokens.deleteByUserId(id);
        users.delete(user);
        images.deleteAfterCommit(user.getImageId());
    }

    private static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
