package rs.paro.user.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByEmail(String email);

    @Modifying
    @Query(value = """
            INSERT INTO accounts (name, email, password_hash) VALUES (:name, :email, :hash)
            ON CONFLICT (email) DO NOTHING
            """, nativeQuery = true)
    int insert(String name, String email, String hash);
}
