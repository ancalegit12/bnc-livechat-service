package com.bnc.livechat.server;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDubbo
@MapperScan(basePackages = "com.bnc.livechat.server.mapper")
@ComponentScan(basePackages = {"com.byb","com.bnc","com.akulaku"})
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}