-- 1. テスト環境のクリーンアップ
-- -------------------------------------------------------------------------------------------------
DROP TABLE IF EXISTS kanja_id.KANJA_JOHO;
DROP TABLE IF EXISTS sp_nohin.TR_SP_CHUMON;
DROP TABLE IF EXISTS sp_nohin.TR_SP_HANBAI_JISSEKI_INF;
DROP TABLE IF EXISTS sp_nohin.TR_SP_HIS;
DROP TABLE IF EXISTS sp_nohin.MS_SP_KIKAKU_SHOHIN;
DROP TABLE IF EXISTS sp_nohin.MS_SYS_PRAM;
DROP TABLE IF EXISTS nouki_zaiko.MS_AMSDT_SYH_SYS_01;
DROP TABLE IF EXISTS nouki_zaiko.MS_AMTDT_TOK_01;
DROP TABLE IF EXISTS nouki_zaiko.MS_SYN;
DROP FUNCTION IF EXISTS sp_nohin.check_accessible;


-- 2. モック関数とテーブルの作成
-- -------------------------------------------------------------------------------------------------
-- 概要: アクセス制御のテスト(test14)のため、特定の得意先コードに対してアクセス不可(0)を返すモック関数を作成する。
-- 関連テスト: AuthTests.test14_checkAccessible_returnsZero_shouldExcludeRecord
CREATE FUNCTION sp_nohin.check_accessible(@tok_cod VARCHAR(7), @notChangeable VARCHAR(255)) RETURNS INT AS BEGIN RETURN (CASE WHEN @tok_cod = 'T-DENY' THEN 0 ELSE 1 END) END;

