package com.yule;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtTest {
    @Test
    public void testGenerateJwt() {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", 1);
        dataMap.put("username", "admin");
        String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "eXVsZQ==") //指定加密算法和密钥
                .addClaims(dataMap) //添加自定义信息
                .setExpiration(new Date(System.currentTimeMillis() + 3600 * 1000)) //token一个小时后过期
                .compact(); //生成token
        System.out.println(jwt);
    }

    @Test
    public void testParseJwt() {
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJhZG1pbiIsImV4cCI6MTc4MTE4Njc0NX0.eyo6Nb5Qqf1CG7wsMTTSUsDEBIFdbZByXJDhDPGmP9s";
        Claims claims = Jwts.parser().setSigningKey("eXVsZQ==")
                .parseClaimsJws(token)
                .getBody();
        System.out.println(claims);
    }
}
