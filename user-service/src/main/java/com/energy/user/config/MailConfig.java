package com.energy.user.config;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
/**
 * Mail configuration — add these properties to application.properties:
 *
 *   spring.mail.host=smtp.gmail.com
 *   spring.mail.port=587
 *   spring.mail.username=your-email@gmail.com
 *   spring.mail.password=your-app-password
 *   spring.mail.properties.mail.smtp.auth=true
 *   spring.mail.properties.mail.smtp.starttls.enable=true
 */
@Configuration
public class MailConfig {
	 @Value("${spring.mail.host}")
	    private String host;
	 
	    @Value("${spring.mail.port}")
	    private int port;
	 
	    @Value("${spring.mail.username}")
	    private String username;
	 
	    @Value("${spring.mail.password}")
	    private String password;

    @Bean
    JavaMailSender javaMailSender() {
	    	
	        JavaMailSenderImpl sender = new JavaMailSenderImpl();
	        sender.setHost(host);
	        sender.setPort(port);
	        sender.setUsername(username);
	        sender.setPassword(password);
	 
	        Properties props = sender.getJavaMailProperties();
	        props.put("mail.smtp.auth", "true");
	        props.put("mail.smtp.starttls.enable", "true");
	        props.put("mail.smtp.ssl.trust", host);
	 
	        return sender;
	    }
	 
	  
	

}