-- 概要: Javaテストクラスから参照されるため、実際のテーブル定義と一致させる。
CREATE TABLE kanja_id.KANJA_JOHO ( I_KNJJH_ID NVARCHAR(20) NOT NULL, I_KIKAKU_ID NUMERIC(5) NOT NULL, I_KNJJH_IRYOKIKAN_MEI NVARCHAR(100), I_KNJJH_IRYOKIKAN_DCF NVARCHAR(9), I_SHINRYOKA_MEI NVARCHAR(40), I_ISHI_MEI NVARCHAR(40), I_PT_ID_FOR_HCO NVARCHAR(20), I_KNJJH_INITIAL NVARCHAR(3), I_KNJJH_SEX NVARCHAR(1), I_KNJJH_BIRTHDAY NVARCHAR(8), I_KNJJH_WEIGHT DECIMAL(4,1), I_KENSA_1_MEI NVARCHAR(100), I_KENSA_1_UMU NVARCHAR(1), I_KENSA_2_MEI NVARCHAR(100), I_KENSA_2_UMU NVARCHAR(1), I_SESSHUZUMI_WAKUCHIN_MEI NVARCHAR(100), I_SESSHUZUMI_WAKUCHIN_UMU NVARCHAR(1), I_CHIRYOREKI_MEI NVARCHAR(100), I_CHIRYOREKI_UMU NVARCHAR(1), I_TOYO_SHOHO_START_YMD NVARCHAR(8), I_TOYO_SHOHO_SU NUMERIC(8), I_TOYO_SHOHO_RYO NUMERIC(8), I_BIKO_1 NVARCHAR(256), I_BIKO_2 NVARCHAR(256), I_BIKO_3 NVARCHAR(256), I_BIKO_4 NVARCHAR(256), I_BIKO_5 NVARCHAR(256), I_KNJJH_DLT_YMD NVARCHAR(8), I_TRK_YMD DATETIME NOT NULL, I_TRK_ID NVARCHAR(64) NOT NULL, I_KSN_YMD DATETIME NOT NULL, I_KSN_ID NVARCHAR(64) NOT NULL, PRIMARY KEY (I_KNJJH_ID, I_KIKAKU_ID) );
CREATE TABLE sp_nohin.TR_SP_CHUMON ( I_NOHINKAHI_JOHO_ID VARCHAR(36) NOT NULL PRIMARY KEY, I_KNJJH_ID NVARCHAR(20), I_KIKAKU_ID NUMERIC(5), I_SHOHO_MOTO_IRYOKIKAN_MEI NVARCHAR(100), I_SHOHO_MOTO_DCF_COD NVARCHAR(9), I_SHINRYOKA_MEI NVARCHAR(40), I_ISHI_MEI NVARCHAR(40), I_NB_SYHCD_NEW NVARCHAR(9) NOT NULL, I_JAN_COD NVARCHAR(13) NOT NULL, I_SEIHIN_MEI NVARCHAR(50) NOT NULL, I_KIKAKU_YORYO NVARCHAR(80) NOT NULL, I_TOYO_VIAL_COUNT NUMERIC(9) NOT NULL, I_JUHACHU_YMD NVARCHAR(8), I_KIBO_SHOHO_YOTEI_YMD NVARCHAR(8), I_TOYO_YOTEI_YMD NVARCHAR(8), I_TOK_COD NVARCHAR(7) NOT NULL, I_TOK_RYK_MEI_KJ NVARCHAR(160) NOT NULL, I_SHITEN_TANTO_MEI NVARCHAR(100), I_TOK_TEL_NO NVARCHAR(13), I_TOK_FAX_NO NVARCHAR(13), I_ENDOYUZA_SHISETSU_MEI NVARCHAR(100), I_NOHIN_KAHI_HANDAN_KEKKA NVARCHAR(1) NOT NULL, I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU NVARCHAR(100), I_IRAISAKIHENO_RENRAKU NVARCHAR(256), I_BIKO_1 NVARCHAR(256), I_BIKO_2 NVARCHAR(256), I_BIKO_3 NVARCHAR(256), I_BIKO_4 NVARCHAR(256), I_BIKO_5 NVARCHAR(256), I_TORIKESHI_STATUS NVARCHAR(1) NOT NULL, I_TORIKESHI_SURYO NUMERIC(9) NOT NULL, I_JITSU_SURYO AS (I_TOYO_VIAL_COUNT - I_TORIKESHI_SURYO), I_NOHINKAHI_JOHO_DLT_YMD NVARCHAR(8), I_SP_HANBAIJISSEKI_HIMODUKE_STATUS NVARCHAR(1) NOT NULL, I_EMAIL_SEND_STATUS1 NVARCHAR(1) NOT NULL, I_EMAIL_SEND_STATUS2 NVARCHAR(1) NOT NULL, I_EMAIL_SEND_STATUS3 NVARCHAR(1) NOT NULL, I_TRK_YMD DATETIME NOT NULL, I_TRK_ID NVARCHAR(64) NOT NULL, I_KSN_YMD DATETIME NOT NULL, I_KSN_ID NVARCHAR(64) NOT NULL );
CREATE TABLE sp_nohin.TR_SP_HANBAI_JISSEKI_INF ( I_DPY_BNO CHAR(3) NOT NULL, I_DPY_KNO_GB CHAR(3) NOT NULL, I_DPY_NO CHAR(7) NOT NULL, I_DPY_LNO CHAR(2) NOT NULL, I_DPY_YMD CHAR(8) NOT NULL, I_URIAGE_YMD CHAR(8) NOT NULL, I_TOK_COD CHAR(7), I_TOK_RYK_MEI_KJ CHAR(60) NOT NULL, I_NB_SYHCD CHAR(9), I_JAN_COD CHAR(13), I_HNB_NUM NUMERIC(9), I_NOHINKAHI_JOHO_ID VARCHAR(36), I_KIKAKU_ID NUMERIC(5), I_SP_HENPIN_SURYO NUMERIC(9) NOT NULL, I_JITSU_SURYO AS (I_HNB_NUM - I_SP_HENPIN_SURYO), I_TRK_YMD DATETIME NOT NULL, I_TRK_ID NVARCHAR(64) NOT NULL, I_KSN_YMD DATETIME NOT NULL, I_KSN_ID NVARCHAR(64) NOT NULL, PRIMARY KEY (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD) );
CREATE TABLE sp_nohin.TR_SP_HIS ( I_NOHINKAHI_JOHO_ID VARCHAR(36) NOT NULL PRIMARY KEY, I_TOYO_YMD NVARCHAR(8), I_SHOHO_YMD NVARCHAR(8), I_TOYO_COUNT NUMERIC(8), I_TOYO_VIAL_COUNT NUMERIC(8), I_SHOHO_DAYS NUMERIC(8), I_NEXT_TOYO_YMD NVARCHAR(8), I_FUME_STATUS TINYINT NOT NULL, I_MR_RNRK_ZKU NVARCHAR(256), I_BIKO_1 NVARCHAR(256), I_BIKO_2 NVARCHAR(256), I_BIKO_3 NVARCHAR(256), I_BIKO_4 NVARCHAR(256), I_BIKO_5 NVARCHAR(256), I_USER_ID NVARCHAR(10) NOT NULL, I_TRK_YMD DATETIME NOT NULL, I_TRK_ID NVARCHAR(64) NOT NULL, I_KSN_YMD DATETIME NOT NULL, I_KSN_ID NVARCHAR(64) NOT NULL );
CREATE TABLE sp_nohin.MS_SP_KIKAKU_SHOHIN ( I_KIKAKU_ID INT, I_NB_SYHCD_NEW VARCHAR(9), PRIMARY KEY (I_KIKAKU_ID, I_NB_SYHCD_NEW));
CREATE TABLE sp_nohin.MS_SYS_PRAM ( I_TYPE NVARCHAR(2) NOT NULL, I_KEY_WD VARCHAR(64) NOT NULL, I_KEY_NUM NUMERIC(10) NOT NULL, I_VALUE_CHAR NVARCHAR(4000), I_VALUE_NUMBER NUMERIC(4), PRIMARY KEY (I_TYPE, I_KEY_WD, I_KEY_NUM) );
CREATE TABLE nouki_zaiko.MS_AMSDT_SYH_SYS_01 ( I_NB_SYHCD CHAR(9) PRIMARY KEY, I_SYH_MEI_KNKJ NVARCHAR(50), I_SYH_KKK_YRY_MEI_KNKJ NVARCHAR(80) );
CREATE TABLE nouki_zaiko.MS_AMTDT_TOK_01 ( I_TOK_COD CHAR(7) PRIMARY KEY, I_EGY_TTS_ID CHAR(10) );
CREATE TABLE nouki_zaiko.MS_SYN ( I_USR_ID NVARCHAR(64) PRIMARY KEY, I_SYN_MEI_KJ NVARCHAR(256), I_KSH_NO CHAR(3), I_SZK_BNO_KHS CHAR(3), I_SZK_STN_NO_KHS CHAR(3), I_SZK_KNO_KHS CHAR(3) );


