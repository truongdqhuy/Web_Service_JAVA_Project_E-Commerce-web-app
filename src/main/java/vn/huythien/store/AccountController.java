package vn.huythien.store;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountService.AuthResult register(@Valid @RequestBody AccountRequest request) {
        return accounts.register(request);
    }

    @PostMapping("/login")
    public AccountService.AuthResult login(@Valid @RequestBody AccountRequest request) {
        return accounts.login(request);
    }

    @GetMapping("/me")
    public AccountService.AccountView me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return accounts.me(bearer(authorization));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        accounts.logout(bearer(authorization));
    }

    private static String bearer(String header) {
        if (header == null || !header.startsWith("Bearer ")) return null;
        return header.substring(7).trim();
    }
}
