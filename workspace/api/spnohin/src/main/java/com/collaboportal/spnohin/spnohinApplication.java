// ファイルパス: workspace/api/spnohin/src/main/java/com/collaboportal/spnohin/spnohinApplication.java

package com.collaboportal.spnohin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot メインスタートアップクラス
 */
@SpringBootApplication(scanBasePackages = {
        "com.collaboportal.spnohin",
        "com.collaboportal.common"
})
public class spnohinApplication {

    public static void main(String[] args) {
        SpringApplication.run(spnohinApplication.class, args);
    }
}