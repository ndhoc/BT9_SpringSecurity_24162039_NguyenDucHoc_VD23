package com.nguyenduchoc.bt9.examples;


import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private static final String REGISTER = "REGISTER";
    private static final String RESET = "RESET";
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(AccountService.class.getName());
    private final SecureRandom random = new SecureRandom();
    private final UserRepository users;
    private final RoleRepository roles;
    private final OtpRepository tokens;
    private final PasswordEncoder encoder;
    private final ObjectProvider<JavaMailSender> mail;
    private final Environment environment;
    private final String from;

    public AccountService(UserRepository users, RoleRepository roles, OtpRepository tokens,
            PasswordEncoder encoder, ObjectProvider<JavaMailSender> mail, Environment environment,
            @Value("${app.mail.from}") String from) {
        this.users = users;
        this.roles = roles;
        this.tokens = tokens;
        this.encoder = encoder;
        this.mail = mail;
        this.environment = environment;
        this.from = from;
    }

    @Transactional
    public void register(RegistrationForm form) {
        String email = form.email().strip().toLowerCase(Locale.ROOT);
        String username = form.username().strip().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).isPresent() || users.findByUsernameIgnoreCase(username).isPresent()) {
            throw new FormProblem("Email hoặc tên đăng nhập đã được sử dụng.");
        }
        checkConfirmedPassword(form.password(), form.confirmPassword());
        User user = users.save(new User(username, email, form.fullName().strip(),
                encoder.encode(form.password()), roles.findByName("USER").orElseThrow(), false));
        issue(user, REGISTER);
    }

    @Transactional
    public void requestOtp(String email, boolean registration) {
        users.lockByEmail(email.strip()).filter(user -> user.isEnabled() != registration)
                .ifPresent(user -> issue(user, registration ? REGISTER : RESET));
    }

    private void issue(User user, String purpose) {
        Instant now = Instant.now();
        var existing = tokens.findByUserIdAndPurpose(user.getId(), purpose);
        if (existing.isPresent() && existing.get().expiresAt.isAfter(now.plusSeconds(540))) {
            return;
        }
        String code = "%06d".formatted(random.nextInt(1_000_000));
        OtpToken token = existing.orElseGet(() -> new OtpToken(user, purpose, null, null));
        token.secret = encoder.encode(code);
        token.expiresAt = now.plusSeconds(600);
        token.attempts = 0;
        tokens.save(token);
        deliver(user.getEmail(), purpose, code);
    }

    private void deliver(String email, String purpose, String code) {
        if (environment.matchesProfiles("!sqlserver")) {
            LOG.info(() -> "OTP demo [" + purpose + "] " + email + " = " + code);
            return;
        }
        try {
            JavaMailSender sender = mail.getObject();
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from.isBlank() ? environment.getRequiredProperty("spring.mail.username") : from);
            message.setTo(email);
            message.setSubject("BT9 - Mã xác thực");
            message.setText("Mã OTP của bạn là " + code + ". Mã hết hạn sau 10 phút.");
            sender.send(message);
        } catch (org.springframework.mail.MailException | IllegalStateException ex) {
            throw new FormProblem("Gửi email thất bại. Vui lòng thử lại.");
        }
    }

    @Transactional(noRollbackFor = FormProblem.class)
    public void verify(String email, String code, String password, String confirmPassword, boolean registration) {
        if (!registration) {
            checkConfirmedPassword(password, confirmPassword);
        }
        User user = users.lockByEmail(email.strip()).filter(account -> account.isEnabled() != registration)
                .orElseThrow(AccountService::invalidCode);
        OtpToken token = tokens.findByUserIdAndPurpose(user.getId(), registration ? REGISTER : RESET)
                .filter(value -> value.expiresAt.isAfter(Instant.now()) && value.attempts < 5)
                .orElseThrow(AccountService::invalidCode);
        if (!code.matches("[0-9]{6}") || !encoder.matches(code, token.secret)) {
            token.attempts++;
            throw invalidCode();
        }
        if (registration) {
            user.setEnabled(true);
        } else {
            user.setPassword(encoder.encode(password));
            user.invalidateSessions();
        }
        tokens.delete(token);
    }

    private static void checkConfirmedPassword(String password, String confirmPassword) {
        checkPassword(password);
        if (!password.equals(confirmPassword)) {
            throw new FormProblem("Mật khẩu nhập lại không khớp.");
        }
    }

    static void checkPassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new FormProblem("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte UTF-8.");
        }
    }

    private static FormProblem invalidCode() {
        return new FormProblem("Mã OTP không hợp lệ, đã hết hạn hoặc đã vượt số lần thử.");
    }
}
