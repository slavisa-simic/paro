package rs.paro.shopping.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rs.paro.shopping.application.CompareBasket;
import rs.paro.shopping.application.PriceReader;
import rs.paro.shopping.domain.BasketCalculator;

@Configuration(proxyBeanMethods = false)
class ShoppingConfiguration {

    @Bean
    CompareBasket compareBasket(PriceReader prices) {
        return new CompareBasket(prices, new BasketCalculator());
    }
}
