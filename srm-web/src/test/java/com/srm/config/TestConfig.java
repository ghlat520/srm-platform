package com.srm.config;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Test configuration: workaround for MyBatis-Plus 3.5.6 + Spring Framework 6.1 incompatibility.
 * Spring 6.1 requires factoryBeanObjectType attribute to be a Class, not a String.
 */
@TestConfiguration
public class TestConfig {

    @Bean
    public static BeanDefinitionRegistryPostProcessor mybatisPlusFactoryBeanFix() {
        return (BeanDefinitionRegistry registry) -> {
            for (String name : registry.getBeanDefinitionNames()) {
                BeanDefinition bd = registry.getBeanDefinition(name);
                Object fbot = bd.getAttribute("factoryBeanObjectType");
                if (fbot instanceof String className) {
                    try {
                        bd.setAttribute("factoryBeanObjectType", Class.forName(className));
                    } catch (ClassNotFoundException ignored) {
                        // skip beans whose class can't be resolved
                    }
                }
            }
        };
    }
}
