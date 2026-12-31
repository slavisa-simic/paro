package rs.paro.user.infrastructure;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import rs.paro.user.application.Account;

@Entity
@Table(name = "accounts")
class AccountEntity {

    @Id
    private Long id;
    private String name;
    private String email;
    private String passwordHash;

    Account profile() {
        return new Account(id, name, email);
    }

    String passwordHash() {
        return passwordHash;
    }
}
