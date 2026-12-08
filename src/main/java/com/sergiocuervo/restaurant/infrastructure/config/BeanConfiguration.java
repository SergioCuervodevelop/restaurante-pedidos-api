package com.sergiocuervo.restaurant.infrastructure.config;

import com.sergiocuervo.restaurant.application.port.in.MenuUseCase;
import com.sergiocuervo.restaurant.application.port.in.OrderUseCase;
import com.sergiocuervo.restaurant.application.port.in.TableUseCase;
import com.sergiocuervo.restaurant.application.service.MenuService;
import com.sergiocuervo.restaurant.application.service.OrderService;
import com.sergiocuervo.restaurant.application.service.TableService;
import com.sergiocuervo.restaurant.domain.port.MenuItemRepository;
import com.sergiocuervo.restaurant.domain.port.OrderRepository;
import com.sergiocuervo.restaurant.domain.port.TableRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Conecta los casos de uso con sus adaptadores (inyección de dependencias manual
 * para que la capa de aplicación no tenga anotaciones de Spring).
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public MenuUseCase menuUseCase(MenuItemRepository menuItemRepository) {
        return new MenuService(menuItemRepository);
    }

    @Bean
    public TableUseCase tableUseCase(TableRepository tableRepository) {
        return new TableService(tableRepository);
    }

    @Bean
    public OrderUseCase orderUseCase(OrderRepository orderRepository,
                                     TableRepository tableRepository,
                                     MenuItemRepository menuItemRepository) {
        OrderService service = new OrderService(orderRepository, tableRepository, menuItemRepository);
        return new TransactionalOrderUseCase(service);
    }
}
