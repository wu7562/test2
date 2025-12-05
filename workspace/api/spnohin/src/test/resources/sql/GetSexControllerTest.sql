DROP TABLE IF EXISTS sp_nohin.MS_SYS_PRAM;

CREATE TABLE sp_nohin.MS_SYS_PRAM (
    I_TYPE VARCHAR(255) NOT NULL,
    I_KEY_NUM VARCHAR(255) NOT NULL,
    I_VALUE_CHAR VARCHAR(255)
);

-- 正常系: 性別データ
INSERT INTO sp_nohin.MS_SYS_PRAM (I_TYPE, I_KEY_NUM, I_VALUE_CHAR) VALUES
('05', '0', '不明'),
('05', '1', '男性'),
('05', '2', '女性'),
('05', '9', '適応不能');

-- 正常系: 取得対象外のデータ
INSERT INTO sp_nohin.MS_SYS_PRAM (I_TYPE, I_KEY_NUM, I_VALUE_CHAR) VALUES
('06', '1', '別のマスタ');