-- テスト実行の都度、テーブルをクリアして再作成する
DROP TABLE IF EXISTS sp_nohin.TR_SP_CHUMON;

-- テスト対象のテーブルを作成
CREATE TABLE sp_nohin.TR_SP_CHUMON (
    I_NOHINKAHI_JOHO_ID VARCHAR(255) PRIMARY KEY,
    I_NOHIN_KAHI_HANDAN_KEKKA VARCHAR(10),
    I_NOHINKAHI_JOHO_DLT_YMD VARCHAR(8),
    I_KSN_YMD DATETIME,
    I_KSN_ID VARCHAR(255)
);

-- テストデータを挿入
-- 1. 正常に削除できるケース (納品可否判断結果 = '2: 差し戻し')
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_NOHIN_KAHI_HANDAN_KEKKA) VALUES
('success-id-01', '2');

-- 2. 削除できないケース (納品可否判断結果が '2' ではない)
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_NOHIN_KAHI_HANDAN_KEKKA) VALUES
('fail-id-wrong-status-01', '1');

