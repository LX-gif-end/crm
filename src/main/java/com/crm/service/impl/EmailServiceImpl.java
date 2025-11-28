package com.crm.service.impl;

import com.crm.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * @author NJ
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:no-reply@company.com}")
    private String fromEmail;

    // 使用构造函数注入
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendEmail(String to, String subject, String content) {
        try {
            // 如果邮件发送器不可用，则只记录日志
            if (mailSender == null) {
                log.info("邮件服务未配置，模拟发送邮件 - 收件人: {}, 主题: {}, 内容: {}", to, subject, content);
                return;
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("邮件发送成功 - 收件人: {}, 主题: {}", to, subject);

        } catch (Exception e) {
            log.warn("邮件发送失败，转为模拟发送 - 收件人: {}, 主题: {}, 内容: {}", to, subject, content, e);
            // 邮件发送失败不影响主业务流程，只记录警告
        }
    }
}