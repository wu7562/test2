package com.collaboportal.spnohin.test;

import com.collaboportal.common.ConfigManager;
import com.collaboportal.common.config.CommonConfig;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public abstract class BaseControllerTest {

    // テスト用シークレットキー
    protected static final String TEST_SECRET_KEY = "dGVzdC1zZWNyZXQta2V5LXRlc3Qtc2VjcmV0LWtleQo=";

    // 【重要】Spring起動前にConfigManagerに値をセットするため、staticブロックを使用する
    static {
        CommonConfig commonConfig = new CommonConfig();
        commonConfig.setSecretKey(TEST_SECRET_KEY);
        commonConfig.setNoAuthUrl("/auth/*,/,/error,/health_check");
        ConfigManager.setConfig(commonConfig);
    }

    /**
     * テスト用トークン生成
     * staticブロックで設定したキーと同じものを使用して署名します。
     */
    protected String generateToken(String userId, int role, String projectId) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + 3600 * 1000);

        // ConfigManagerからキーを取得して署名（整合性を保証）
        String key = ConfigManager.getConfig().getSecretKey();

        return Jwts.builder()

                .claim("projectId", projectId)
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(key)))
                .compact();
    }
    protected String generateToken(String userId, int role) {
        return generateToken(userId, role, "12345");
    }
    protected String generateToken(int role) {
        return generateToken("test-user", role, "12345");
    }
    protected String generateToken(String userId) {
        return generateToken(userId, 0, "12345");
    }
    protected String generateToken() {
        return generateToken("test-user", 0, "12345");
    }
}