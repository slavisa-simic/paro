package rs.paro.user.infrastructure;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.user.application.Account;
import rs.paro.user.application.Accounts;

import java.util.Locale;

@Service
class JpaAccounts implements Accounts, UserDetailsService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    JpaAccounts(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public boolean register(String name, String email, String password) {
        return accounts.insert(name.strip(), normalize(email), encoder.encode(password)) == 1;
    }

    @Override
    public Account find(String email) {
        return load(email).profile();
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        AccountEntity account = load(email);
        return User.withUsername(account.profile().email())
                .password(account.passwordHash()).roles("USER").build();
    }

    private AccountEntity load(String email) {
        return accounts.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("Nalog nije pronađen."));
    }

    private String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
