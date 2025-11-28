//package com.crm.vo;
//
//import org.springframework.security.crypto.factory.PasswordEncoderFactories;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//public class DelegatingPasswordTest {
//    public static void main(String[] args) {
//        // 使用 DelegatingPasswordEncoder 生成 BCrypt 密码
//        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
//        String rawPassword = "123456"; // 原始密码
//        String encodedPassword = encoder.encode(rawPassword); // 自动生成 {bcrypt} 前缀 + 合规加密串
//        System.out.println("Delegating 生成的密码：" + encodedPassword);
//    }
//}