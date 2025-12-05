-- InitShoreKanriStatusListControllerTest.sql
DROP TABLE IF EXISTS nouki_zaiko.MS_SYN;

CREATE TABLE nouki_zaiko.MS_SYN (
    I_USR_ID          VARCHAR(50)  NOT NULL,
    I_KSH_NO          VARCHAR(10),
    I_KSH_MEI         VARCHAR(100),
    I_SZK_BNO_KHS     VARCHAR(10),
    I_BU_MEI          VARCHAR(100),
    I_SZK_STN_NO_KHS  VARCHAR(10),
    I_STN_MEI         VARCHAR(100),
    I_SZK_KNO_KHS     VARCHAR(10),
    I_KA_MEI          VARCHAR(100)
);

-- テストデータを挿入
INSERT INTO nouki_zaiko.MS_SYN VALUES
('001', 'KSH001', '本社１', 'BU001', '営業部１', 'STN001', '東京支店１', 'KA001', '第一課'),
('002', 'KSH002', '本社２', 'BU002', '営業部２', 'STN002', '東京支店２', 'KA002', '第二課');