-- 3. 共通マスタデータの投入
-- -------------------------------------------------------------------------------------------------
INSERT INTO sp_nohin.MS_SP_KIKAKU_SHOHIN (I_KIKAKU_ID, I_NB_SYHCD_NEW) VALUES (100, '100000001'), (200, '200000001'), (300, '300000001');
INSERT INTO sp_nohin.MS_SYS_PRAM (I_TYPE, I_KEY_WD, I_KEY_NUM, I_VALUE_CHAR) VALUES ('05', 'SEX', 1, '男性'), ('05', 'SEX', 2, '女性');
INSERT INTO nouki_zaiko.MS_AMSDT_SYH_SYS_01 (I_NB_SYHCD, I_SYH_MEI_KNKJ, I_SYH_KKK_YRY_MEI_KNKJ) VALUES ('100000001', 'テスト製品A', '100mg'), ('200000001', 'テスト製品B', '200mg'), ('300000001', 'テスト製品C', '300mg');
INSERT INTO nouki_zaiko.MS_AMTDT_TOK_01 (I_TOK_COD, I_EGY_TTS_ID) VALUES ('TOK001', 'user'), ('TOK002', 'user-2');
INSERT INTO nouki_zaiko.MS_SYN (I_USR_ID, I_SYN_MEI_KJ, I_KSH_NO, I_SZK_BNO_KHS, I_SZK_STN_NO_KHS, I_SZK_KNO_KHS) VALUES ('user', 'テスト担当者', '111', '222', '333', '444'), ('user-2', '別組織担当者', '555', '666', '777', '888');


