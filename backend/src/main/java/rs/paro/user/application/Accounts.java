package rs.paro.user.application;

public interface Accounts {
    boolean register(String name, String email, String password);

    Account find(String email);
}
