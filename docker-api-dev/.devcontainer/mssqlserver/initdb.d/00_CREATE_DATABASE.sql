-- データベースが存在しない場合に作成
IF DB_ID(N'sp_nohin') IS NULL
BEGIN
    CREATE DATABASE [sp_nohin];
END
GO

-- データベースのコンテキストを使用
USE [sp_nohin];
GO

  -- インデックス作成などで必要となる設定をONにする
  SET QUOTED_IDENTIFIER ON;

/* =========================================
   スキーマ作成（存在しない場合のみ作成）
   追加するスキーマ:
     - kanja_id
     - sp_nohin
     - shohomoto_info
     - nouki_zaiko
   ========================================= */

IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'kanja_id')
    EXEC(N'CREATE SCHEMA [kanja_id] AUTHORIZATION [dbo]');

IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'sp_nohin')
    EXEC(N'CREATE SCHEMA [sp_nohin] AUTHORIZATION [dbo]');

IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'shohomoto_info')
    EXEC(N'CREATE SCHEMA [shohomoto_info] AUTHORIZATION [dbo]');

IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'nouki_zaiko')
    EXEC(N'CREATE SCHEMA [nouki_zaiko] AUTHORIZATION [dbo]');

IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'teian')
    EXEC(N'CREATE SCHEMA [teian] AUTHORIZATION [dbo]');
GO


/* --------------------------------------------------------------------
Name    : ローカル(日本)時間取得関数(ストアド関数)
Created : 2023/06/29 by 橋本
Updated : 
Remarks :
------------------------------------------------------------------- */
CREATE OR ALTER FUNCTION [teian].[func_get_DATETIME_JST] () 
RETURNS datetime 
AS 
BEGIN
/* UTCより9時間ずらす */
RETURN DATEADD(HOUR, 9, GETUTCDATE())
;

END

GO

/*
===============================================================================
Function Name : sp_nohin.check_accessible
Author        : 高嵩
Created Date  : 2025-09-11
Last Updated  : 2025-09-12
Description   : 
  得意先コード(@tokuisaki_cd)と所属リスト(@syozoku_list)を基に、
  ユーザーが当該得意先にアクセス可能かどうかを判定する関数。

Parameters    :
  @tokuisaki_cd NVARCHAR(20)  - 得意先コード
  @syozoku_list NVARCHAR(200) - 所属情報（会社,営業部,支店,課,担当）

Return Value  :
  BIT (1 = アクセス可, 0 = アクセス不可)

Remarks       :
  - 所属リストが NULL または空文字の場合は制約なし (1 を返却)。
  - JSON 変換で 5 段階（会社/営業部/支店/課/担当）を分解。
  - nouki_zaiko.MS_AMSDT_TOK_01, nouki_zaiko.MS_SYN を参照。
===============================================================================
*/

-- アクセス可否判定用 Function
CREATE OR ALTER FUNCTION sp_nohin.check_accessible
(
    @tokuisaki_cd NVARCHAR(20),      -- 得意先コード
    @syozoku_list NVARCHAR(200)      -- 所属リスト '会社,営業部,支店,課,担当(userId)'
)
RETURNS BIT
AS
BEGIN
    -- ① 所属リストが NULL または空文字なら、制約なしとして 1 を返す
    IF @syozoku_list IS NULL OR LTRIM(RTRIM(@syozoku_list)) = N'' RETURN 1;

    -- ② 所属リストを JSON 配列に変換（"," 区切り → ["A","B",...] 形式）
    DECLARE @json NVARCHAR(800) =
        N'["' + REPLACE(REPLACE(LTRIM(RTRIM(@syozoku_list)), '"', '\"'), N',', N'","') + N'"]';

    -- ③ 各要素を変数に展開
    DECLARE @kaisyacd NVARCHAR(20),  -- 会社コード
            @egb NVARCHAR(20),       -- 営業部コード
            @shiten NVARCHAR(20),    -- 支店コード
            @ka NVARCHAR(20),        -- 課コード
            @td NVARCHAR(64);        -- 担当ユーザーID

    SELECT
      @kaisyacd = NULLIF(LTRIM(RTRIM(MAX(CASE [key] WHEN 0 THEN value END))), N''), -- 0: 会社
      @egb      = NULLIF(LTRIM(RTRIM(MAX(CASE [key] WHEN 1 THEN value END))), N''), -- 1: 営業部
      @shiten   = NULLIF(LTRIM(RTRIM(MAX(CASE [key] WHEN 2 THEN value END))), N''), -- 2: 支店
      @ka       = NULLIF(LTRIM(RTRIM(MAX(CASE [key] WHEN 3 THEN value END))), N''), -- 3: 課
      @td       = NULLIF(LTRIM(RTRIM(MAX(CASE [key] WHEN 4 THEN value END))), N'')  -- 4: 担当
    FROM OPENJSON(@json);

    -- ④ 条件一致するレコードが存在するかチェック
    RETURN CASE WHEN EXISTS (
        SELECT 1
        FROM nouki_zaiko.MS_AMTDT_TOK_01 AS T   -- 得意先マスタ
        JOIN nouki_zaiko.MS_SYN AS S            -- ユーザー所属マスタ
          ON S.I_USR_ID = T.I_EGY_TTS_ID
        WHERE T.I_TOK_COD = @tokuisaki_cd
          AND (@td       IS NULL OR S.I_USR_ID         = @td)        -- 担当一致
          AND (@kaisyacd IS NULL OR S.I_KSH_NO         = @kaisyacd)  -- 会社一致
          AND (@egb      IS NULL OR S.I_SZK_BNO_KHS    = @egb)       -- 営業部一致
          AND (@shiten   IS NULL OR S.I_SZK_STN_NO_KHS = @shiten)    -- 支店一致
          AND (@ka       IS NULL OR S.I_SZK_KNO_KHS    = @ka)        -- 課一致
    ) THEN 1 ELSE 0 END;
END

GO


