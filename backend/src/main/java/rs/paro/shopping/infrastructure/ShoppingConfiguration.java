package rs.paro.shopping.infrastructure;

import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rs.paro.shopping.application.CompareBasket;
import rs.paro.shopping.application.PriceReader;
import rs.paro.shopping.domain.BasketCalculator;

@Configuration(proxyBeanMethods = false)
class ShoppingConfiguration {

    @Bean
    Jackson2ObjectMapperBuilderCustomizer basketJsonTypes() {
        // Barkod je tekst (može početi nulom), a količina ceo broj.
        return builder -> builder.postConfigurer(mapper -> {
            mapper.coercionConfigFor(String.class)
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail);
            mapper.coercionConfigFor(int.class)
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail);
        });
    }

    @Bean
    CompareBasket compareBasket(PriceReader prices) {
        return new CompareBasket(prices, new BasketCalculator());
    }
}
