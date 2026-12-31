package rs.paro.user.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rs.paro.shopping.application.CompareBasket;
import rs.paro.user.application.BudgetStore;
import rs.paro.user.application.ManageBudget;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
class BudgetConfiguration {
    @Bean
    ManageBudget manageBudget(BudgetStore store, CompareBasket comparison, Clock clock) {
        return new ManageBudget(store, comparison, clock);
    }
}