-- 患者情報
CREATE TABLE kanja_id.KANJA_JOHO (
    I_KNJJH_ID NVARCHAR(20)  NOT NULL
    ,I_KIKAKU_ID NUMERIC(5)  NOT NULL
    ,I_KNJJH_IRYOKIKAN_MEI NVARCHAR(100) 
    ,I_KNJJH_IRYOKIKAN_DCF NVARCHAR(9) 
    ,I_SHINRYOKA_MEI NVARCHAR(40) 
    ,I_ISHI_MEI NVARCHAR(40) 
    ,I_PT_ID_FOR_HCO NVARCHAR(20) 
    ,I_KNJJH_INITIAL NVARCHAR(3) 
    ,I_KNJJH_SEX NVARCHAR(1) 
    ,I_KNJJH_BIRTHDAY NVARCHAR(8) 
    ,I_KNJJH_WEIGHT DECIMAL(4,1) 
    ,I_KENSA_1_MEI NVARCHAR(100) 
    ,I_KENSA_1_UMU NVARCHAR(1) 
    ,I_KENSA_2_MEI NVARCHAR(100) 
    ,I_KENSA_2_UMU NVARCHAR(1) 
    ,I_SESSHUZUMI_WAKUCHIN_MEI NVARCHAR(100) 
    ,I_SESSHUZUMI_WAKUCHIN_UMU NVARCHAR(1) 
    ,I_CHIRYOREKI_MEI NVARCHAR(100) 
    ,I_CHIRYOREKI_UMU NVARCHAR(1) 
    ,I_TOYO_SHOHO_START_YMD NVARCHAR(8) 
    ,I_TOYO_SHOHO_SU NUMERIC(8) 
    ,I_TOYO_SHOHO_RYO NUMERIC(8) 
    ,I_BIKO_1 NVARCHAR(256) 
    ,I_BIKO_2 NVARCHAR(256) 
    ,I_BIKO_3 NVARCHAR(256) 
    ,I_BIKO_4 NVARCHAR(256) 
    ,I_BIKO_5 NVARCHAR(256) 
    ,I_KNJJH_DLT_YMD NVARCHAR(8)  DEFAULT NULL
    ,I_TRK_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_TRK_ID NVARCHAR(64)  NOT NULL
    ,I_KSN_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_KSN_ID NVARCHAR(64)  NOT NULL
    ,CONSTRAINT PK_KANJA_JOHO PRIMARY KEY(I_KNJJH_ID, I_KIKAKU_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者情報'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医療機関名'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_IRYOKIKAN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医療機関DCFコード'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_IRYOKIKAN_DCF';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科名'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_SHINRYOKA_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医師名'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_ISHI_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'院内識別番号'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_PT_ID_FOR_HCO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者イニシャル'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_INITIAL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'性別'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_SEX';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'生年月日'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_BIRTHDAY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'体重'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_WEIGHT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査名①'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KENSA_1_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査名①有無'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KENSA_1_UMU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査名②'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KENSA_2_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査名②有無'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KENSA_2_UMU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'接種済ワクチン'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_SESSHUZUMI_WAKUCHIN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'接種済ワクチン有無'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_SESSHUZUMI_WAKUCHIN_UMU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'治療歴'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_CHIRYOREKI_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'治療歴有無'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_CHIRYOREKI_UMU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）開始予定日'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_SHOHO_START_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）数'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_SHOHO_SU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）量'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_SHOHO_RYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考１'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考２'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考３'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考４'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_4';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考５'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_5';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID削除日'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_DLT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録者'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新者'
,@level0type=N'SCHEMA'
,@level0name=N'kanja_id'
,@level1type=N'TABLE'
,@level1name=N'KANJA_JOHO'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_ID';
-- 納品可否判断情報
CREATE TABLE sp_nohin.TR_SP_CHUMON (
    I_NOHINKAHI_JOHO_ID UNIQUEIDENTIFIER  NOT NULL DEFAULT NEWID()
    ,I_KNJJH_ID NVARCHAR(20)  NOT NULL
    ,I_KIKAKU_ID NUMERIC(5)  NOT NULL
    ,I_SHOHO_MOTO_IRYOKIKAN_MEI NVARCHAR(100) 
    ,I_SHOHO_MOTO_DCF_COD NVARCHAR(9) 
    ,I_SHINRYOKA_MEI NVARCHAR(40) 
    ,I_ISHI_MEI NVARCHAR(40) 
    ,I_NB_SYHCD_NEW NVARCHAR(9)  NOT NULL
    ,I_JAN_COD NVARCHAR(13)  NOT NULL
    ,I_SEIHIN_MEI NVARCHAR(50)  NOT NULL
    ,I_KIKAKU_YORYO NVARCHAR(80)  NOT NULL
    ,I_TOYO_VIAL_COUNT NUMERIC(9)  NOT NULL
    ,I_JUHACHU_YMD NVARCHAR(8) 
    ,I_KIBO_SHOHO_YOTEI_YMD NVARCHAR(8) 
    ,I_TOYO_YOTEI_YMD NVARCHAR(8) 
    ,I_TOK_COD NVARCHAR(7)  NOT NULL
    ,I_TOK_RYK_MEI_KJ NVARCHAR(160)  NOT NULL
    ,I_SHITEN_TANTO_MEI NVARCHAR(100) 
    ,I_TOK_TEL_NO NVARCHAR(13) 
    ,I_TOK_FAX_NO NVARCHAR(13) 
    ,I_ENDOYUZA_SHISETSU_MEI NVARCHAR(100) 
    ,I_NOHIN_KAHI_HANDAN_KEKKA NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU NVARCHAR(100) 
    ,I_IRAISAKIHENO_RENRAKU NVARCHAR(256) 
    ,I_BIKO_1 NVARCHAR(256) 
    ,I_BIKO_2 NVARCHAR(256) 
    ,I_BIKO_3 NVARCHAR(256) 
    ,I_BIKO_4 NVARCHAR(256) 
    ,I_BIKO_5 NVARCHAR(256) 
    ,I_TORIKESHI_STATUS NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_TORIKESHI_SURYO NUMERIC(9)  NOT NULL DEFAULT 0
    ,I_JITSU_SURYO AS I_TOYO_VIAL_COUNT - I_TORIKESHI_SURYO 
    ,I_NOHINKAHI_JOHO_DLT_YMD NVARCHAR(8)  DEFAULT NULL
    ,I_SP_HANBAIJISSEKI_HIMODUKE_STATUS NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_STATUS1 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_STATUS2 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_STATUS3 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_TRK_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_TRK_ID NVARCHAR(64)  NOT NULL
    ,I_KSN_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_KSN_ID NVARCHAR(64)  NOT NULL
    ,CONSTRAINT PK_TR_SP_CHUMON PRIMARY KEY(I_NOHINKAHI_JOHO_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断情報'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断情報内部ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHINKAHI_JOHO_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJJH_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'処方元医療機関名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SHOHO_MOTO_IRYOKIKAN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'処方元医療機関DCFコード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SHOHO_MOTO_DCF_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SHINRYOKA_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医師名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_ISHI_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JANコード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_JAN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製品名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SEIHIN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'規格/容量'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_YORYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'注文数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_VIAL_COUNT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'受発注日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_JUHACHU_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品予定日（希望納期）'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KIBO_SHOHO_YOTEI_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）予定日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_YOTEI_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品先得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品先施設名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'スズケン支店名・担当者名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SHITEN_TANTO_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_TEL_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'FAX番号'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_FAX_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'エンドユーザー施設名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_ENDOYUZA_SHISETSU_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断結果'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHIN_KAHI_HANDAN_KEKKA';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'可否判断における補足'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'依頼先への連絡'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_IRAISAKIHENO_RENRAKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考１'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考２'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考３'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考４'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_4';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考５'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_5';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'受注取消ステータス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TORIKESHI_STATUS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'受注取消数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TORIKESHI_SURYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'注文実数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_JITSU_SURYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否依頼削除日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHINKAHI_JOHO_DLT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'SP品販売実績紐づけ済みステータス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_SP_HANBAIJISSEKI_HIMODUKE_STATUS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'依頼メール送信フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'結果メール送信フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メーカー通知フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_CHUMON'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_ID';
-- SP品販売実績
CREATE TABLE sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_DPY_BNO CHAR(3)  NOT NULL
    ,I_DPY_KNO_GB CHAR(3)  NOT NULL
    ,I_DPY_NO CHAR(7)  NOT NULL
    ,I_DPY_LNO CHAR(2)  NOT NULL
    ,I_DPY_YMD CHAR(8)  NOT NULL
    ,I_URIAGE_YMD CHAR(8)  NOT NULL
    ,I_TOK_COD CHAR(7) 
    ,I_TOK_RYK_MEI_KJ CHAR(60)  NOT NULL
    ,I_TOK_SSK_MEI_KJ_UP CHAR(80) 
    ,I_TOK_SSK_MEI_KJ_LW CHAR(80)  NOT NULL
    ,I_TOK_CNO CHAR(3) 
    ,I_TOK_BNO CHAR(3) 
    ,I_TOK_SNO CHAR(3) 
    ,I_TOK_KNO CHAR(3)  NOT NULL
    ,I_TOK_SNO_NB CHAR(4) 
    ,I_KNO_NB CHAR(4) 
    ,I_EGY_TTS_ID CHAR(10) 
    ,I_HNR_KBN CHAR(1) 
    ,I_HBM_COD CHAR(4) 
    ,I_HBM_NAME CHAR(28) 
    ,I_NB_SYHCD CHAR(9) 
    ,I_TIT_SYHCD CHAR(9) 
    ,I_JAN_COD CHAR(13) 
    ,I_GTIN_COD CHAR(14) 
    ,I_SYH_MEI_KNKJ CHAR(50) 
    ,I_SYH_KKK_YRY_MEI_KNKJ CHAR(40) 
    ,I_HNB_NUM NUMERIC(9) 
    ,I_URIAGE_KBN CHAR(3) 
    ,I_TRK_KBN CHAR(1) 
    ,I_TRK_DPY_BNO CHAR(3) 
    ,I_TRK_DPY_KNO CHAR(3) 
    ,I_TRK_DPY_NO CHAR(7) 
    ,I_TRK_DPY_LNO CHAR(2) 
    ,I_TRK_DPY_YMD CHAR(8) 
    ,I_TRK_DPY_UKBN CHAR(3) 
    ,I_TRK_DPY_UYMD CHAR(8)  NOT NULL
    ,I_NOHINKAHI_JOHO_ID UNIQUEIDENTIFIER 
    ,I_KNJID_INPUT_LIMIT_YMD NVARCHAR(8) 
    ,I_SHOREJOHO_INPUT_LIMIT_YMD NVARCHAR(8) 
    ,I_KIKAKU_ID NUMERIC(5)  NOT NULL
    ,I_EMAIL_SEND_STATUS_1 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_STATUS_2 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EM_KJID_INPUT_LAST_YMD DATETIME 
    ,I_EM_SHRI_INPUT_LAST_YMD DATETIME 
    ,I_SHORE_NYURYOKU_STATUS NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_SP_HENPIN_STATUS NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_SP_HENPIN_SURYO NUMERIC(9) 
    ,I_JITSU_SURYO AS I_HNB_NUM - I_SP_HENPIN_SURYO 
    ,I_TRK_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_TRK_ID NVARCHAR(64)  NOT NULL
    ,I_KSN_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_KSN_ID NVARCHAR(64)  NOT NULL
    ,CONSTRAINT PK_TR_SP_HANBAI_JISSEKI_INF PRIMARY KEY(I_DPY_BNO, I_DPY_KNO_GB, I_DPY_NO, I_DPY_LNO, I_DPY_YMD, I_URIAGE_YMD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'SP品販売実績'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'伝票部No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_DPY_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'伝票課No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_DPY_KNO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'伝票No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_DPY_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'伝票行No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_DPY_LNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'伝票年月日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_DPY_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'売上計上年月日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_URIAGE_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先略名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<上段>'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_UP';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<下段>'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_LW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_CNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属部No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属支店No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属課No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_KNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属支店No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先所属課No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販路区分'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_HNR_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_NAME';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'統一商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TIT_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JANコード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_JAN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'GTINコード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_GTIN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格容量名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_KKK_YRY_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_NUM';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'売上取引区分'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_URIAGE_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消/発生区分'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票部No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票課No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_KNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票行No.'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_LNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票年月日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票売上取引区分'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_UKBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取消相手伝票売上計上年月日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_DPY_UYMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断情報内部ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHINKAHI_JOHO_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID入力期限日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNJID_INPUT_LIMIT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例情報入力期限日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SHOREJOHO_INPUT_LIMIT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID入力メール送信フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS_1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力メール送信フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS_2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID入力指示メール最終送信日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_EM_KJID_INPUT_LAST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力指示メール最終送信日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_EM_SHRI_INPUT_LAST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力状況ステータス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SHORE_NYURYOKU_STATUS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'返品ステータス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SP_HENPIN_STATUS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'返品数量'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_SP_HENPIN_SURYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売実数量'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_JITSU_SURYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HANBAI_JISSEKI_INF'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_ID';

CREATE INDEX I1_TR_SP_HANBAI_JISSEKI_INF ON sp_nohin.TR_SP_HANBAI_JISSEKI_INF (
    I_NOHINKAHI_JOHO_ID
);
-- 症例情報
CREATE TABLE sp_nohin.TR_SP_HIS (
    I_NOHINKAHI_JOHO_ID UNIQUEIDENTIFIER  NOT NULL
    ,I_TOYO_YMD NVARCHAR(8) 
    ,I_SHOHO_YMD NVARCHAR(8) 
    ,I_TOYO_COUNT NUMERIC(8) 
    ,I_TOYO_VIAL_COUNT NUMERIC(8) 
    ,I_SHOHO_DAYS NUMERIC(8) 
    ,I_NEXT_TOYO_YMD NVARCHAR(8) 
    ,I_FUME_STATUS TINYINT  NOT NULL DEFAULT 0
    ,I_MR_RNRK_ZKU NVARCHAR(256) 
    ,I_BIKO_1 NVARCHAR(256) 
    ,I_BIKO_2 NVARCHAR(256) 
    ,I_BIKO_3 NVARCHAR(256) 
    ,I_BIKO_4 NVARCHAR(256) 
    ,I_BIKO_5 NVARCHAR(256) 
    ,I_USER_ID NVARCHAR(10)  NOT NULL
    ,I_EMAIL_SEND_STATUS1 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_STATUS2 NVARCHAR(1)  NOT NULL DEFAULT '0'
    ,I_TRK_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_TRK_ID NVARCHAR(64)  NOT NULL
    ,I_KSN_YMD DATETIME  NOT NULL DEFAULT teian.func_get_DATETIME_JST()
    ,I_KSN_ID NVARCHAR(64)  NOT NULL
    ,CONSTRAINT PK_TR_SP_HIS PRIMARY KEY(I_NOHINKAHI_JOHO_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例情報'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断情報内部ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHINKAHI_JOHO_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'処方日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_SHOHO_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）回数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_COUNT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'投与（処方）量'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOYO_VIAL_COUNT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'処方日数'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_SHOHO_DAYS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'次回投与（処方）予定日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_NEXT_TOYO_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'不明区分'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_FUME_STATUS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MRへの連絡'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_MR_RNRK_ZKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考１'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考２'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考３'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考４'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_4';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'備考５'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_BIKO_5';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール送信フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'次回処方予定通知フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_STATUS2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'TR_SP_HIS'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_ID';

CREATE INDEX I1_TR_SP_HIS ON sp_nohin.TR_SP_HIS (
    I_NEXT_TOYO_YMD
);

CREATE INDEX I2_TR_SP_HIS ON sp_nohin.TR_SP_HIS (
    I_EMAIL_SEND_STATUS1
);

CREATE INDEX I3_TR_SP_HIS ON sp_nohin.TR_SP_HIS (
    I_EMAIL_SEND_STATUS2
);
-- メールテンプレート
CREATE TABLE sp_nohin.MS_EMAIL_TEMPLATE (
    I_FUNCTION_ID NUMERIC(3)
    ,I_FUNCTION_TYPE VARCHAR(32)
    ,I_KIKAKU_ID NUMERIC(5)
    ,I_CONTENT_TYPE NUMERIC(1)
    ,I_MAIL_TYPE NUMERIC(2)
    ,I_CONTENT NVARCHAR(2000)
    ,CONSTRAINT PK_MS_EMAIL_TEMPLATE PRIMARY KEY(I_FUNCTION_ID, I_FUNCTION_TYPE, I_KIKAKU_ID, I_CONTENT_TYPE, I_MAIL_TYPE)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールテンプレート'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール機能ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_FUNCTION_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール送信機能名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_FUNCTION_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'テンプレート種別'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_CONTENT_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール種別'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_MAIL_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'テンプレート'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE'
,@level2type=N'COLUMN'
,@level2name=N'I_CONTENT';
-- メールテンプレートマッピング
CREATE TABLE sp_nohin.MS_EMAIL_TEMPLATE_MAPPING (
    I_FUNCTION_ID NUMERIC(3)
    ,I_PLACEHOLDER NVARCHAR(20)
    ,I_REPLACEMENT_DATASOURCE NVARCHAR(200)
    ,CONSTRAINT PK_MS_EMAIL_TEMPLATE_MAPPING PRIMARY KEY(I_FUNCTION_ID, I_PLACEHOLDER)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールテンプレートマッピング'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE_MAPPING';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール機能ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE_MAPPING'
,@level2type=N'COLUMN'
,@level2name=N'I_FUNCTION_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'プレースホルダ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE_MAPPING'
,@level2type=N'COLUMN'
,@level2name=N'I_PLACEHOLDER';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'置換先パス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_TEMPLATE_MAPPING'
,@level2type=N'COLUMN'
,@level2name=N'I_REPLACEMENT_DATASOURCE';
-- メール送信履歴
CREATE TABLE sp_nohin.MS_EMAIL_HISTORY (
    I_HISTORY_ID BIGINT IDENTITY(1,1)
    ,I_FUNCTION_TYPE VARCHAR(32)
    ,I_KEY_VALUE VARCHAR(36)
    ,I_KIKAKU_ID NUMERIC(5)
    ,I_TO_ADDRESSES VARCHAR(320)
    ,I_CC_ADDRESSES VARCHAR(320)
    ,I_FROM_ADDRESS VARCHAR(320)
    ,I_SEND_YMD DATETIME
    ,I_MAIL_TYPE NVARCHAR(2)
    ,CONSTRAINT PK_MS_EMAIL_HISTORY PRIMARY KEY(I_HISTORY_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール送信履歴'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール送信履歴ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_HISTORY_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'機能名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_FUNCTION_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'送信元レコードキー'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_KEY_VALUE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'送信先アドレス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_TO_ADDRESSES';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'CCアドレス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_ADDRESSES';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'差出人アドレス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_FROM_ADDRESS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'送信日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_SEND_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール種別'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_EMAIL_HISTORY'
,@level2type=N'COLUMN'
,@level2name=N'I_MAIL_TYPE';
-- 患者ID・SP納品システム利用者マスタ
CREATE TABLE sp_nohin.MS_RIYOUSYA (
    I_USER_ID NVARCHAR(64)  NOT NULL
    ,I_ROLE TINYINT  NOT NULL
    ,I_USER_MAIL VARCHAR(64)  NOT NULL
    ,I_YOBI1 VARCHAR(256) 
    ,I_YOBI2 VARCHAR(256) 
    ,I_YOBI3 VARCHAR(256) 
    ,I_KIKAKU_ID_LIST VARCHAR(256) 
    ,I_USER_NAME NVARCHAR(32) 
    ,CONSTRAINT PK_MS_RIYOUSYA PRIMARY KEY(I_USER_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID・SP納品システム利用者マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'利用者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ロール'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_ROLE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'利用者メール'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_MAIL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備１'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_YOBI1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備２'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_YOBI2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備３'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_YOBI3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画IDリスト（カンマ区切り）'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID_LIST';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'利用者名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_RIYOUSYA'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_NAME';
-- MR担当者マスタ
CREATE TABLE sp_nohin.MS_MR_TANTOSHA (
    I_KIKAKU_ID NUMERIC(5)
    ,I_MR_M NVARCHAR(64)
    ,I_SCD NVARCHAR(9)
    ,I_MAIL_TYPE NVARCHAR(1)
    ,I_MR_NM NVARCHAR(32)
    ,I_CC_M1 NVARCHAR(64)
    ,I_CC_M2 NVARCHAR(64)
    ,I_CC_M3 NVARCHAR(64)
    ,I_CC_M4 NVARCHAR(64)
    ,I_CC_M5 NVARCHAR(64)
    ,CONSTRAINT PK_MS_MR_TANTOSHA PRIMARY KEY(I_KIKAKU_ID, I_MR_M, I_SCD, I_MAIL_TYPE)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MR担当者マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MR担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_MR_M';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_SCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メール種別'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_MAIL_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MR担当者名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_MR_NM';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールCC1'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_M1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールCC2'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_M2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールCC3'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_M3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールCC4'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_M4';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールCC5'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_MR_TANTOSHA'
,@level2type=N'COLUMN'
,@level2name=N'I_CC_M5';
-- 独自認証用マスタ
CREATE TABLE sp_nohin.MS_DOKUJI_AUTH (
    I_USER_ID NVARCHAR(64)  NOT NULL
    ,I_KIKAKU_ID NUMERIC(5)  NOT NULL
    ,I_USER_PWD NVARCHAR(1024)  NOT NULL
    ,I_ROLE TINYINT 
    ,I_USER_MAIL VARCHAR(64) 
    ,CONSTRAINT PK_MS_DOKUJI_AUTH PRIMARY KEY(I_USER_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'独自認証用マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'利用者ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ログインパスワード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_PWD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ロール'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH'
,@level2type=N'COLUMN'
,@level2name=N'I_ROLE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールアドレス'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_DOKUJI_AUTH'
,@level2type=N'COLUMN'
,@level2name=N'I_USER_MAIL';
-- SP企画マスタ
CREATE TABLE sp_nohin.MS_SP_KIKAKU (
    I_KIKAKU_ID NUMERIC(5) NOT NULL
    ,I_KIKAKU_MEI NVARCHAR(80) NOT NULL
    ,I_BEG_YMD DATETIME NOT NULL
    ,I_END_YMD DATETIME NOT NULL
    ,I_TRK_YMD DATETIME NOT NULL
    ,I_KSN_YMD DATETIME NOT NULL
    ,I_EMAIL_SEND_YOHI_FLAG_1 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_2 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_3 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_4 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_5 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_6 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_7 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_EMAIL_SEND_YOHI_FLAG_8 NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_NOHINKAHI_HANTE_NIKAIME_JIDO_FLAG NVARCHAR(1) NOT NULL DEFAULT '0'
    ,I_JIKAI_SHOHO_TUTI_OFFSET NUMERIC(2) NOT NULL
    ,CONSTRAINT PK_MS_SP_KIKAKU PRIMARY KEY(I_KIKAKU_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'SP企画マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画名'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'有効期間開始日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_BEG_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'有効期間終了日'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_END_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MR処方メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品完了連絡メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_3';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'次回処方予定メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_4';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判断依頼メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_5';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MS通知メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_6';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'患者ID入力指示メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_7';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'症例入力指示メール通知送信要否フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_EMAIL_SEND_YOHI_FLAG_8';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品可否判定自動フラグ（2回目）'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHINKAHI_HANTE_NIKAIME_JIDO_FLAG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'次回処方予定日通知日オフセット'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU'
,@level2type=N'COLUMN'
,@level2name=N'I_JIKAI_SHOHO_TUTI_OFFSET';
-- SP企画項目管理マスタ
CREATE TABLE sp_nohin.MS_SYS_INPUT_CONTROL (
    I_KIKAKU_ID NUMERIC(5) NOT NULL
    ,I_GAMEN_ID NVARCHAR(100) NOT NULL
    ,I_KOMOKU_ID NVARCHAR(200) NOT NULL
    ,I_IS_INPUT_ENABLED BIT DEFAULT 1
    ,CONSTRAINT PK_MS_SYS_INPUT_CONTROL PRIMARY KEY(I_KIKAKU_ID, I_GAMEN_ID, I_KOMOKU_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'SP企画項目管理マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_INPUT_CONTROL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_INPUT_CONTROL'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'画面ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_INPUT_CONTROL'
,@level2type=N'COLUMN'
,@level2name=N'I_GAMEN_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'項目ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_INPUT_CONTROL'
,@level2type=N'COLUMN'
,@level2name=N'I_KOMOKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'入力項目非表示フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_INPUT_CONTROL'
,@level2type=N'COLUMN'
,@level2name=N'I_IS_INPUT_ENABLED';
-- システム設定
CREATE TABLE sp_nohin.MS_SYS_PRAM (
    I_TYPE NVARCHAR(2) NOT NULL
    ,I_KEY_WD VARCHAR(64) NOT NULL DEFAULT ' '
    ,I_KEY_NUM NUMERIC(10) NOT NULL DEFAULT 0
    ,I_VALUE_CHAR NVARCHAR(4000)
    ,I_VALUE_NUMBER NUMERIC(4)
    ,I_TRK_YMD DATETIME NOT NULL
    ,I_TRK_ID NVARCHAR(254) NOT NULL
    ,I_KSN_YMD DATETIME
    ,I_KSN_ID NVARCHAR(254)
    ,CONSTRAINT PK_MS_SYS_PRAM PRIMARY KEY(I_TYPE, I_KEY_WD, I_KEY_NUM)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'システム設定'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'種別'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_TYPE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'キーワード'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_KEY_WD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'キー_数字'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_KEY_NUM';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'値_文字'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_VALUE_CHAR';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'値_数字'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_VALUE_NUMBER';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新者'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SYS_PRAM'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_ID';
-- SP企画商品マスタ
CREATE TABLE sp_nohin.MS_SP_KIKAKU_SHOHIN (
    I_KIKAKU_ID NUMERIC(5)
    ,I_NB_SYHCD_NEW NVARCHAR(9)
    ,I_TRK_YMD DATETIME
    ,I_KSN_YMD DATETIME
    ,CONSTRAINT PK_MS_SP_KIKAKU_SHOHIN PRIMARY KEY(I_KIKAKU_ID, I_NB_SYHCD_NEW)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'SP企画商品マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU_SHOHIN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'企画ID'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU_SHOHIN'
,@level2type=N'COLUMN'
,@level2name=N'I_KIKAKU_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード(新コード)'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU_SHOHIN'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU_SHOHIN'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'更新日時'
,@level0type=N'SCHEMA'
,@level0name=N'sp_nohin'
,@level1type=N'TABLE'
,@level1name=N'MS_SP_KIKAKU_SHOHIN'
,@level2type=N'COLUMN'
,@level2name=N'I_KSN_YMD';
-- 商品マスター(システム共通)
CREATE TABLE nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_NB_SYHCD CHAR(9) NOT NULL
    ,I_JAN_COD CHAR(13) NOT NULL
    ,I_TIT_SYHCD CHAR(9) NOT NULL
    ,I_JSY_COD_HBT_KBN CHAR(1) NOT NULL
    ,I_GTIN_COD CHAR(14) NOT NULL
    ,I_NB_SYHCD_GHG CHAR(9) NOT NULL
    ,I_SYH_MEI_KN NVARCHAR(25) NOT NULL
    ,I_KNS_SYH_MEI_KN NVARCHAR(15) NOT NULL
    ,I_SKK_MEI_KN NVARCHAR(10) NOT NULL
    ,I_SYR_MEI_KN NVARCHAR(10) NOT NULL
    ,I_SYH_MEI_KNKJ NVARCHAR(50) NOT NULL
    ,I_SYH_KKK_YRY_MEI_KNKJ NVARCHAR(80) NOT NULL
    ,I_KKK_TNI_MEI_KKJ NVARCHAR(160) NOT NULL
    ,I_SYH_IPN_MEI_K NVARCHAR(50) NOT NULL
    ,I_SYH_IPN_MEI_KJ NVARCHAR(140) NOT NULL
    ,I_SYH_MEI_SSK_KKJ NVARCHAR(240) NOT NULL
    ,I_SYH_KKK_YRY_MEI_SSK_KNKJ NVARCHAR(240) NOT NULL
    ,I_SYH_50_ONJ CHAR(6) NOT NULL
    ,I_SZM_COD_NEW CHAR(4) NOT NULL
    ,I_SZM_COD_OLD CHAR(4) NOT NULL
    ,I_SZM_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HBM_COD_NEW CHAR(4) NOT NULL
    ,I_HBM_COD_OLD CHAR(4) NOT NULL
    ,I_HBM_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HKR_COD_NEW CHAR(4) NOT NULL
    ,I_HKR_COD_OLD CHAR(4) NOT NULL
    ,I_HKR_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_SZR_NEW NUMERIC(5,2) NOT NULL
    ,I_SZR_OLD NUMERIC(5,2) NOT NULL
    ,I_SZR_HNK_YMD CHAR(8) NOT NULL
    ,I_ANT_YKK_COD CHAR(5) NOT NULL
    ,I_IMS_SYHCD CHAR(9) NOT NULL
    ,I_IMS_SYH_GRP_MEI_KNKJ NVARCHAR(18) NOT NULL
    ,I_IMS_COD CHAR(10) NOT NULL
    ,I_IMS_HNB_KSH_MEI_KNKJ NVARCHAR(18) NOT NULL
    ,I_KZN_KJN_SYHCD CHAR(9) NOT NULL
    ,I_KZN_RTS NUMERIC(3,1) NOT NULL
    ,I_HKB_DKY CHAR(1) NOT NULL
    ,I_HKB_YSH CHAR(1) NOT NULL
    ,I_HKB_MYK CHAR(1) NOT NULL
    ,I_HKB_KSZ_GNR CHAR(1) NOT NULL
    ,I_HKB_DGB CHAR(1) NOT NULL
    ,I_HKB_KSY CHAR(1) NOT NULL
    ,I_HKB_STI_IKH CHAR(1) NOT NULL DEFAULT '0'
    ,I_HKB_SKS CHAR(1) NOT NULL
    ,I_HKB_GKY CHAR(1) NOT NULL
    ,I_HKB_ED_CYK CHAR(1) NOT NULL
    ,I_HKB_KD_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_IPN_IRK CHAR(1) NOT NULL
    ,I_HKB_TKT_HSH_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_TKT_IRK CHAR(1) NOT NULL
    ,I_HKB_Y01 CHAR(1) NOT NULL
    ,I_HKB_Y02 CHAR(1) NOT NULL
    ,I_HKB_Y03 CHAR(1) NOT NULL
    ,I_HKB_Y04 CHAR(1) NOT NULL
    ,I_HKB_Y05 CHAR(1) NOT NULL
    ,I_HKB_Y06 CHAR(1) NOT NULL
    ,I_HKB_Y07 CHAR(1) NOT NULL
    ,I_HKB_Y08 CHAR(1) NOT NULL
    ,I_HKB_Y09 CHAR(1) NOT NULL
    ,I_HKB_Y10 CHAR(1) NOT NULL
    ,I_TCK_RSH_HZN CHAR(1) NOT NULL
    ,I_TCK_YRZ CHAR(1) NOT NULL
    ,I_TCK_YRT CHAR(1) NOT NULL
    ,I_TCK_KKB CHAR(1) NOT NULL
    ,I_TCK_YKG CHAR(1) NOT NULL
    ,I_TCK_SHK_HZN CHAR(1) NOT NULL
    ,I_TCK_RYS_HKN CHAR(1) NOT NULL
    ,I_TCK_Y01 CHAR(1) NOT NULL
    ,I_TCK_Y02 CHAR(1) NOT NULL
    ,I_TCK_Y03 CHAR(1) NOT NULL
    ,I_TCK_Y04 CHAR(1) NOT NULL
    ,I_TCK_Y05 CHAR(1) NOT NULL
    ,I_TCK_Y06 CHAR(1) NOT NULL
    ,I_TCK_Y07 CHAR(1) NOT NULL
    ,I_TCK_Y08 CHAR(1) NOT NULL
    ,I_TCK_Y09 CHAR(1) NOT NULL
    ,I_TCK_Y10 CHAR(1) NOT NULL
    ,I_SYHGN_KBN CHAR(1) NOT NULL
    ,I_ZAK_COD CHAR(4) NOT NULL
    ,I_SBT_YRI_KBN CHAR(1) NOT NULL
    ,I_IYH_HYJ_KBN CHAR(1) NOT NULL DEFAULT '0'
    ,I_NCG_KBN CHAR(1) NOT NULL
    ,I_ROT_KCG_FLG CHAR(1) NOT NULL
    ,I_KHH_MRK_FLG CHAR(1) NOT NULL
    ,I_KHH_FLG CHAR(1) NOT NULL
    ,I_TSH_IYH_FLG CHAR(1) NOT NULL
    ,I_TKT_HKN_IRY_ZRY_KBN CHAR(1) NOT NULL
    ,I_SYH_TKS_SBT_KBN CHAR(3) NOT NULL
    ,I_SZK_YKK_COD CHAR(6) NOT NULL
    ,I_KZS_TRZ_FLG CHAR(1) NOT NULL
    ,I_SHB_YMD CHAR(8) NOT NULL
    ,I_SSH_FLG CHAR(1) NOT NULL
    ,I_SZC_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_YKK_KIT_YMD CHAR(8) NOT NULL
    ,I_YKK_TNI_NEW NUMERIC(2) NOT NULL
    ,I_YKK_TNI_OLD NUMERIC(2) NOT NULL
    ,I_HOS_TNI_NEW NUMERIC(8,2) NOT NULL
    ,I_HOS_TNI_OLD NUMERIC(8,2) NOT NULL
    ,I_TNI_YKK_NEW NUMERIC(11,2) NOT NULL
    ,I_TNI_YKK_OLD NUMERIC(11,2) NOT NULL
    ,I_HNT_YKK_NEW NUMERIC(11,2) NOT NULL
    ,I_HNT_YKK_OLD NUMERIC(11,2) NOT NULL
    ,I_TKT_HKN_IRY_ZRY_BNR_COD CHAR(14) NOT NULL
    ,I_SKN_HOS_TNI_NEW NUMERIC(8,2) NOT NULL
    ,I_SKN_HOS_TNI_OLD NUMERIC(8,2) NOT NULL
    ,I_TNI_SKN_PRC_NEW NUMERIC(11,2) NOT NULL
    ,I_TNI_SKN_PRC_OLD NUMERIC(11,2) NOT NULL
    ,I_SKN_PRC_HEN_YMD CHAR(8) NOT NULL
    ,I_NOHIN_DENPYO_KAI_PAGE_KBN CHAR(3) NOT NULL
    ,I_HBH_FLG CHAR(1) NOT NULL
    ,I_SKN_PRC_GTO_KBN CHAR(1) NOT NULL
    ,I_BAR_TNI_RYO NUMERIC(7,2) NOT NULL
    ,I_HOS_YRO CHAR(6) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_NEW CHAR(12) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_OLD CHAR(12) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HOT_NO_NEW CHAR(13) NOT NULL
    ,I_HOT_NO_OLD CHAR(13) NOT NULL
    ,I_HOT_NO_HEN_YMD CHAR(8) NOT NULL
    ,I_RZT_COD_NEW CHAR(9) NOT NULL
    ,I_RZT_COD_OLD CHAR(9) NOT NULL
    ,I_RZT_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_JAHIS_COD_NEW CHAR(12) NOT NULL
    ,I_JAHIS_COD_OLD CHAR(12) NOT NULL
    ,I_JAHIS_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_BSG_KBN CHAR(1) NOT NULL
    ,I_KNP_TNI NUMERIC(6) NOT NULL
    ,I_NBK_TNI NUMERIC(6) NOT NULL
    ,I_SIR_HCH_TNI NUMERIC(6) NOT NULL
    ,I_YKG NUMERIC(3) NOT NULL
    ,I_MST_TRK_YMD CHAR(8) NOT NULL
    ,I_MST_HNK_YMD CHAR(8) NOT NULL
    ,I_MST_HSH_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_YKK_KJN_SHS_IYH_COD_NEW7 AS SUBSTRING(I_YKK_KJN_SHS_IYH_COD_NEW,1,7)
    ,I_YKK_KJN_SHS_IYH_COD_NEW9 AS SUBSTRING(I_YKK_KJN_SHS_IYH_COD_NEW,1,9)
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMSDT_SYH_SYS_01 PRIMARY KEY(I_NB_SYHCD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品マスター(システム共通)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JANコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JAN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'統一商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TIT_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自社コード判別区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JSY_COD_HBT_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'GTINコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_GTIN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード(外装変更後)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD_GHG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用商品名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_SYH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品容量名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格容量名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_KKK_YRY_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'規格単位名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KKK_TNI_MEI_KKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品一般名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_IPN_MEI_K';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品一般名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_IPN_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(正式)(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_SSK_KKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格容量名(正式)(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_KKK_YRY_MEI_SSK_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品50音順'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_50_ONJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'アナトミカル薬効コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_ANT_YKK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS商品グループ名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_SYH_GRP_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMSコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS販売会社名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_HNB_KSH_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'換算基準商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KZN_KJN_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'換算率'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KZN_RTS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_毒薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_DKY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_要処方薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_YSH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_麻薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_MYK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_覚せい剤原料'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KSZ_GNR';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_毒劇物'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_DGB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_向精神薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KSY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_指定医薬品'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_STI_IKH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_習慣性'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_SKS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_劇薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_GKY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_ED治療薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_ED_CYK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_高度管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KD_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_一般医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_IPN_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_特定保守管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_TKT_HSH_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_特定医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_TKT_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備01'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備02'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備03'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y03';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備04'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y04';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備05'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y05';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備06'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y06';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備07'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y07';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備08'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y08';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備09'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y09';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備10'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y10';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_冷所保存'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_RSH_HZN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_要冷蔵'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YRZ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_要冷凍'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YRT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_危険物'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_KKB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_有効期限'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YKG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_遮光保存'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_SHK_HZN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_涼所保管'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_RYS_HKN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備01'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備02'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備03'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y03';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備04'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y04';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備05'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y05';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備06'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y06';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備07'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y07';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備08'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y08';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備09'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y09';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備10'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y10';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品群区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYHGN_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'剤型コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_ZAK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'生物由来区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SBT_YRI_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医薬品表示区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_IYH_HYJ_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内注外区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NCG_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ロット記帳義務標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_ROT_KCG_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'局方品マーク標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KHH_MRK_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'後発品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KHH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特殊医薬品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TSH_IYH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特定保険医療材料区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TKT_HKN_IRY_ZRY_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品特性識別区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_TKS_SBT_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'スズケン薬効コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZK_YKK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社属性登録済標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KZS_TRZ_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'新発売年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SHB_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'新製品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SSH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造中止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SZC_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価改定年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KIT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位薬価(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_YKK_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位薬価(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_YKK_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本体薬価(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNT_YKK_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本体薬価(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNT_YKK_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特定保険医療材料分類コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TKT_HKN_IRY_ZRY_BNR_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還包装単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_HOS_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還包装単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_HOS_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位償還価格(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_SKN_PRC_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位償還価格(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_SKN_PRC_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還価格変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_PRC_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品伝票改頁区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHIN_DENPYO_KAI_PAGE_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'併売品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HBH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還価格該当区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_PRC_GTO_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'バラ単位量(バラ内容量)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BAR_TNI_RYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装容量'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_YRO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'物流商品群区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BSG_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'梱包単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNP_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'中箱単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NBK_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'仕入先発注単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SIR_HCH_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'有効期間'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター廃止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_HSH_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(7)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW7';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(9)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW9';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE UNIQUE INDEX U1_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_JAN_COD
);

CREATE UNIQUE INDEX U2_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_TIT_SYHCD
);

CREATE UNIQUE INDEX U3_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_GTIN_COD
);

CREATE INDEX I1_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_SZM_COD_NEW
);

CREATE INDEX I2_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_HBM_COD_NEW
);

CREATE INDEX I3_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_HKR_COD_NEW
);

CREATE INDEX I4_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_NB_SYHCD_GHG
);

CREATE INDEX I5_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_KZN_KJN_SYHCD
);

CREATE INDEX I6_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_YKK_KJN_SHS_IYH_COD_NEW7
);

CREATE INDEX I7_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_YKK_KJN_SHS_IYH_COD_NEW9
);

CREATE INDEX I8_MS_AMSDT_SYH_SYS_01 ON nouki_zaiko.MS_AMSDT_SYH_SYS_01 (
    I_SYHGN_KBN
);
-- 商品マスター(システム共通)
CREATE TABLE nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_NB_SYHCD CHAR(9) NOT NULL
    ,I_JAN_COD CHAR(13) NOT NULL
    ,I_TIT_SYHCD CHAR(9) NOT NULL
    ,I_JSY_COD_HBT_KBN CHAR(1) NOT NULL
    ,I_GTIN_COD CHAR(14) NOT NULL
    ,I_NB_SYHCD_GHG CHAR(9) NOT NULL
    ,I_SYH_MEI_KN NVARCHAR(25) NOT NULL
    ,I_KNS_SYH_MEI_KN NVARCHAR(15) NOT NULL
    ,I_SKK_MEI_KN NVARCHAR(10) NOT NULL
    ,I_SYR_MEI_KN NVARCHAR(10) NOT NULL
    ,I_SYH_MEI_KNKJ NVARCHAR(50) NOT NULL
    ,I_SYH_KKK_YRY_MEI_KNKJ NVARCHAR(80) NOT NULL
    ,I_KKK_TNI_MEI_KKJ NVARCHAR(160) NOT NULL
    ,I_SYH_IPN_MEI_K NVARCHAR(50) NOT NULL
    ,I_SYH_IPN_MEI_KJ NVARCHAR(140) NOT NULL
    ,I_SYH_MEI_SSK_KKJ NVARCHAR(240) NOT NULL
    ,I_SYH_KKK_YRY_MEI_SSK_KNKJ NVARCHAR(240) NOT NULL
    ,I_SYH_50_ONJ CHAR(6) NOT NULL
    ,I_SZM_COD_NEW CHAR(4) NOT NULL
    ,I_SZM_COD_OLD CHAR(4) NOT NULL
    ,I_SZM_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HBM_COD_NEW CHAR(4) NOT NULL
    ,I_HBM_COD_OLD CHAR(4) NOT NULL
    ,I_HBM_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HKR_COD_NEW CHAR(4) NOT NULL
    ,I_HKR_COD_OLD CHAR(4) NOT NULL
    ,I_HKR_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_SZR_NEW NUMERIC(5,2) NOT NULL
    ,I_SZR_OLD NUMERIC(5,2) NOT NULL
    ,I_SZR_HNK_YMD CHAR(8) NOT NULL
    ,I_ANT_YKK_COD CHAR(5) NOT NULL
    ,I_IMS_SYHCD CHAR(9) NOT NULL
    ,I_IMS_SYH_GRP_MEI_KNKJ NVARCHAR(18) NOT NULL
    ,I_IMS_COD CHAR(10) NOT NULL
    ,I_IMS_HNB_KSH_MEI_KNKJ NVARCHAR(18) NOT NULL
    ,I_KZN_KJN_SYHCD CHAR(9) NOT NULL
    ,I_KZN_RTS NUMERIC(3,1) NOT NULL
    ,I_HKB_DKY CHAR(1) NOT NULL
    ,I_HKB_YSH CHAR(1) NOT NULL
    ,I_HKB_MYK CHAR(1) NOT NULL
    ,I_HKB_KSZ_GNR CHAR(1) NOT NULL
    ,I_HKB_DGB CHAR(1) NOT NULL
    ,I_HKB_KSY CHAR(1) NOT NULL
    ,I_HKB_STI_IKH CHAR(1) NOT NULL DEFAULT '0'
    ,I_HKB_SKS CHAR(1) NOT NULL
    ,I_HKB_GKY CHAR(1) NOT NULL
    ,I_HKB_ED_CYK CHAR(1) NOT NULL
    ,I_HKB_KD_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_IPN_IRK CHAR(1) NOT NULL
    ,I_HKB_TKT_HSH_KNR_IRK CHAR(1) NOT NULL
    ,I_HKB_TKT_IRK CHAR(1) NOT NULL
    ,I_HKB_Y01 CHAR(1) NOT NULL
    ,I_HKB_Y02 CHAR(1) NOT NULL
    ,I_HKB_Y03 CHAR(1) NOT NULL
    ,I_HKB_Y04 CHAR(1) NOT NULL
    ,I_HKB_Y05 CHAR(1) NOT NULL
    ,I_HKB_Y06 CHAR(1) NOT NULL
    ,I_HKB_Y07 CHAR(1) NOT NULL
    ,I_HKB_Y08 CHAR(1) NOT NULL
    ,I_HKB_Y09 CHAR(1) NOT NULL
    ,I_HKB_Y10 CHAR(1) NOT NULL
    ,I_TCK_RSH_HZN CHAR(1) NOT NULL
    ,I_TCK_YRZ CHAR(1) NOT NULL
    ,I_TCK_YRT CHAR(1) NOT NULL
    ,I_TCK_KKB CHAR(1) NOT NULL
    ,I_TCK_YKG CHAR(1) NOT NULL
    ,I_TCK_SHK_HZN CHAR(1) NOT NULL
    ,I_TCK_RYS_HKN CHAR(1) NOT NULL
    ,I_TCK_Y01 CHAR(1) NOT NULL
    ,I_TCK_Y02 CHAR(1) NOT NULL
    ,I_TCK_Y03 CHAR(1) NOT NULL
    ,I_TCK_Y04 CHAR(1) NOT NULL
    ,I_TCK_Y05 CHAR(1) NOT NULL
    ,I_TCK_Y06 CHAR(1) NOT NULL
    ,I_TCK_Y07 CHAR(1) NOT NULL
    ,I_TCK_Y08 CHAR(1) NOT NULL
    ,I_TCK_Y09 CHAR(1) NOT NULL
    ,I_TCK_Y10 CHAR(1) NOT NULL
    ,I_SYHGN_KBN CHAR(1) NOT NULL
    ,I_ZAK_COD CHAR(4) NOT NULL
    ,I_SBT_YRI_KBN CHAR(1) NOT NULL
    ,I_IYH_HYJ_KBN CHAR(1) NOT NULL DEFAULT '0'
    ,I_NCG_KBN CHAR(1) NOT NULL
    ,I_ROT_KCG_FLG CHAR(1) NOT NULL
    ,I_KHH_MRK_FLG CHAR(1) NOT NULL
    ,I_KHH_FLG CHAR(1) NOT NULL
    ,I_TSH_IYH_FLG CHAR(1) NOT NULL
    ,I_TKT_HKN_IRY_ZRY_KBN CHAR(1) NOT NULL
    ,I_SYH_TKS_SBT_KBN CHAR(3) NOT NULL
    ,I_SZK_YKK_COD CHAR(6) NOT NULL
    ,I_KZS_TRZ_FLG CHAR(1) NOT NULL
    ,I_SHB_YMD CHAR(8) NOT NULL
    ,I_SSH_FLG CHAR(1) NOT NULL
    ,I_SZC_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_YKK_KIT_YMD CHAR(8) NOT NULL
    ,I_YKK_TNI_NEW NUMERIC(2) NOT NULL
    ,I_YKK_TNI_OLD NUMERIC(2) NOT NULL
    ,I_HOS_TNI_NEW NUMERIC(8,2) NOT NULL
    ,I_HOS_TNI_OLD NUMERIC(8,2) NOT NULL
    ,I_TNI_YKK_NEW NUMERIC(11,2) NOT NULL
    ,I_TNI_YKK_OLD NUMERIC(11,2) NOT NULL
    ,I_HNT_YKK_NEW NUMERIC(11,2) NOT NULL
    ,I_HNT_YKK_OLD NUMERIC(11,2) NOT NULL
    ,I_TKT_HKN_IRY_ZRY_BNR_COD CHAR(14) NOT NULL
    ,I_SKN_HOS_TNI_NEW NUMERIC(8,2) NOT NULL
    ,I_SKN_HOS_TNI_OLD NUMERIC(8,2) NOT NULL
    ,I_TNI_SKN_PRC_NEW NUMERIC(11,2) NOT NULL
    ,I_TNI_SKN_PRC_OLD NUMERIC(11,2) NOT NULL
    ,I_SKN_PRC_HEN_YMD CHAR(8) NOT NULL
    ,I_NOHIN_DENPYO_KAI_PAGE_KBN CHAR(3) NOT NULL
    ,I_HBH_FLG CHAR(1) NOT NULL
    ,I_SKN_PRC_GTO_KBN CHAR(1) NOT NULL
    ,I_BAR_TNI_RYO NUMERIC(7,2) NOT NULL
    ,I_HOS_YRO CHAR(6) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_NEW CHAR(12) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_OLD CHAR(12) NOT NULL
    ,I_YKK_KJN_SHS_IYH_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_HOT_NO_NEW CHAR(13) NOT NULL
    ,I_HOT_NO_OLD CHAR(13) NOT NULL
    ,I_HOT_NO_HEN_YMD CHAR(8) NOT NULL
    ,I_RZT_COD_NEW CHAR(9) NOT NULL
    ,I_RZT_COD_OLD CHAR(9) NOT NULL
    ,I_RZT_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_JAHIS_COD_NEW CHAR(12) NOT NULL
    ,I_JAHIS_COD_OLD CHAR(12) NOT NULL
    ,I_JAHIS_COD_HEN_YMD CHAR(8) NOT NULL
    ,I_BSG_KBN CHAR(1) NOT NULL
    ,I_KNP_TNI NUMERIC(6) NOT NULL
    ,I_NBK_TNI NUMERIC(6) NOT NULL
    ,I_SIR_HCH_TNI NUMERIC(6) NOT NULL
    ,I_YKG NUMERIC(3) NOT NULL
    ,I_MST_TRK_YMD CHAR(8) NOT NULL
    ,I_MST_HNK_YMD CHAR(8) NOT NULL
    ,I_MST_HSH_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_YKK_KJN_SHS_IYH_COD_NEW7 AS SUBSTRING(I_YKK_KJN_SHS_IYH_COD_NEW,1,7)
    ,I_YKK_KJN_SHS_IYH_COD_NEW9 AS SUBSTRING(I_YKK_KJN_SHS_IYH_COD_NEW,1,9)
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMSDT_SYH_SYS_02 PRIMARY KEY(I_NB_SYHCD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品マスター(システム共通)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JANコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_JAN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'統一商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TIT_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自社コード判別区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_JSY_COD_HBT_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'GTINコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_GTIN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内部商品コード(外装変更後)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_NB_SYHCD_GHG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用商品名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_SYH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SKK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品容量名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格容量名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_KKK_YRY_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'規格単位名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KKK_TNI_MEI_KKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品一般名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_IPN_MEI_K';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品一般名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_IPN_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品名(正式)(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_MEI_SSK_KKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品規格容量名(正式)(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_KKK_YRY_MEI_SSK_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品50音順'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_50_ONJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造元コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZM_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'発売元コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HBM_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販売管理コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKR_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'消費税率変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZR_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'アナトミカル薬効コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_ANT_YKK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS商品グループ名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_SYH_GRP_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMSコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'IMS販売会社名(カナ漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_IMS_HNB_KSH_MEI_KNKJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'換算基準商品コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KZN_KJN_SYHCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'換算率'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KZN_RTS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_毒薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_DKY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_要処方薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_YSH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_麻薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_MYK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_覚せい剤原料'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KSZ_GNR';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_毒劇物'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_DGB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_向精神薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KSY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_指定医薬品'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_STI_IKH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_習慣性'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_SKS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_劇薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_GKY';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_ED治療薬'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_ED_CYK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_高度管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KD_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_一般医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_IPN_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_特定保守管理医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_TKT_HSH_KNR_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_特定医療機器'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_TKT_IRK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備01'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備02'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備03'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y03';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備04'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y04';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備05'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y05';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備06'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y06';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備07'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y07';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備08'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y08';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備09'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y09';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'法による区分_予備10'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HKB_Y10';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_冷所保存'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_RSH_HZN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_要冷蔵'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YRZ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_要冷凍'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YRT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_危険物'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_KKB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_有効期限'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_YKG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_遮光保存'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_SHK_HZN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_涼所保管'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_RYS_HKN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備01'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備02'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備03'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y03';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備04'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y04';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備05'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y05';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備06'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y06';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備07'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y07';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備08'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y08';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備09'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y09';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取扱い注意区分_予備10'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TCK_Y10';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品群区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYHGN_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'剤型コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_ZAK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'生物由来区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SBT_YRI_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'医薬品表示区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_IYH_HYJ_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'内注外区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_NCG_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ロット記帳義務標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_ROT_KCG_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'局方品マーク標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KHH_MRK_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'後発品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KHH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特殊医薬品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TSH_IYH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特定保険医療材料区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TKT_HKN_IRY_ZRY_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商品特性識別区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SYH_TKS_SBT_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'スズケン薬効コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZK_YKK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社属性登録済標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KZS_TRZ_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'新発売年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SHB_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'新製品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SSH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'製造中止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SZC_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価改定年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KIT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位薬価(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_YKK_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位薬価(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_YKK_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本体薬価(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNT_YKK_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本体薬価(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNT_YKK_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特定保険医療材料分類コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TKT_HKN_IRY_ZRY_BNR_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還包装単位(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_HOS_TNI_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還包装単位(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_HOS_TNI_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位償還価格(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_SKN_PRC_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'単位償還価格(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TNI_SKN_PRC_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還価格変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_PRC_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品伝票改頁区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_NOHIN_DENPYO_KAI_PAGE_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'併売品標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HBH_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'償還価格該当区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_PRC_GTO_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'バラ単位量(バラ内容量)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BAR_TNI_RYO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'包装容量'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOS_YRO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'HOT番号変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HOT_NO_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レセプトコード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_RZT_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'JAHISコード変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_JAHIS_COD_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'物流商品群区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BSG_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'梱包単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KNP_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'中箱単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_NBK_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'仕入先発注単位'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SIR_HCH_TNI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'有効期間'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'マスター廃止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_MST_HSH_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(7)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW7';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'薬価基準収載医薬品コード(9)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_YKK_KJN_SHS_IYH_COD_NEW9';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMSDT_SYH_SYS_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE UNIQUE INDEX U1_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_JAN_COD
);

CREATE UNIQUE INDEX U2_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_TIT_SYHCD
);

CREATE UNIQUE INDEX U3_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_GTIN_COD
);

CREATE INDEX I1_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_SZM_COD_NEW
);

CREATE INDEX I2_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_HBM_COD_NEW
);

CREATE INDEX I3_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_HKR_COD_NEW
);

CREATE INDEX I4_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_NB_SYHCD_GHG
);

CREATE INDEX I5_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_KZN_KJN_SYHCD
);

CREATE INDEX I6_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_YKK_KJN_SHS_IYH_COD_NEW7
);

CREATE INDEX I7_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_YKK_KJN_SHS_IYH_COD_NEW9
);

CREATE INDEX I8_MS_AMSDT_SYH_SYS_02 ON nouki_zaiko.MS_AMSDT_SYH_SYS_02 (
    I_SYHGN_KBN
);
-- DCFマスタ
CREATE TABLE shohomoto_info.MS_DCF (
    I_LAY_KBN CHAR(3)
    ,I_SSTCD_RCD_ID CHAR(2)
    ,I_SSTCD_SSTCD CHAR(7)
    ,I_SSTCD_YOB CHAR(2)
    ,I_MOD_KBN CHAR(1)
    ,I_MNT_YMD CHAR(8)
    ,I_YOB_TRF_YMD CHAR(8)
    ,I_MKK_FLG CHAR(1)
    ,I_DLT_YTE_RIU CHAR(1)
    ,I_CFK_AITCD_RCD_ID CHAR(2)
    ,I_CFK_AITCD_SSTCD CHAR(7)
    ,I_CFK_AITCD_YOB CHAR(2)
    ,I_SST_FULNM_KNJ CHAR(100)
    ,I_SST_FULNM_KAN CHAR(80)
    ,I_SST_RYAKU_NM_KNJ CHAR(30)
    ,I_SST_RYAKU_NM_KAN CHAR(40)
    ,I_ADR_FUMEI CHAR(1)
    ,I_ADRCD_KEN_COD CHAR(2)
    ,I_ADRCD_SKCS_COD CHAR(3)
    ,I_ADRCD_OAZ_COD CHAR(3)
    ,I_ADRCD_AZ_COD CHAR(3)
    ,I_YUBIN_NO CHAR(8)
    ,I_ADR_KNJ CHAR(100)
    ,I_ADR_KAN CHAR(60)
    ,I_ADR_HYJ_NO CHAR(13)
    ,I_ADR_MJ_CNT_KEN_KNJ NUMERIC(2)
    ,I_ADR_MJ_CNT_SKCS_KNJ NUMERIC(2)
    ,I_ADR_MJ_CNT_OAZ_KNJ NUMERIC(2)
    ,I_ADR_MJ_CNT_AZ_KNJ NUMERIC(2)
    ,I_ADR_MJ_CNT_KEN_KAN NUMERIC(2)
    ,I_ADR_MJ_CNT_SKCS_KAN NUMERIC(2)
    ,I_ADR_MJ_CNT_OAZ_KAN NUMERIC(2)
    ,I_ADR_MJ_CNT_AZ_KAN NUMERIC(2)
    ,I_TEL_NO_N_FLG CHAR(1)
    ,I_TEL_NO CHAR(15)
    ,I_KEIEIT CHAR(3)
    ,I_SST_KBN CHAR(2)
    ,I_DAI_NM_RCD_ID CHAR(2)
    ,I_DAI_NM_KJN_COD CHAR(6)
    ,I_DAI_NM_YOB CHAR(2)
    ,I_DAI_NM_KNJ CHAR(40)
    ,I_DAI_NM_KAN CHAR(20)
    ,I_KAIGYO_YTE_FLG CHAR(1)
    ,I_KAIGYO_YTE_YM CHAR(6)
    ,I_KYIN_FLG CHAR(1)
    ,I_KYIN_SYMD CHAR(6)
    ,I_SYR_KMK01 CHAR(3)
    ,I_SYR_KMK02 CHAR(3)
    ,I_SYR_KMK03 CHAR(3)
    ,I_SYR_KMK04 CHAR(3)
    ,I_SYR_KMK05 CHAR(3)
    ,I_SYR_KMK06 CHAR(3)
    ,I_SYR_KMK07 CHAR(3)
    ,I_SYR_KMK08 CHAR(3)
    ,I_SYR_KMK09 CHAR(3)
    ,I_SYR_KMK10 CHAR(3)
    ,I_SYR_KMK11 CHAR(3)
    ,I_SYR_KMK12 CHAR(3)
    ,I_SYR_KMK13 CHAR(3)
    ,I_SYR_KMK14 CHAR(3)
    ,I_SYR_KMK15 CHAR(3)
    ,I_SYR_KMK16 CHAR(3)
    ,I_SYR_KMK17 CHAR(3)
    ,I_SYR_KMK18 CHAR(3)
    ,I_SYR_KMK19 CHAR(3)
    ,I_SYR_KMK20 CHAR(3)
    ,I_SYR_KMK21 CHAR(3)
    ,I_SYR_KMK22 CHAR(3)
    ,I_SYR_KMK23 CHAR(3)
    ,I_SYR_KMK24 CHAR(3)
    ,I_SYR_KMK25 CHAR(3)
    ,I_SYR_KMK26 CHAR(3)
    ,I_SYR_KMK27 CHAR(3)
    ,I_SYR_KMK28 CHAR(3)
    ,I_SYR_KMK29 CHAR(3)
    ,I_SYR_KMK30 CHAR(3)
    ,I_SYR_KMK31 CHAR(3)
    ,I_SYR_KMK32 CHAR(3)
    ,I_SYR_KMK33 CHAR(3)
    ,I_SYR_KMK34 CHAR(3)
    ,I_SYR_KMK35 CHAR(3)
    ,I_SYR_KMK36 CHAR(3)
    ,I_SYR_KMK37 CHAR(3)
    ,I_SYR_KMK38 CHAR(3)
    ,I_SYR_KMK39 CHAR(3)
    ,I_SYR_KMK40 CHAR(3)
    ,I_SYR_KMK41 CHAR(3)
    ,I_SYR_KMK42 CHAR(3)
    ,I_SYR_KMK43 CHAR(3)
    ,I_SYR_KMK44 CHAR(3)
    ,I_SYR_KMK45 CHAR(3)
    ,I_SYR_KMK46 CHAR(3)
    ,I_SYR_KMK47 CHAR(3)
    ,I_SYR_KMK48 CHAR(3)
    ,I_SYR_KMK49 CHAR(3)
    ,I_SYR_KMK50 CHAR(3)
    ,I_SYR_KMK51 CHAR(3)
    ,I_SYR_KMK52 CHAR(3)
    ,I_SYR_KMK53 CHAR(3)
    ,I_SYR_KMK54 CHAR(3)
    ,I_SYR_KMK55 CHAR(3)
    ,I_SYR_KMK56 CHAR(3)
    ,I_SYR_KMK57 CHAR(3)
    ,I_SYR_KMK58 CHAR(3)
    ,I_SYR_KMK59 CHAR(3)
    ,I_SYR_KMK60 CHAR(3)
    ,I_HSP_SYBT CHAR(1)
    ,I_RE_SNS_KBN CHAR(1)
    ,I_KRN_DIGK_OYA_COD_RCD_ID CHAR(2)
    ,I_KRN_DIGK_OYA_COD_SSTCD CHAR(7)
    ,I_KRN_DIGK_OYA_COD_YOB CHAR(2)
    ,I_HSP_CLS_FLG CHAR(1)
    ,I_BYSH_SU NUMERIC(4)
    ,I_KYK_BYSH_MNT_YMD CHAR(8)
    ,I_KYK_BYSH_SU_GKI NUMERIC(4)
    ,I_KYK_BYSH_SU_SSN NUMERIC(4)
    ,I_KYK_BYSH_SU_KKK NUMERIC(4)
    ,I_KYK_BYSH_SU_KNS NUMERIC(4)
    ,I_KYK_BYSH_SU_OTH NUMERIC(4)
    ,I_KYK_BYSH_SU_IPN NUMERIC(4)
    ,I_KYK_BYSH_SU_RYBS NUMERIC(4)
    ,I_KNS_KMK_BSBT CHAR(1)
    ,I_KNS_KMK_KSI CHAR(1)
    ,I_KNS_KMK_KTE CHAR(1)
    ,I_KNS_KMK_BYR CHAR(1)
    ,I_KNS_KMK_KSC CHAR(1)
    ,I_KNS_KMK_SIK CHAR(1)
    ,I_KNS_KMK_RI CHAR(1)
    ,I_TKY_IMST_COD_RCD_ID CHAR(2)
    ,I_TKY_IMST_COD_SSTCD CHAR(7)
    ,I_TKY_IMST_COD_YOB CHAR(2)
    ,I_YOB1 CHAR(40)
    ,I_YOB2 CHAR(20)
    ,I_YOB3 CHAR(11)
    ,CONSTRAINT PK_MS_DCF PRIMARY KEY(I_LAY_KBN, I_SSTCD_RCD_ID, I_SSTCD_SSTCD, I_SSTCD_YOB)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'DCFマスタ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'レイアウト区分'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_LAY_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'施設コード_レコードID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SSTCD_RCD_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'施設コード_施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SSTCD_SSTCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'施設コード予備'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SSTCD_YOB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'修正区分'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_MOD_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メンテナンス年月日'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_MNT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備／転送年月日'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_YOB_TRF_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'未確認フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_MKK_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'削除予定理由'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DLT_YTE_RIU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'重複時相手先コード_レコードID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_CFK_AITCD_RCD_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'重複時相手先コード_施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_CFK_AITCD_SSTCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'重複時相手先コード_予備'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_CFK_AITCD_YOB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'正式施設名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SST_FULNM_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'正式施設名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SST_FULNM_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'略式施設名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SST_RYAKU_NM_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'略式施設名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SST_RYAKU_NM_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所不明'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_FUMEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所コード_県コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADRCD_KEN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所コード_市区町村コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADRCD_SKCS_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所コード_大字・通称コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADRCD_OAZ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所コード_字・丁目コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADRCD_AZ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'郵便番号'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_YUBIN_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所表示番号'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_HYJ_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_県(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_KEN_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_市区町村(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_SKCS_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_大字・通称(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_OAZ_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_字・丁目(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_AZ_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_県(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_KEN_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_市区町村(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_SKCS_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_大字・通称(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_OAZ_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'住所文字カウント_字・丁目(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_ADR_MJ_CNT_AZ_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'電話番号なしフラグ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_TEL_NO_N_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_TEL_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'経営体'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KEIEIT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'施設区分'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SST_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'代表者_レコードID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DAI_NM_RCD_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'代表者_個人コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DAI_NM_KJN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'代表者_予備'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DAI_NM_YOB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'代表者(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DAI_NM_KNJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'代表者(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_DAI_NM_KAN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'開業予定フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KAIGYO_YTE_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'開業予定年月'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KAIGYO_YTE_YM';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'休院フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYIN_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'休院開始年月'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYIN_SYMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_1'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_2'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_3'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK03';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_4'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK04';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_5'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK05';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_6'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK06';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_7'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK07';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_8'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK08';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_9'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK09';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_10'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK10';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_11'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK11';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_12'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK12';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_13'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK13';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_14'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK14';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_15'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK15';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_16'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK16';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_17'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK17';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_18'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK18';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_19'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK19';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_20'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK20';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_21'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK21';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_22'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK22';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_23'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK23';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_24'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK24';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_25'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK25';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_26'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK26';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_27'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK27';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_28'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK28';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_29'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK29';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_30'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK30';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_31'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK31';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_32'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK32';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_33'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK33';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_34'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK34';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_35'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK35';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_36'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK36';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_37'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK37';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_38'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK38';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_39'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK39';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_40'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK40';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_41'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK41';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_42'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK42';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_43'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK43';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_44'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK44';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_45'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK45';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_46'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK46';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_47'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK47';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_48'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK48';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_49'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK49';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_50'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK50';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_51'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK51';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_52'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK52';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_53'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK53';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_54'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK54';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_55'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK55';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_56'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK56';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_57'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK57';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_58'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK58';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_59'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK59';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'診療科目_60'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_SYR_KMK60';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'病院種別'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_HSP_SYBT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'再審査区分'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_RE_SNS_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'関連大学親コード_レコードID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KRN_DIGK_OYA_COD_RCD_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'関連大学親コード_施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KRN_DIGK_OYA_COD_SSTCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'関連大学親コード_予備'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KRN_DIGK_OYA_COD_YOB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'病棟閉鎖フラグ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_HSP_CLS_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'病床数(定員)'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_BYSH_SU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床メンテ日付'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_MNT_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_合計'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_GKI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_精神'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_SSN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_結核'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_KKK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_感染症'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_KNS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_その他'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_OTH';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_一般病床'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_IPN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'許可病床数_療養病床'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KYK_BYSH_SU_RYBS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_微生物'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_BSBT';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_血清'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_KSI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_血液'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_KTE';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_病理'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_BYR';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_寄生虫'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_KSC';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_生化'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_SIK';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検査項目_RI'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_KNS_KMK_RI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特養医務室コード_レコードID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_TKY_IMST_COD_RCD_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特養医務室コード_施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_TKY_IMST_COD_SSTCD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'特養医務室コード_予備'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_TKY_IMST_COD_YOB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備1'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_YOB1';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備2'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_YOB2';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'予備3'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_DCF'
,@level2type=N'COLUMN'
,@level2name=N'I_YOB3';
-- 得意先マスター
CREATE TABLE nouki_zaiko.MS_AMTDT_TOK_01 (
    I_TOK_COD CHAR(7) NOT NULL
    ,I_TOK_SST_COD CHAR(7) NOT NULL
    ,I_KSY_TOK_MEI_KN NVARCHAR(10) NOT NULL
    ,I_TOK_RYK_MEI_KJ NVARCHAR(60) NOT NULL
    ,I_TOK_RYK_MEI_KN NVARCHAR(25) NOT NULL
    ,I_TOK_SSK_MEI_KJ_UP NVARCHAR(80) NOT NULL
    ,I_TOK_SSK_MEI_KJ_LW NVARCHAR(80) NOT NULL
    ,I_TOK_SSK_MEI_KN NVARCHAR(60) NOT NULL
    ,I_TOK_NHN_JSH_KJ NVARCHAR(80) NOT NULL
    ,I_TOK_TEL CHAR(13) NOT NULL
    ,I_KSY_TOK_TEL CHAR(11) NOT NULL
    ,I_TOK_FAX_NO CHAR(13) NOT NULL
    ,I_KSY_TOK_FAX_NO CHAR(11) NOT NULL
    ,I_KNO_NB CHAR(4) NOT NULL
    ,I_KNO_NB_NEW CHAR(4) NOT NULL
    ,I_KNO_NB_OLD CHAR(4) NOT NULL
    ,I_KHN_YMD CHAR(8) NOT NULL
    ,I_EGY_TTS_ID CHAR(10) NOT NULL
    ,I_EGY_TTS_ID_NEW CHAR(10) NOT NULL
    ,I_EGY_TTS_ID_OLD CHAR(10) NOT NULL
    ,I_EGY_TTS_HEN_YMD CHAR(8) NOT NULL
    ,I_AS_TTS_ID_NEW CHAR(10) NOT NULL
    ,I_AS_TTS_ID_OLD CHAR(10) NOT NULL
    ,I_AS_TTS_HEN_YMD CHAR(8) NOT NULL
    ,I_HJY_EGY_TTS_ID CHAR(10) NOT NULL
    ,I_KST_YMD CHAR(8) NOT NULL
    ,I_TRK_KBN CHAR(1) NOT NULL
    ,I_TRK_KAI_YMD CHAR(8) NOT NULL
    ,I_MTRK_TRK_YMD CHAR(8) NOT NULL
    ,I_TRK_TRK_YMD CHAR(8) NOT NULL
    ,I_TRK_CHS_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_NHN_KYM_COD CHAR(7) NOT NULL
    ,I_MSD_SAK_KBN CHAR(1) NOT NULL
    ,I_SHG_KOZ_FLG CHAR(1) NOT NULL
    ,I_KOZ_KBN_NEW CHAR(2) NOT NULL
    ,I_KOZ_KBN_OLD CHAR(2) NOT NULL
    ,I_KOZ_KBN_HNK_YMD CHAR(8) NOT NULL
    ,I_SKD_COD CHAR(7) NOT NULL
    ,I_SKD_HTR_YMD CHAR(8) NOT NULL
    ,I_SKU_MSO_JNJ_COD CHAR(10) NOT NULL
    ,I_TOK_COD_OLD CHAR(7) NOT NULL
    ,I_TOK_MST_DSR_TSH_KBN CHAR(1) NOT NULL
    ,I_KRK_NO CHAR(3) NOT NULL
    ,I_KST_KBN CHAR(3) NOT NULL
    ,I_BNG_FLG CHAR(1) NOT NULL
    ,I_SHT_DPS_FLG CHAR(1) NOT NULL
    ,I_DCF_COD CHAR(9) NOT NULL
    ,I_HIK_COD CHAR(10) NOT NULL
    ,I_OIK_COD CHAR(9) NOT NULL
    ,I_TKK_UMU_FLG CHAR(1) NOT NULL
    ,I_TKK_KYK_YMD CHAR(8) NOT NULL
    ,I_JSS_TOK_COD CHAR(7) NOT NULL
    ,I_TOK_RNK_ALL CHAR(2) NOT NULL
    ,I_TOK_RNK_OJN_COD CHAR(2) NOT NULL
    ,I_SJK_KBN CHAR(1) NOT NULL
    ,I_HNR_KBN CHAR(1) NOT NULL
    ,I_ZSS_KBN CHAR(3) NOT NULL
    ,I_GHG_GKU NUMERIC(15,2) NOT NULL
    ,I_SKN_GKU_GKN NUMERIC(15,2) NOT NULL
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMTDT_TOK_01 PRIMARY KEY(I_TOK_COD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先マスター'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SST_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先略名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先略名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<上段>'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_UP';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<下段>'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_LW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先納品住所(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_NHN_JSH_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_TEL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_TEL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先FAX番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_FAX_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先FAX番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_FAX_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KHN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者ID(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_ID_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者ID(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_ID_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'表示用営業担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HJY_EGY_TTS_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引先区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引開始年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_KAI_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'未取引先登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_MTRK_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引先登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引中止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_CHS_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品契約元コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_NHN_KYM_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MSD先区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_MSD_SAK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'集合口座標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SHG_KOZ_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求代表コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKD_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求代表配下登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKD_HTR_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求内訳表明細出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKU_MSO_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先マスター削除処理対象区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_MST_DSR_TSH_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'関連会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KRK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'経営主体区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KST_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'分業標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BNG_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'指定伝票先標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SHT_DPS_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'DCFコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_DCF_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'保険医療機関コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HIK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'卸連医療機関コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_OIK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引基本契約書有無標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TKK_UMU_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引基本契約書契約年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TKK_KYK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'実績集計用得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_JSS_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先ランク(全社)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RNK_ALL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先ランク出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RNK_OJN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商事会社区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SJK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販路区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNR_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'全社セグメント区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_ZSS_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'月間販売限度額'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_GHG_GKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'総購入額(月間)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_GKU_GKN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE INDEX I1_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_SKD_COD
);

CREATE INDEX I2_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_TOK_SST_COD
);

CREATE INDEX I3_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_KNO_NB
);

CREATE INDEX I5_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_NHN_KYM_COD
);

CREATE INDEX I6_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_KSY_TOK_MEI_KN
);

CREATE INDEX I7_MS_AMTDT_TOK_01 ON nouki_zaiko.MS_AMTDT_TOK_01 (
    I_TOK_RYK_MEI_KJ
);
-- 得意先マスター
CREATE TABLE nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_TOK_COD CHAR(7) NOT NULL
    ,I_TOK_SST_COD CHAR(7) NOT NULL
    ,I_KSY_TOK_MEI_KN NVARCHAR(10) NOT NULL
    ,I_TOK_RYK_MEI_KJ NVARCHAR(60) NOT NULL
    ,I_TOK_RYK_MEI_KN NVARCHAR(25) NOT NULL
    ,I_TOK_SSK_MEI_KJ_UP NVARCHAR(80) NOT NULL
    ,I_TOK_SSK_MEI_KJ_LW NVARCHAR(80) NOT NULL
    ,I_TOK_SSK_MEI_KN NVARCHAR(60) NOT NULL
    ,I_TOK_NHN_JSH_KJ NVARCHAR(80) NOT NULL
    ,I_TOK_TEL CHAR(13) NOT NULL
    ,I_KSY_TOK_TEL CHAR(11) NOT NULL
    ,I_TOK_FAX_NO CHAR(13) NOT NULL
    ,I_KSY_TOK_FAX_NO CHAR(11) NOT NULL
    ,I_KNO_NB CHAR(4) NOT NULL
    ,I_KNO_NB_NEW CHAR(4) NOT NULL
    ,I_KNO_NB_OLD CHAR(4) NOT NULL
    ,I_KHN_YMD CHAR(8) NOT NULL
    ,I_EGY_TTS_ID CHAR(10) NOT NULL
    ,I_EGY_TTS_ID_NEW CHAR(10) NOT NULL
    ,I_EGY_TTS_ID_OLD CHAR(10) NOT NULL
    ,I_EGY_TTS_HEN_YMD CHAR(8) NOT NULL
    ,I_AS_TTS_ID_NEW CHAR(10) NOT NULL
    ,I_AS_TTS_ID_OLD CHAR(10) NOT NULL
    ,I_AS_TTS_HEN_YMD CHAR(8) NOT NULL
    ,I_HJY_EGY_TTS_ID CHAR(10) NOT NULL
    ,I_KST_YMD CHAR(8) NOT NULL
    ,I_TRK_KBN CHAR(1) NOT NULL
    ,I_TRK_KAI_YMD CHAR(8) NOT NULL
    ,I_MTRK_TRK_YMD CHAR(8) NOT NULL
    ,I_TRK_TRK_YMD CHAR(8) NOT NULL
    ,I_TRK_CHS_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_NHN_KYM_COD CHAR(7) NOT NULL
    ,I_MSD_SAK_KBN CHAR(1) NOT NULL
    ,I_SHG_KOZ_FLG CHAR(1) NOT NULL
    ,I_KOZ_KBN_NEW CHAR(2) NOT NULL
    ,I_KOZ_KBN_OLD CHAR(2) NOT NULL
    ,I_KOZ_KBN_HNK_YMD CHAR(8) NOT NULL
    ,I_SKD_COD CHAR(7) NOT NULL
    ,I_SKD_HTR_YMD CHAR(8) NOT NULL
    ,I_SKU_MSO_JNJ_COD CHAR(10) NOT NULL
    ,I_TOK_COD_OLD CHAR(7) NOT NULL
    ,I_TOK_MST_DSR_TSH_KBN CHAR(1) NOT NULL
    ,I_KRK_NO CHAR(3) NOT NULL
    ,I_KST_KBN CHAR(3) NOT NULL
    ,I_BNG_FLG CHAR(1) NOT NULL
    ,I_SHT_DPS_FLG CHAR(1) NOT NULL
    ,I_DCF_COD CHAR(9) NOT NULL
    ,I_HIK_COD CHAR(10) NOT NULL
    ,I_OIK_COD CHAR(9) NOT NULL
    ,I_TKK_UMU_FLG CHAR(1) NOT NULL
    ,I_TKK_KYK_YMD CHAR(8) NOT NULL
    ,I_JSS_TOK_COD CHAR(7) NOT NULL
    ,I_TOK_RNK_ALL CHAR(2) NOT NULL
    ,I_TOK_RNK_OJN_COD CHAR(2) NOT NULL
    ,I_SJK_KBN CHAR(1) NOT NULL
    ,I_HNR_KBN CHAR(1) NOT NULL
    ,I_ZSS_KBN CHAR(3) NOT NULL
    ,I_GHG_GKU NUMERIC(15,2) NOT NULL
    ,I_SKN_GKU_GKN NUMERIC(15,2) NOT NULL
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMTDT_TOK_02MS PRIMARY KEY(I_TOK_COD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先マスター'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先施設コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SST_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先略名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先略名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RYK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<上段>'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_UP';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(漢字)<下段>'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KJ_LW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先正式名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_SSK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先納品住所(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_NHN_JSH_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_TEL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_TEL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先FAX番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_FAX_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'検索用得意先FAX番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KSY_TOK_FAX_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KHN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者ID(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_ID_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業担当者変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_EGY_TTS_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者ID(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_ID_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者ID(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_ID_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'AS担当者変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_AS_TTS_HEN_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'表示用営業担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_HJY_EGY_TTS_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引先区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引開始年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_KAI_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'未取引先登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_MTRK_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引先登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_TRK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引中止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_CHS_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'納品契約元コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_NHN_KYM_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'MSD先区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_MSD_SAK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'集合口座標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SHG_KOZ_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分(新)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_NEW';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'口座区分変更年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KOZ_KBN_HNK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求代表コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SKD_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求代表配下登録年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SKD_HTR_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'請求内訳表明細出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SKU_MSO_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先コード(旧)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_COD_OLD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先マスター削除処理対象区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_MST_DSR_TSH_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'関連会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KRK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'経営主体区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_KST_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'分業標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_BNG_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'指定伝票先標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SHT_DPS_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'DCFコード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_DCF_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'保険医療機関コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_HIK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'卸連医療機関コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_OIK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引基本契約書有無標識'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TKK_UMU_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'取引基本契約書契約年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TKK_KYK_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'実績集計用得意先コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_JSS_TOK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先ランク(全社)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RNK_ALL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'得意先ランク出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TOK_RNK_OJN_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'商事会社区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SJK_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'販路区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_HNR_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'全社セグメント区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_ZSS_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'月間販売限度額'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_GHG_GKU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'総購入額(月間)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_SKN_GKU_GKN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMTDT_TOK_02MS'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE INDEX I1_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_SKD_COD
);

CREATE INDEX I2_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_TOK_SST_COD
);

CREATE INDEX I3_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_KNO_NB
);

CREATE INDEX I5_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_NHN_KYM_COD
);

CREATE INDEX I6_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_KSY_TOK_MEI_KN
);

CREATE INDEX I7_MS_AMTDT_TOK_02MS ON nouki_zaiko.MS_AMTDT_TOK_02MS (
    I_TOK_RYK_MEI_KJ
);
-- 社員マスタ
CREATE TABLE nouki_zaiko.MS_SYN (
    I_USR_ID NVARCHAR(10) NOT NULL
    ,I_SYN_MEI_KJ NVARCHAR(80)
    ,I_SYN_MEI_KN NVARCHAR(40)
    ,I_KSH_NO CHAR(3)
    ,I_KSH_MEI NVARCHAR(18)
    ,I_SZK_BNO_KHS CHAR(3)
    ,I_BU_MEI NVARCHAR(18)
    ,I_SZK_STN_NO_KHS CHAR(3)
    ,I_STN_MEI NVARCHAR(18)
    ,I_SZK_KNO_KHS CHAR(3)
    ,I_KA_MEI NVARCHAR(18)
    ,I_MAIL_ADRS VARCHAR(64) NOT NULL
    ,I_YKS_COD CHAR(3)
    ,I_YKS_MEI NVARCHAR(20)
    ,I_TEL NVARCHAR(13)
    ,I_SKS_COD CHAR(5)
    ,I_SKS_MEI NVARCHAR(20)
    ,I_KNM_BSY_COD CHAR(4)
    ,I_KNM_BSY_MEI NVARCHAR(60)
    ,I_OWN_STN_NO_NB CHAR(4)
    ,I_OWN_STN_BNO CHAR(3)
    ,I_OWN_STN_NO_GB CHAR(3)
    ,I_OWN_STN_MEI NVARCHAR(18)
    ,I_OWN_SOK_NO_NB CHAR(4)
    ,I_OWN_SOK_BNO CHAR(3)
    ,I_OWN_SOK_NO_GB CHAR(3)
    ,I_OWN_SOK_MEI NVARCHAR(18)
    ,CONSTRAINT PK_MS_SYN PRIMARY KEY(I_USR_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'社員マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'ユーザＩＤ'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_USR_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'社員名（漢字）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SYN_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'社員名（カナ）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SYN_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社ＮＯ'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'所属部ＮＯ（経費組織用）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SZK_BNO_KHS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'所属支店ＮＯ（経費組織用）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SZK_STN_NO_KHS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'所属課ＮＯ（経費組織用）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SZK_KNO_KHS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'メールアドレス'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_MAIL_ADRS';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'役職コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_YKS_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'役職名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_YKS_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'携帯電話番号'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_TEL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'職種コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SKS_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'職種名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_SKS_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'勤務場所コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_KNM_BSY_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'勤務場所名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_KNM_BSY_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自支店No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_STN_NO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自支店部№'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_STN_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自支店支店№（外部）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_STN_NO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自支店名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_STN_MEI';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自倉庫No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_SOK_NO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自倉庫部№'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_SOK_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自倉庫倉庫№（外部）'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_SOK_NO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'自倉庫名'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_SYN'
,@level2type=N'COLUMN'
,@level2name=N'I_OWN_SOK_MEI';
-- 組織マスター
CREATE TABLE nouki_zaiko.MS_AMKDT_SSK_01 (
    I_BNO CHAR(3) NOT NULL
    ,I_KNO_GB CHAR(3) NOT NULL
    ,I_KSH_NO CHAR(3) NOT NULL
    ,I_HNB_NO CHAR(3) NOT NULL
    ,I_HNB_BLK_NO CHAR(2) NOT NULL
    ,I_BUN_BLK_NO CHAR(2) NOT NULL
    ,I_STN_NO_NB CHAR(4) NOT NULL
    ,I_STN_NO_GB CHAR(3) NOT NULL
    ,I_STN_BLK_NO CHAR(2) NOT NULL
    ,I_KNO_NB CHAR(4) NOT NULL
    ,I_KSH_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_KSH_MEI_KN NVARCHAR(18) NOT NULL
    ,I_HNB_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_HNB_MEI_KN NVARCHAR(18) NOT NULL
    ,I_HNB_BLK_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_HNB_BLK_MEI_KN NVARCHAR(18) NOT NULL
    ,I_BU_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_BU_MEI_KN NVARCHAR(18) NOT NULL
    ,I_BUN_BLK_KJ NVARCHAR(18) NOT NULL
    ,I_BUN_BLK_KN NVARCHAR(18) NOT NULL
    ,I_STN_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_STN_MEI_KN NVARCHAR(18) NOT NULL
    ,I_STN_BLK_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_STN_BLK_MEI_KN NVARCHAR(18) NOT NULL
    ,I_KA_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_KA_MEI_KN NVARCHAR(18) NOT NULL
    ,I_KSH_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_HNB_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_HNB_BLK_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_BU_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_BUN_BLK_SRK_COD CHAR(3) NOT NULL
    ,I_STN_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_STN_BLK_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_KA_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_KSH_KST_YMD CHAR(8) NOT NULL
    ,I_HNB_KST_YMD CHAR(8) NOT NULL
    ,I_BU_KST_YMD CHAR(8) NOT NULL
    ,I_STN_KST_YMD CHAR(8) NOT NULL
    ,I_KA_KST_YMD CHAR(8) NOT NULL
    ,I_KA_HSH_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_SNZ_JTI_KBN CHAR(1) NOT NULL
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMKDT_SSK_01 PRIMARY KEY(I_BNO, I_KNO_GB)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'組織マスター'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_NO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_NO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_SRK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課廃止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_HSH_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'存在状態区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_SNZ_JTI_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_01'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE INDEX I1_MS_AMKDT_SSK_01 ON nouki_zaiko.MS_AMKDT_SSK_01 (
    I_KSH_NO
);

CREATE INDEX I2_MS_AMKDT_SSK_01 ON nouki_zaiko.MS_AMKDT_SSK_01 (
    I_KSH_NO
    ,I_BNO
);

CREATE INDEX I3_MS_AMKDT_SSK_01 ON nouki_zaiko.MS_AMKDT_SSK_01 (
    I_SNZ_JTI_KBN
);
-- 組織マスター
CREATE TABLE nouki_zaiko.MS_AMKDT_SSK_02 (
    I_BNO CHAR(3) NOT NULL
    ,I_KNO_GB CHAR(3) NOT NULL
    ,I_KSH_NO CHAR(3) NOT NULL
    ,I_HNB_NO CHAR(3) NOT NULL
    ,I_HNB_BLK_NO CHAR(2) NOT NULL
    ,I_BUN_BLK_NO CHAR(2) NOT NULL
    ,I_STN_NO_NB CHAR(4) NOT NULL
    ,I_STN_NO_GB CHAR(3) NOT NULL
    ,I_STN_BLK_NO CHAR(2) NOT NULL
    ,I_KNO_NB CHAR(4) NOT NULL
    ,I_KSH_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_KSH_MEI_KN NVARCHAR(18) NOT NULL
    ,I_HNB_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_HNB_MEI_KN NVARCHAR(18) NOT NULL
    ,I_HNB_BLK_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_HNB_BLK_MEI_KN NVARCHAR(18) NOT NULL
    ,I_BU_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_BU_MEI_KN NVARCHAR(18) NOT NULL
    ,I_BUN_BLK_KJ NVARCHAR(18) NOT NULL
    ,I_BUN_BLK_KN NVARCHAR(18) NOT NULL
    ,I_STN_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_STN_MEI_KN NVARCHAR(18) NOT NULL
    ,I_STN_BLK_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_STN_BLK_MEI_KN NVARCHAR(18) NOT NULL
    ,I_KA_MEI_KJ NVARCHAR(18) NOT NULL
    ,I_KA_MEI_KN NVARCHAR(18) NOT NULL
    ,I_KSH_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_HNB_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_HNB_BLK_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_BU_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_BUN_BLK_SRK_COD CHAR(3) NOT NULL
    ,I_STN_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_STN_BLK_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_KA_SRK_JNJ_COD CHAR(3) NOT NULL
    ,I_KSH_KST_YMD CHAR(8) NOT NULL
    ,I_HNB_KST_YMD CHAR(8) NOT NULL
    ,I_BU_KST_YMD CHAR(8) NOT NULL
    ,I_STN_KST_YMD CHAR(8) NOT NULL
    ,I_KA_KST_YMD CHAR(8) NOT NULL
    ,I_KA_HSH_YMD CHAR(8) NOT NULL DEFAULT '99999999'
    ,I_SNZ_JTI_KBN CHAR(1) NOT NULL
    ,I_TRK_YMD DATETIME DEFAULT GETDATE()
    ,CONSTRAINT PK_MS_AMKDT_SSK_02 PRIMARY KEY(I_BNO, I_KNO_GB)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'組織マスター'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BNO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部No.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_NO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店No.(外部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_NO_GB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロックNo.'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課No.(内部)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KNO_NB';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課名(漢字)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_MEI_KJ';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課名(カナ)'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_MEI_KN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_BLK_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BUN_BLK_SRK_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店内ブロック出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_BLK_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課出力順序コード'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_SRK_JNJ_COD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'本部開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_HNB_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'部開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_BU_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'支店開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_STN_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課開設年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_KST_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'課廃止年月日'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_KA_HSH_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'存在状態区分'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_SNZ_JTI_KBN';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'登録日時'
,@level0type=N'SCHEMA'
,@level0name=N'nouki_zaiko'
,@level1type=N'TABLE'
,@level1name=N'MS_AMKDT_SSK_02'
,@level2type=N'COLUMN'
,@level2name=N'I_TRK_YMD';

CREATE INDEX I1_MS_AMKDT_SSK_02 ON nouki_zaiko.MS_AMKDT_SSK_02 (
    I_KSH_NO
);

CREATE INDEX I2_MS_AMKDT_SSK_02 ON nouki_zaiko.MS_AMKDT_SSK_02 (
    I_KSH_NO
    ,I_BNO
);

CREATE INDEX I3_MS_AMKDT_SSK_02 ON nouki_zaiko.MS_AMKDT_SSK_02 (
    I_SNZ_JTI_KBN
);
-- 上長マスタ
CREATE TABLE shohomoto_info.MS_JYOUTYOU (
    I_USR_ID NVARCHAR(10) NOT NULL
    ,I_JT1_MAIL VARCHAR(64)
    ,I_JT2_MAIL VARCHAR(64)
    ,I_JT3_MAIL VARCHAR(64)
    ,I_JT4_MAIL VARCHAR(64)
    ,I_JT5_MAIL VARCHAR(64)
    ,CONSTRAINT PK_MS_JYOUTYOU PRIMARY KEY(I_USR_ID)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長マスタ'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'担当者ID'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_USR_ID';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長1_MAIL'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_JT1_MAIL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長2_MAIL'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_JT2_MAIL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長3_MAIL'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_JT3_MAIL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長4_MAIL'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_JT4_MAIL';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'上長5_MAIL'
,@level0type=N'SCHEMA'
,@level0name=N'shohomoto_info'
,@level1type=N'TABLE'
,@level1name=N'MS_JYOUTYOU'
,@level2type=N'COLUMN'
,@level2name=N'I_JT5_MAIL';
-- グループ全社カレンダーマスター
CREATE TABLE teian.MS_ALL_CALENDAR (
    I_KSH_NO CHAR(3) NOT NULL
    ,I_CALENDAR_YMD CHAR(8) NOT NULL
    ,I_EIGYO_FLG CHAR(1) NOT NULL
    ,I_HOL_FLG CHAR(1) NOT NULL
    ,I_HAN_EIGYO_FLG CHAR(1) NOT NULL
    ,I_NENDO AS IIF(SUBSTRING(I_CALENDAR_YMD,5,2) < '04', SUBSTRING(I_CALENDAR_YMD,1,4) - 1,SUBSTRING(I_CALENDAR_YMD,1,4))
    ,I_WEEKDAY AS DATEPART(WEEKDAY,I_CALENDAR_YMD)
    ,CONSTRAINT PK_MS_ALL_CALENDAR PRIMARY KEY(I_KSH_NO, I_CALENDAR_YMD)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'グループ全社カレンダーマスター'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'会社No.'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_KSH_NO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'カレンダー日付'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_CALENDAR_YMD';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'営業日標識'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_EIGYO_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'祝日標識'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_HOL_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'半営業日標識'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_HAN_EIGYO_FLG';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'年度'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_NENDO';

EXEC sys.sp_addextendedproperty @name=N'MS_Description'
,@value=N'曜日'
,@level0type=N'SCHEMA'
,@level0name=N'teian'
,@level1type=N'TABLE'
,@level1name=N'MS_ALL_CALENDAR'
,@level2type=N'COLUMN'
,@level2name=N'I_WEEKDAY';

CREATE INDEX I1_MS_ALL_CALENDAR ON teian.MS_ALL_CALENDAR (
    I_CALENDAR_YMD
    ,I_KSH_NO
    ,I_EIGYO_FLG
);

-- 得意先マスター
DROP SYNONYM IF EXISTS nouki_zaiko.MS_AMTDT_TOK;
CREATE SYNONYM nouki_zaiko.MS_AMTDT_TOK FOR nouki_zaiko.MS_AMTDT_TOK_01;
-- 商品マスター（システム共通）
DROP SYNONYM IF EXISTS nouki_zaiko.MS_AMSDT_SYH_SYS;
CREATE SYNONYM nouki_zaiko.MS_AMSDT_SYH_SYS FOR nouki_zaiko.MS_AMSDT_SYH_SYS_01;
-- 組織マスター
DROP SYNONYM IF EXISTS nouki_zaiko.MS_AMKDT_SSK;
CREATE SYNONYM nouki_zaiko.MS_AMKDT_SSK FOR nouki_zaiko.MS_AMKDT_SSK_01;


INSERT INTO sp_nohin.MS_DOKUJI_AUTH (
    I_USER_ID,
    I_KIKAKU_ID,
    I_USER_PWD,
    I_ROLE
)

VALUES
    (N'admin@example.com', 10002, '$2a$12$WbPtF0emeyS0RZ2orvk0deaKqWGMdTjJogTfHt85X8Zo7CcQi0YsG', 8),
    (N'admin2@example.com', 10003, '$2a$12$PXZhqV/QP8FExB4R9wrD4OqipDnMZ2B41OFNZPj/TtIS3B8CM3Rje', 16),
    (N'admin3@example.com', 10003, '$2a$12$B/MUyprnvdQ6efjSZSL1P.N2dVvRAD0UMnfZo/hhr2zDhpZJI9xCG', 8),
    (N'admin4@example.com', 10002, '$2a$12$gSz32jRQjvwCfEnSbQrH9ecFB/5IZES4BgmR4FnNK0uVcIGPRwzhe', 16);

INSERT INTO sp_nohin.MS_SYS_PRAM (
    I_TYPE,
    I_KEY_WD,
    I_KEY_NUM,
    I_VALUE_CHAR,
    I_VALUE_NUMBER,
    I_TRK_YMD,
    I_TRK_ID,
    I_KSN_YMD,
    I_KSN_ID
)
VALUES
(N'05', N'SEX', 1, N'男性', NULL, teian.func_get_DATETIME_JST(), N'TEST_USER', teian.func_get_DATETIME_JST(), N'TEST_USER'),
(N'05', N'SEX', 2, N'女性', NULL, teian.func_get_DATETIME_JST(), N'TEST_USER', teian.func_get_DATETIME_JST(), N'TEST_USER'),
(N'05', N'SEX', 9, N'適応不能', NULL, teian.func_get_DATETIME_JST(), N'TEST_USER', teian.func_get_DATETIME_JST(), N'TEST_USER'),
(N'05', N'SEX', 0, N'不明', NULL, teian.func_get_DATETIME_JST(), N'TEST_USER', teian.func_get_DATETIME_JST(), N'TEST_USER');

