-- H2データベースでsp_nohinスキーマが存在しない場合に作成します
CREATE SCHEMA IF NOT EXISTS sp_nohin;

-- 権限チェック用のMock関数を定義します
DROP ALIAS IF EXISTS sp_nohin.check_accessible;
CREATE ALIAS sp_nohin.check_accessible AS '
    int check_accessible(String tokuisaki_cod, java.util.ArrayList shozokulist) {
        // T003333 の場合は権限なし(0)を返す
        if ("T003333".equals(tokuisaki_cod)) {
            return 0;
        }
        // それ以外は権限あり(1)を返す
        return 1;
    }
';

-- テスト実行前にテーブルをクリーンな状態にします
DROP TABLE IF EXISTS sp_nohin.TR_SP_HANBAI_JISSEKI_INF;

-- PatientSalesInfMapper.xml に基づいてテスト用のテーブルを作成します
CREATE TABLE sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO CHAR(3) NOT NULL,
    I_DPY_KNO_GB CHAR(3) NOT NULL,
    I_DPY_NO CHAR(7) NOT NULL,
    I_DPY_LNO CHAR(2) NOT NULL,
    I_DPY_YMD CHAR(8) NOT NULL,
    I_URIAGE_YMD CHAR(8) NOT NULL,
    I_TOK_COD CHAR(7),
    I_TOK_RYK_MEI_KJ VARCHAR(255),
    I_SYH_MEI_KNKJ VARCHAR(255),
    I_SYH_KKK_YRY_MEI_KNKJ VARCHAR(255),
    I_JITSU_SURYO NUMERIC,
    I_NOHINKAHI_JOHO_ID UUID,
    I_TOK_SSK_MEI_KJ_LW VARCHAR(255),
    I_TOK_KNO VARCHAR(255),
    I_TRK_DPY_UYMD VARCHAR(255),
    I_TRK_YMD TIMESTAMP,
    I_TRK_ID VARCHAR(255),
    I_KSN_YMD TIMESTAMP,
    I_KSN_ID VARCHAR(255),
    I_KIKAKU_ID NUMERIC,
    PRIMARY KEY(I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD)
);

-- 正常系: 1件取得 のテストデータ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD,
    I_TOK_RYK_MEI_KJ, I_TOK_COD, I_SYH_MEI_KNKJ, I_SYH_KKK_YRY_MEI_KNKJ, I_JITSU_SURYO, I_NOHINKAHI_JOHO_ID
) VALUES (
    'B01', 'K01', 'N01', 'L1', '20250926', '20250926',
    'テスト得意先', 'T001111', 'テスト薬品A', '10mg', 10, NULL
);

-- 異常系: 登録済み (nabu_idあり) のテストデータ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD,
    I_NOHINKAHI_JOHO_ID, I_TOK_COD
) VALUES (
    'B02', 'K02', 'N02', 'L2', '20250927', '20250927',
    '381731a3-698a-4883-a42a-455e1614a81b', 'T002222'
);

-- 異常系: アクセス権限なし のテストデータ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD,
    I_TOK_RYK_MEI_KJ, I_TOK_COD, I_SYH_MEI_KNKJ, I_SYH_KKK_YRY_MEI_KNKJ, I_JITSU_SURYO, I_NOHINKAHI_JOHO_ID
) VALUES (
    'B03', 'K03', 'N03', 'L3', '20250928', '20250928',
    'アクセス不可得意先', 'T003333', 'テスト薬品C', '30mg', 30, NULL
);