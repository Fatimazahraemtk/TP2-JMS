package ma.formation.msa.tpjms.config;

import jakarta.jms.ConnectionFactory;
import org.springframework.boot.jms.autoconfigure.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
public class JmsConfig {

    /** Convertisseur objet Java <-> JSON (TextMessage). Boot l'applique aux listeners par défaut. */
    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setTargetType(MessageType.TEXT);      // message JSON en texte
        converter.setTypeIdPropertyName("_type");       // propriété JMS portant la classe d'origine
        return converter;
    }

    /** JmsTemplate pour les QUEUES (mode par défaut). */
    @Bean
    public JmsTemplate queueJmsTemplate(ConnectionFactory connectionFactory,
                                        MessageConverter messageConverter) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    /** JmsTemplate pour les TOPICS : setPubSubDomain(true) bascule en publish/subscribe. */
    @Bean
    public JmsTemplate topicJmsTemplate(ConnectionFactory connectionFactory,
                                        MessageConverter messageConverter) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setPubSubDomain(true);
        template.setMessageConverter(messageConverter);
        return template;
    }

    /** Factory de listeners pour les TOPICS (la factory par défaut écoute les queues). */
    @Bean
    public DefaultJmsListenerContainerFactory topicListenerFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        configurer.configure(factory, connectionFactory); // reprend les propriétés spring.jms.*
        factory.setPubSubDomain(true);
        return factory;
    }
}