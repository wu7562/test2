-- 1. テスト環境のクリーンアップとモック関数の作成
-- -------------------------------------------------------------------------------------------------
DROP TABLE IF EXISTS sp_nohin.TR_SP_HANBAI_JISSEKI_INF;
DROP TABLE IF EXISTS sp_nohin.TR_SP_CHUMON;
DROP TABLE IF EXISTS sp_nohin.MS_SYS_PRAM;
DROP FUNCTION IF EXISTS shohomoto_info.func_get_due_date;

-- 概要: SQL Serverの構文に合わせてモック関数を作成する
CREATE FUNCTION shohomoto_info.func_get_due_date(@date CHAR(8), @offset INT, @company_no CHAR(3)) RETURNS NVARCHAR(8) AS BEGIN RETURN '20251102' END;

-- 2. テーブルの作成
-- -------------------------------------------------------------------------------------------------
-- 概要: テストに必要な最小限のカラムでテーブルを定義する
CREATE TABLE sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO CHAR(3) NOT NULL,
    I_DPY_KNO_GB CHAR(3) NOT NULL,
    I_DPY_NO CHAR(7) NOT NULL,
    I_DPY_LNO CHAR(2) NOT NULL,
    I_DPY_YMD CHAR(8) NOT NULL,
    I_URIAGE_YMD CHAR(8) NOT NULL,
    I_TOK_COD CHAR(7),
    I_NB_SYHCD CHAR(9),
    I_NOHINKAHI_JOHO_ID UNIQUEIDENTIFIER,
    I_EMAIL_SEND_STATUS_1 NVARCHAR(1),
    I_SHOREJOHO_INPUT_LIMIT_YMD NVARCHAR(8),
    I_KSN_ID NVARCHAR(64),
    I_KSN_YMD DATETIME,
    PRIMARY KEY (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD)
);

CREATE TABLE sp_nohin.TR_SP_CHUMON (
    I_NOHINKAHI_JOHO_ID UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
    I_KNJJH_ID NVARCHAR(20) NOT NULL,
    I_TOK_COD NVARCHAR(7) NOT NULL,
    I_NB_SYHCD_NEW NVARCHAR(9) NOT NULL,
    I_NOHIN_KAHI_HANDAN_KEKKA NVARCHAR(1) NOT NULL,
    I_SP_HANBAIJISSEKI_HIMODUKE_STATUS NVARCHAR(1) NOT NULL,
    I_KSN_ID NVARCHAR(64),
    I_KSN_YMD DATETIME
);

CREATE TABLE sp_nohin.MS_SYS_PRAM (
    I_TYPE NVARCHAR(2) NOT NULL,
    I_KEY_WD VARCHAR(64) NOT NULL,
    I_KEY_NUM NUMERIC(10) NOT NULL,
    I_VALUE_CHAR NVARCHAR(4000),
    I_VALUE_NUMBER NUMERIC(4),
    PRIMARY KEY (I_TYPE, I_KEY_WD, I_KEY_NUM)
);


-- 3. テストデータの投入
-- =================================================================================================

-- -------------------------------------------------------------------------------------------------
-- システム設定マスタ (共通)
-- -------------------------------------------------------------------------------------------------
INSERT INTO sp_nohin.MS_SYS_PRAM (I_TYPE, I_KEY_WD, I_KEY_NUM, I_VALUE_NUMBER) VALUES ('06', '症例情報入力期限日オフセット', 0, 10);

-- -------------------------------------------------------------------------------------------------
-- CASE 01: 正常系
-- 目的: 患者ID登録が正常に完了するケース
-- -------------------------------------------------------------------------------------------------
-- 販売実績データ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_NB_SYHCD) VALUES ('B01', 'K01', 'D000001', '01', '20251023', '20251023', 'TOK01', 'NB01');
-- 紐付け対象の納品可否判断情報 (納品可 & 未紐付け)
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_TOK_COD, I_NB_SYHCD_NEW, I_NOHIN_KAHI_HANDAN_KEKKA, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS) VALUES ('a3c4a952-268d-446c-88d8-2e5a35b8258c', 'PATIENT01', 'TOK01', 'NB01', '1', '0');

-- -------------------------------------------------------------------------------------------------
-- CASE 12: 異常系 - 患者IDは存在するが、得意先コードが販売実績と不一致
-- 目的: checkPatientIdTokCod() でエラーになるケース
-- -------------------------------------------------------------------------------------------------
-- 販売実績データ (得意先コード: TOK02_W)
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_NB_SYHCD) VALUES ('B02', 'K02', 'D000002', '01', '20251023', '20251023', 'TOK02_W', 'NB02');
-- 納品可否判断情報 (得意先コード: TOK02_C)
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_TOK_COD, I_NB_SYHCD_NEW, I_NOHIN_KAHI_HANDAN_KEKKA, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS) VALUES ('b3c4a952-268d-446c-88d8-2e5a35b8258d', 'PATIENT02', 'TOK02_C', 'NB02', '1', '0');

-- -------------------------------------------------------------------------------------------------
-- CASE 13: 異常系 - 紐付け対象が既に紐付け済み
-- 目的: searchNohinkahiJohoId() の結果が0件になり、404エラーになるケース
-- -------------------------------------------------------------------------------------------------
-- 販売実績データ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_NB_SYHCD) VALUES ('B03', 'K03', 'D000003', '01', '20251023', '20251023', 'TOK03', 'NB03');
-- 納品可否判断情報 (ステータスが「紐付け済み」)
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_TOK_COD, I_NB_SYHCD_NEW, I_NOHIN_KAHI_HANDAN_KEKKA, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS) VALUES ('c3c4a952-268d-446c-88d8-2e5a35b8258e', 'PATIENT03', 'TOK03', 'NB03', '1', '1');

-- -------------------------------------------------------------------------------------------------
-- CASE 14: 異常系 - 紐付け対象の候補が複数存在する
-- 目的: searchNohinkahiJohoId() の結果が2件になり、404エラーになるケース
-- -------------------------------------------------------------------------------------------------
-- 販売実績データ
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_NB_SYHCD) VALUES ('B04', 'K04', 'D000004', '01', '20251023', '20251023', 'TOK04', 'NB04');
-- 紐付け可能な納品可否判断情報が2件
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_TOK_COD, I_NB_SYHCD_NEW, I_NOHIN_KAHI_HANDAN_KEKKA, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS) VALUES ('d3c4a952-268d-446c-88d8-2e5a35b8258f', 'PATIENT04', 'TOK04', 'NB04', '1', '0');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_TOK_COD, I_NB_SYHCD_NEW, I_NOHIN_KAHI_HANDAN_KEKKA, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS) VALUES ('e3c4a952-268d-446c-88d8-2e5a35b8258a', 'PATIENT04', 'TOK04', 'NB04', '1', '0');

