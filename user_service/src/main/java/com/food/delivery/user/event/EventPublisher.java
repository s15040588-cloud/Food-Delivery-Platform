package com.food.delivery.user.event;

import com.food.delivery.user.model.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
    private final ApplicationEventPublisher publisher;

    public EventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishUserRegistered(User user) {
        // simple log + spring event
        System.out.println("Event: UserRegistered -> " + user.getEmail());
        publisher.publishEvent(new UserRegisteredEvent(this, user));
    }
}
