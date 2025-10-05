package ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	@Autowired
	private JavaMailSender javaMailSender;
	
	@Value("${spring.mail.username}")
	private String remetente;
	
	public String sendRegisterEmail(String to) {
		
		try {
			SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
			simpleMailMessage.setFrom(remetente);
			simpleMailMessage.setTo(to);
			simpleMailMessage.setSubject("Registration completed successfully");
			simpleMailMessage.setText("Welcome to our e-commerce platform! Your registration is successful.");
			javaMailSender.send(simpleMailMessage);
			return "Email sent";
		}catch(Exception e) {
			return "Error trying to sent email " + e.getLocalizedMessage();
		}
	}
	
	public String sendPaymentConfirmation(String to, Object payment) {
		
		try {
			SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
			simpleMailMessage.setFrom(remetente);
			simpleMailMessage.setTo(to);
			simpleMailMessage.setSubject("Payment Confirmation");
			simpleMailMessage.setText("Your payment was successful. Details: " + payment.toString());
			javaMailSender.send(simpleMailMessage);
			return "Email sent";
		}catch(Exception e) {
			return "Error trying to sent email " + e.getLocalizedMessage();
		}
	}
}