-- 4. テストケースごとのデータ投入
-- =================================================================================================

-- -------------------------------------------------------------------------------------------------
-- Pattern 01: 患者情報のみ (LEFT JOINの検証)
-- 検証目的: 他のテーブル(納品可否、販売実績、症例)にデータが存在しない最もシンプルなケース。
--           LEFT JOINにより、関連情報がない項目が正しくNULLまたはデフォルト値になることを確認する。
-- 関連テスト: SpecificationCoverageTests.test98_validateNullFieldsForPartialData_Pattern01
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-01', 100, 'P1', '1', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 02: 患者情報 + 納品可否判断情報 (ステータス: 未判断)
-- 検証目的: 納品可否判断のステータスが「未判断」のデータが正しく取得できることを確認する。
-- 関連テスト: SearchNormalTests.test02_searchByPatientIdStatus (間接的に利用)
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-02', 100, 'P2', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-02', 'PATTERN-02', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK001', '得意先', '0', '0', 0, '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 03: 患者情報 + 納品可否判断情報 (ステータス: 納品可)
-- 検証目的: 納品可否判断のステータスが「納品可」のデータが正しく取得できることを確認する。
-- 関連テスト: SearchNormalTests.test02_searchByPatientIdStatus (間接的に利用)
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-03', 100, 'P3', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-03', 'PATTERN-03', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK001', '得意先', '1', '0', 0, '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 04: 患者情報 + 納品可否判断情報 (ステータス: 差し戻し)
-- 検証目的: 納品可否判断のステータスが「差し戻し」のデータが正しく取得できることを確認する。
-- 関連テスト: SearchNormalTests.test02_searchByPatientIdStatus (間接的に利用)
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-04', 100, 'P4', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-04', 'PATTERN-04', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK001', '得意先', '2', '0', 0, '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 05: 患者情報 + 納品可否判断情報 (削除済み)
-- 検証目的: 納品可否情報が削除済み(`I_NOHINKAHI_JOHO_DLT_YMD` IS NOT NULL)のデータが正しく取得できることを確認する。
-- 関連テスト: SearchNormalTests.test02_searchByPatientIdStatus (間接的に利用)
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-05', 100, 'P5', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_NOHINKAHI_JOHO_DLT_YMD, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-05', 'PATTERN-05', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK001', '得意先', '3', '0', 0, '20251020', '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 06: 販売実績のみ (UNIONの検証)
-- 検証目的: 患者情報と紐付かない販売実績データ。`sts_knjjh_id = 0` または指定なしの場合に、UNION句によって取得されることを確認する。
-- データのポイント: `I_NOHINKAHI_JOHO_ID` が NULL。
-- 関連テスト: SpecificationCoverageTests.test20_dateFilter_appliesToUnion, test25_union_salesOnly_fieldsAreCorrect
-- -------------------------------------------------------------------------------------------------
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B06', 'K06', 'D000006', '01', '20251020', '20251020', 'TOK001', '得意先', '100000001', '1000000000001', 1, NULL, 100, 0, GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 07: 患者情報 + 納品可否 + 販売実績 (症例情報なし)
-- 検証目的: 症例情報(TR_SP_HIS)が存在しないデータ。症例関連の項目がデフォルト値('なし' or NULL)になることを確認する。
-- 関連テスト: SearchNormalTests.test02_searchByPatientIdStatus, test03_searchByCaseStatus
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-07', 100, 'P7', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-07', 'PATTERN-07', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK001', '得意先', '1', '0', 0, '1', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B07', 'K07', 'D000007', '01', '20251021', '20251021', 'TOK001', '得意先', '100000001', '1000000000001', 1, 'UUID-07', 100, 0, GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 08: 全ての関連テーブルにデータを持つ完全なレコード
-- 検証目的: 全ての関連テーブルにデータが存在するケース。レスポンス全項目のマッピングが正しいかを確認するためのベースデータ。
-- 関連テスト: SpecificationCoverageTests.test99_responseAllFields, AuthTests.*, SearchNormalTests.test04_searchWithAllFilters など多数
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_IRYOKIKAN_MEI, I_KNJJH_IRYOKIKAN_DCF, I_SHINRYOKA_MEI, I_ISHI_MEI, I_PT_ID_FOR_HCO, I_KNJJH_INITIAL, I_KNJJH_SEX, I_KNJJH_BIRTHDAY, I_KNJJH_WEIGHT, I_KENSA_1_MEI, I_KENSA_1_UMU, I_KENSA_2_MEI, I_KENSA_2_UMU, I_SESSHUZUMI_WAKUCHIN_MEI, I_SESSHUZUMI_WAKUCHIN_UMU, I_CHIRYOREKI_MEI, I_CHIRYOREKI_UMU, I_TOYO_SHOHO_START_YMD, I_TOYO_SHOHO_SU, I_TOYO_SHOHO_RYO, I_BIKO_1, I_BIKO_2, I_BIKO_3, I_BIKO_4, I_BIKO_5, I_KNJJH_DLT_YMD, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-08', 200, 'テスト医療機関', 'DCF001', 'テスト診療科', 'テスト医師', 'HCO-ID-01', 'P8', '1', '19800101', 65.5, '検査1', '1', '検査2', '0', 'ワクチンA', '1', '治療歴B', '1', '20250110', 5, 15, '患者備考1', '患者備考2', '患者備考3', '患者備考4', '患者備考5', '20251231', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_SHOHO_MOTO_IRYOKIKAN_MEI, I_SHOHO_MOTO_DCF_COD, I_SHINRYOKA_MEI, I_ISHI_MEI, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_JUHACHU_YMD, I_KIBO_SHOHO_YOTEI_YMD, I_TOYO_YOTEI_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_SHITEN_TANTO_MEI, I_TOK_TEL_NO, I_TOK_FAX_NO, I_ENDOYUZA_SHISETSU_MEI, I_NOHIN_KAHI_HANDAN_KEKKA, I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU, I_IRAISAKIHENO_RENRAKU, I_BIKO_1, I_BIKO_2, I_BIKO_3, I_BIKO_4, I_BIKO_5, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_NOHINKAHI_JOHO_DLT_YMD, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-08', 'PATTERN-08', 200, '処方元医療機関名', 'DCF002', '処方元診療科', '処方元医師', '200000001', '2000000000001', 'テスト製品B', '200mg', 10, '20251013', '20251014', '20251015', 'TOK002', '別組織得意先', '支店担当者名', '03-1234-5678', '03-1234-5679', 'エンドユーザー施設', '1', '可否判断補足', '依頼先への連絡事項', '納品備考1', '納品備考2', '納品備考3', '納品備考4', '納品備考5', '0', 0, '20251230', '1', '2', '2', '2', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B08', 'K08', 'D000008', '01', '20251023', '20251023', 'TOK002', '別組織得意先', '200000001', '2000000000001', 10, 'UUID-08', 200, 0, GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HIS (I_NOHINKAHI_JOHO_ID, I_TOYO_YMD, I_SHOHO_YMD, I_TOYO_COUNT, I_TOYO_VIAL_COUNT, I_SHOHO_DAYS, I_NEXT_TOYO_YMD, I_FUME_STATUS, I_MR_RNRK_ZKU, I_BIKO_1, I_BIKO_2, I_BIKO_3, I_BIKO_4, I_BIKO_5, I_USER_ID, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-08', '20251020', '20251019', 3, 8, 7, '20251120', 0, 'MRへの連絡事項', '症例備考1', '症例備考2', '症例備考3', '症例備考4', '症例備考5', 'user-2', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 14: アクセス制御の検証用
-- 検証目的: check_accessible関数によってレコードが除外されることを確認する。
-- データのポイント: 得意先コードを 'T-DENY' に設定。これによりモック関数が0(アクセス不可)を返す。
-- 関連テスト: AuthTests.test14_checkAccessible_returnsZero_shouldExcludeRecord
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-14', 200, 'P14', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-14', 'PATTERN-14', 200, '200000001', '2000000000001', '製品B', '規格B', 1, 'T-DENY', 'アクセス拒否得意先', '1', '0', 0, '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO nouki_zaiko.MS_AMTDT_TOK_01 (I_TOK_COD, I_EGY_TTS_ID) VALUES ('T-DENY', 'user');

