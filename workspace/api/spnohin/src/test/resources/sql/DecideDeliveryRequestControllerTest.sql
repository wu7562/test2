-- DecideDeliveryRequestControllerTest.sql（SQL Server版）
-- 本SQLは、他テストに依存せず単独で実行可能な状態とするため、
-- スキーマ作成、テーブル再作成、初期データ投入をすべて含む。

-- 1) スキーマ作成（存在しない場合のみ作成）
IF SCHEMA_ID('sp_nohin') IS NULL EXEC('CREATE SCHEMA sp_nohin');

-- 2) 同名シノニムの削除（存在する場合のみ削除）
IF OBJECT_ID(N'dbo.TR_SP_CHUMON', N'SN') IS NOT NULL
    DROP SYNONYM dbo.TR_SP_CHUMON;

-- 3) 既存テーブルの削除（存在する場合のみ削除）
IF OBJECT_ID(N'sp_nohin.TR_SP_CHUMON', N'U') IS NOT NULL
    DROP TABLE sp_nohin.TR_SP_CHUMON;

-- 4) テーブル作成
CREATE TABLE sp_nohin.TR_SP_CHUMON (
    I_NOHINKAHI_JOHO_ID       VARCHAR(36)  NOT NULL,       -- 主キー（UUID）
    I_KIKAKU_ID               NUMERIC(5,0) NOT NULL,       -- 企画ID
    I_KNJJH_ID                NVARCHAR(64) NOT NULL,       -- 患者ID
    I_TOK_COD                 NVARCHAR(32) NOT NULL,       -- 得意先コード
    I_TRK_YMD                 DATETIME2(0) NOT NULL,       -- 登録日時
    I_TRK_ID                  NVARCHAR(64) NOT NULL,       -- 登録者ID
    I_KSN_YMD                 DATETIME2(0) NULL,           -- 更新日時
    I_KSN_ID                  NVARCHAR(64) NULL,           -- 更新者ID
    I_NOHIN_KAHI_HANDAN_KEKKA INT          NOT NULL,       -- 納品可否判断結果（0:未判断,1:納品可,2:差し戻し）
    I_IRAISAKIHENO_RENRAKU    NVARCHAR(400) NULL,          -- 依頼先への連絡
    CONSTRAINT PK_TR_SP_CHUMON PRIMARY KEY (I_NOHINKAHI_JOHO_ID)
);

-- 5) シノニム作成（dbo.TR_SP_CHUMON → sp_nohin.TR_SP_CHUMON）
CREATE SYNONYM dbo.TR_SP_CHUMON FOR sp_nohin.TR_SP_CHUMON;

-- 6) 初期データ投入（未判断＝0、未更新、操作者・プロジェクト一致）
INSERT INTO sp_nohin.TR_SP_CHUMON (
    I_NOHINKAHI_JOHO_ID,
    I_KIKAKU_ID,              -- = Token.projectId（12345）
    I_KNJJH_ID,
    I_TOK_COD,
    I_TRK_YMD,
    I_TRK_ID,                 -- = Token.userId（TEST_USER）
    I_KSN_YMD, I_KSN_ID,
    I_NOHIN_KAHI_HANDAN_KEKKA,
    I_IRAISAKIHENO_RENRAKU
) VALUES (
    '00000000-0000-0000-0000-000000000001',
    12345,
    N'PATIENT-DECIDE',
    N'TOK-DEC',
    '2025-10-08T10:00:00',
    N'TEST_USER',
    NULL, NULL,
    0,
    NULL
);

