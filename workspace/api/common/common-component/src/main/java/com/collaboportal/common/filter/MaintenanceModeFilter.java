package com.collaboportal.common.filter;

import java.io.IOException;

import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import com.collaboportal.common.ConfigManager;
import com.collaboportal.common.model.MaintenanceBody;
import com.collaboportal.common.config.CommonConfig;
import com.collaboportal.common.context.CommonHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * メンテナンスモードフィルタークラス
 * メンテナンスモードが有効な場合、インデックスページのURLを変更する
 */
public class MaintenanceModeFilter extends OncePerRequestFilter {

    // ロガー
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceModeFilter.class);
    private static final Map<String, String> AUTH_ALIAS = Map.of(
            "oauth2-bypass", "oauth2",
            "database-bypass", "database");

    /**
     * コンストラクタ
     * 初期化時にログを出力
     */
    public MaintenanceModeFilter() {
        logger.debug("メンテナンスモードフィルターが初期化されました");
    }

    /**
     * フィルターロジックを実行するメソッド
     * 
     * @param request     HTTPリクエストオブジェクト
     * @param response    HTTPレスポンスオブジェクト
     * @param filterChain フィルターチェーン
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 設定を取得
        CommonConfig config = ConfigManager.getConfig();
        if (config != null) {
            String indexPage = config.getIndexPage();
            String authorizationType = normalizeAuthorizationType(
                    CommonHolder.getRequest().getHeader("Authorization-Type"));
            boolean maintenanceMode = "1".equals(MaintenanceBody.getMentFlg());

            if (maintenanceMode) {
                if ("oauth2".equals(authorizationType)) {
                    logger.info("メンテナンスモードが有効です (OAuth2)。インデックスページを変更します");
                    config.setIndexPage(indexPage.replaceAll("com$", "com:442"));
                } else if ("database".equals(authorizationType)) {
                    logger.info("メンテナンスモードが有効です (Database)。インデックスページを変更します");
                    config.setIndexPage(indexPage.replaceAll("com$", "com:448"));
                }
            } else {
                logger.info("メンテナンスモードが無効です。インデックスページを元に戻します");
                config.setIndexPage(indexPage.replaceAll(":442", "").replaceAll(":448", ""));
            }
        }

        // 次のフィルターに処理を渡す
        filterChain.doFilter(request, response);
    }

    private String normalizeAuthorizationType(String original) {
        if (original == null) {
            return null;
        }
        String normalized = original.trim().toLowerCase(Locale.ROOT);
        return AUTH_ALIAS.getOrDefault(normalized, normalized);
    }
}