-- -------------------------------------------------------------------------------------------------
-- Pattern 15: CASE式の検証用 (得意先コードの優先順位)
-- 検証目的: 販売実績がある場合、CASE式によって販売実績テーブルの得意先コードが優先して選択されることを確認する。
-- データのポイント: TR_SP_CHUMON.I_TOK_COD = 'TOK15A', TR_SP_HANBAI_JISSEKI_INF.I_TOK_COD = 'TOK15B'。結果は 'TOK15B' を期待。
-- 関連テスト: SpecificationCoverageTests.test15_caseWhenSalesExist_tokCodFromSalesTotal
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-15', 100, 'P15', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-15', 'PATTERN-15', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK15A', '得意先A', '1', '0', 0, '1', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B15', 'K15', 'D000015', '01', '20251027', '20251027', 'TOK15B', '得意先B', '100000001', '1000000000001', 1, 'UUID-15', 100, 0, GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO nouki_zaiko.MS_AMTDT_TOK_01 (I_TOK_COD, I_EGY_TTS_ID) VALUES ('TOK15A', 'user'), ('TOK15B', 'user');

-- -------------------------------------------------------------------------------------------------
-- Pattern 16: CASE式の検証用 (不明フラグのビット演算)
-- 検証目的: TR_SP_HIS.I_FUME_STATUS のビット演算を用いたCASE式が正しく評価されることを確認する。
-- データのポイント: I_FUME_STATUS = 11 (バイナリ:1011)。`1(処方日), 2(投与日), 8(次回処方予定日)` のフラグがON。
-- 関連テスト: SpecificationCoverageTests.test16_caseFumeStatus_shouldBeFumeiAri
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-16', 200, 'P16', '2', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-16', 'PATTERN-16', 200, '200000001', '2000000000001', '製品B', '規格B', 1, 'TOK001', '得意先', '1', '0', 0, '1', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B16', 'K16', 'D000016', '01', '20251028', '20251028', 'TOK001', '得意先', '200000001', '2000000000001', 1, 'UUID-16', 200, 0, GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HIS (I_NOHINKAHI_JOHO_ID, I_TOYO_YMD, I_SHOHO_YMD, I_TOYO_COUNT, I_TOYO_VIAL_COUNT, I_SHOHO_DAYS, I_NEXT_TOYO_YMD, I_FUME_STATUS, I_MR_RNRK_ZKU, I_BIKO_1, I_BIKO_2, I_BIKO_3, I_BIKO_4, I_BIKO_5, I_USER_ID, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-16', '20251028', '20251028', 1, 1, 1, '20251128', 11, 'FUME_STATUS test', '', '', '', '', '', 'user', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 95: 分納 (1注文に複数販売実績) のケース
-- 検証目的: 1つの納品可否情報に複数の販売実績が紐づく(分納)場合に、サブクエリで数量が正しく合計(SUM)されることを確認する。
--           また、複数伝票のため伝票番号がNULLになることも確認する。
-- データのポイント: 'UUID-95' に紐づく販売実績が2件(数量5と10)。合計数量15を期待。
-- 関連テスト: SpecificationCoverageTests.test10_sumSalesTotal_forSplitDelivery, test18_splitDelivery_shouldNullifyDpyNo
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-95', 300, 'P95', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-95', 'PATTERN-95', 300, '300000001', '3000000000001', '製品C', '規格C', 15, 'TOK001', '得意先', '1', '0', 0, '1', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B95', 'K01', 'D000095', '01', '20251025', '20251025', 'TOK001', '得意先', '300000001', '3000000000001', 5, 'UUID-95', 300, 0, GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_HANBAI_JISSEKI_INF (I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NB_SYHCD, I_JAN_COD, I_HNB_NUM, I_NOHINKAHI_JOHO_ID, I_KIKAKU_ID, I_SP_HENPIN_SURYO, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('B95', 'K02', 'D000096', '01', '20251026', '20251026', 'TOK001', '得意先', '300000001', '3000000000001', 10, 'UUID-95', 300, 0, GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 96: 多段LEFT JOINの検証用
-- 検証目的: 中間テーブル(得意先マスタ)との結合に失敗しても、LEFT JOINのためレコードが除外されないことを確認する。
-- データのポイント: TR_SP_CHUMON.I_TOK_COD = 'TOK999'。このコードは MS_AMTDT_TOK_01 に存在しない。
-- 関連テスト: SpecificationCoverageTests.test96_chainedLeftJoin_shouldPropagateNulls
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-96', 100, 'P96', '1', GETDATE(), 'test', GETDATE(), 'test');
INSERT INTO sp_nohin.TR_SP_CHUMON (I_NOHINKAHI_JOHO_ID, I_KNJJH_ID, I_KIKAKU_ID, I_NB_SYHCD_NEW, I_JAN_COD, I_SEIHIN_MEI, I_KIKAKU_YORYO, I_TOYO_VIAL_COUNT, I_TOK_COD, I_TOK_RYK_MEI_KJ, I_NOHIN_KAHI_HANDAN_KEKKA, I_TORIKESHI_STATUS, I_TORIKESHI_SURYO, I_SP_HANBAIJISSEKI_HIMODUKE_STATUS, I_EMAIL_SEND_STATUS1, I_EMAIL_SEND_STATUS2, I_EMAIL_SEND_STATUS3, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('UUID-96', 'PATTERN-96', 100, '100000001', '1000000000001', '製品', '規格', 1, 'TOK999', '存在しない得意先', '1', '0', 0, '0', '0', '0', '0', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 97: INNER JOINの検証用
-- 検証目的: マスタ(性別)に存在しないコードを持つレコードが、INNER JOINによって結果から除外されることを確認する。
-- データのポイント: KANJA_JOHO.I_KNJJH_SEX = '9'。このコードは MS_SYS_PRAM に存在しない。
-- 関連テスト: SpecificationCoverageTests.test97_innerJoinFilter_shouldExcludeRecordsWhenNotMatched
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_INITIAL, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-97', 100, 'P97', '9', GETDATE(), 'test', GETDATE(), 'test');

-- -------------------------------------------------------------------------------------------------
-- Pattern 99: CSVエスケープ処理の検証用
-- 検証目的: データに含まれるカンマとダブルクォートが、CSV仕様に従い正しくエスケープされることを確認する。
-- データのポイント: 医療機関名にカンマ、備考にダブルクォートを含む。
-- -------------------------------------------------------------------------------------------------
INSERT INTO kanja_id.KANJA_JOHO (I_KNJJH_ID, I_KIKAKU_ID, I_KNJJH_IRYOKIKAN_MEI, I_BIKO_1, I_KNJJH_SEX, I_TRK_YMD, I_TRK_ID, I_KSN_YMD, I_KSN_ID) VALUES ('PATTERN-99', 100, 'テスト医療機関,カンマ入り', '備考に"ダブルクォート"と改行
次の行', '1', GETDATE(), 'test', GETDATE(), 'test');