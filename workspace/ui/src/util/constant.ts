import { ref } from 'vue'
/** MSAPIURL */
export const msUserUrl: string = '/ms'

/** 本部APIURL */
export const hnbUserUrl: string = '/honbu'

/** MoveURL_状況一覧 */
export const moveURL_Honbu: string = '/honbu'

/** MoveURL_一覧 */
export const moveURL_List: string = '/orderlist'

/** MoveURL_処方元医療機関情報 */
export const moveURL_Input: string = '/orderinput'

/** MoveURL_エラー */
export const moveURL_Error: string = '/#/error'

/** MoveURL_モックメニュー */
export const moveURL_MockMenu: string = '/#/mockMenu'

/** MoveURL_患者ID一覧 */
export const moveURL_Patient: string = '/patientinfo'

/** MoveURL_SP注文一覧 */
export const moveURL_SPOrder: string = '/ms/#spOrderList'

/** MoveURL_SP販売実績一覧 */
export const moveURL_SPSaleAchive: string = '/situationlist'

/** MoveURL alias - 依頼一覧 */
export const moveURL_OrderList = moveURL_List
/** MoveURL alias - 依頼入力 */
export const moveURL_OrderInput = moveURL_Input
/** MoveURL alias - 状況一覧 */
export const moveURL_SituationList = moveURL_SPSaleAchive
/** MoveURL alias - 患者情報 */
export const moveURL_PatientInfo = moveURL_Patient

/** 本部フラグ設定値（判定用） */
export const judge_honbu_flag: number = 1

/** 依頼入力モード */
export const registerMode: number = 1

/** 閲覧モード */
export const viewMode: number = 2

/** 修正モード */
export const updateMode: number = 3

/** 納品可否判断結果：未判断 */
export const mihandan: string = '0'

/** 納品可否判断結果：納品可 */
export const nohinka: string = '1'

/** 納品可否判断結果：差し戻し */
export const sashimodoshi: string = '2'

/** APIからの返却値：未入力状態　0 */
export const pre_stat_flg_notEntered: number = 0

/** APIからの返却値：入力済状態  1 */
export const pre_stat_flg_entered: number = 1

/** 処方元医療機関診療科/処方医師名 不明あり　0 */
export const stat_unknown: number = 1

/** 処方元医療機関/診療科/処方医師名 不明なし　1 */
export const stat_known: number = 1

/** 会社～得意先担当者 変更可　0 */
export const is_changeable: number = 0

/** 会社～得意先担当者 変更不可　1 */
export const is_not_changeable: number = 1

/** 会社～得意先担当者 デフォルト表示なし　0 */
export const has_not_default_display: number = 1

/** 会社～得意先担当者 デフォルト表示あり　1 */
export const has_default_display: number = 1

/** 一度の検索で取得する最大件数 */
export const searchLimit: number = 50

export const confirmRequired = ref(false)

export const confirmAbandonDialog = ref(false)

export const pendingAction = ref<null | (() => void | Promise<void>)>(null)

/** 状態 コードと名称の対応 */
const statList = {
  '0': '0',
  '1': '1',
  '2': '2',
  '3': '3',
  '4': '4',
} as const

/** 状態 コードと名称の対応 */
export type statList = (typeof statList)[keyof typeof statList]

export const getStatName = (statCode: statList) => {
  switch (statCode) {
    case statList['0']:
      return '未'
    case statList['1']:
      return '済'
    case statList['2']:
      return '済（不明あり）'
    case statList['3']:
      return '再'
    case statList['4']:
      return '再（不明あり）'
    default:
      return ''
  }
}

/** 納品可否依頼入力項目ID */
export enum DeliveryRequestKomokuId {
  KOMOKU_ID_KIKAKU_MEI = 'I_KIKAKU_ID',
  KOMOKU_ID_KNJJH_ID = 'I_KNJJH_ID',
  KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI = 'I_SHOHO_MOTO_IRYOKIKAN_MEI',
  KOMOKU_ID_SHOHO_MOTO_DCF_COD = 'I_SHOHO_MOTO_DCF_COD',
  KOMOKU_ID_SHINRYOKA_MEI = 'I_SHINRYOKA_MEI',
  KOMOKU_ID_ISHI_MEI = 'I_ISHI_MEI',
  KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO = 'I_SEIHIN_MEI',
  KOMOKU_ID_TOYO_VIAL_COUNT = 'I_TOYO_VIAL_COUNT',
  KOMOKU_ID_JUHACHU_YMD = 'I_JUHACHU_YMD',
  KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD = 'I_KIBO_SHOHO_YOTEI_YMD',
  KOMOKU_ID_TOYO_YOTEI_YMD = 'I_TOYO_YOTEI_YMD',
  KOMOKU_ID_TOK_COD = 'I_TOK_COD',
  KOMOKU_ID_SHITEN_TANTO_MEI = 'I_SHITEN_TANTO_MEI',
  KOMOKU_ID_TOK_TEL_NO = 'I_TOK_TEL_NO',
  KOMOKU_ID_TOK_FAX_NO = 'I_TOK_FAX_NO',
  KOMOKU_ID_ENDOYUZA_SHISETSU_MEI = 'I_ENDOYUZA_SHISETSU_MEI',
  KOMOKU_ID_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU = 'I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU',
  KOMOKU_ID_BIKO1 = 'I_BIKO_1',
  KOMOKU_ID_BIKO2 = 'I_BIKO_2',
  KOMOKU_ID_BIKO3 = 'I_BIKO_3',
  KOMOKU_ID_BIKO4 = 'I_BIKO_4',
  KOMOKU_ID_BIKO5 = 'I_BIKO_5',
}

/**症例入力項目ID */
export enum ShoreInputKomokuId {
  KOMOKU_ID_TOYO_YMD = 'I_TOYO_YMD',
  KOMOKU_ID_SHOHO_YMD = 'I_SHOHO_YMD',
  KOMOKU_ID_TOYO_KAISU = 'I_TOYO_COUNT',
  KOMOKU_ID_TOYO_Ryo = 'I_TOYO_VIAL_COUNT',
  KOMOKU_ID_SHOHO_Days = 'I_SHOHO_DAYS',
  KOMOKU_ID_NEXT_SHOHO_YMD = 'I_NEXT_TOYO_YMD',
  KOMOKU_ID_MR_RENRAKU = 'I_MR_RNRK_ZKU',
  KOMOKU_ID_BIKO1 = 'I_BIKO_1',
  KOMOKU_ID_BIKO2 = 'I_BIKO_2',
  KOMOKU_ID_BIKO3 = 'I_BIKO_3',
  KOMOKU_ID_BIKO4 = 'I_BIKO_4',
  KOMOKU_ID_BIKO5 = 'I_BIKO_5',
}
/**
 * 患者ID情報入力項目ID
 */
export enum PatientIdInputKomokuId {
  /** 患者ID */
  KNJJH_ID = 'I_KNJJH_ID',
  /** 医療機関名 */
  KNJJH_IRYOKIKAN_MEI = 'I_KNJJH_IRYOKIKAN_MEI',
  /** 医療機関DCFコード */
  KNJJH_IRYOKIKAN_DCF = 'I_KNJJH_IRYOKIKAN_DCF',
  /** 診療科名 */
  SHINRYOKA_MEI = 'I_SHINRYOKA_MEI',
  /** 医師名 */
  ISHI_MEI = 'I_ISHI_MEI',
  /** 院内識別番号 */
  PT_ID_FOR_HCO = 'I_PT_ID_FOR_HCO',
  /** 患者イニシャル */
  KNJJH_INITIAL = 'I_KNJJH_INITIAL',
  /** 性別 */
  KNJJH_SEX = 'I_KNJJH_SEX',
  /** 生年月日 */
  KNJJH_BIRTHDAY = 'I_KNJJH_BIRTHDAY',
  /** 体重 */
  KNJJH_WEIGHT = 'I_KNJJH_WEIGHT',
  /** 検査名① */
  KENSA_1_MEI = 'I_KENSA_1_MEI',
  /** 検査名①有無 */
  KENSA_1_UMU = 'I_KENSA_1_UMU',
  /** 検査名② */
  KENSA_2_MEI = 'I_KENSA_2_MEI',
  /** 検査名②有無 */
  KENSA_2_UMU = 'I_KENSA_2_UMU',
  /** 接種済みワクチン */
  SESSHUZUMI_WAKUCHIN_MEI = 'I_SESSHUZUMI_WAKUCHIN_MEI',
  /** 接種済みワクチン有無 */
  SESSHUZUMI_WAKUCHIN_UMU = 'I_SESSHUZUMI_WAKUCHIN_UMU',
  /** 治療歴 */
  CHIRYOREKI_MEI = 'I_CHIRYOREKI_MEI',
  /** 治療歴有無 */
  CHIRYOREKI_UMU = 'I_CHIRYOREKI_UMU',
  /** 投与（処方）開始予定日 */
  TOYO_SHOHO_START_YMD = 'I_TOYO_SHOHO_START_YMD',
  /** 投与（処方）本数 */
  TOYO_SHOHO_SU = 'I_TOYO_SHOHO_SU',
  /** 投与（処方）量 */
  TOYO_SHOHO_RYO = 'I_TOYO_SHOHO_RYO',
  /** 備考1 */
  BIKO_1 = 'I_BIKO_1',
  /** 備考2 */
  BIKO_2 = 'I_BIKO_2',
  /** 備考3 */
  BIKO_3 = 'I_BIKO_3',
  /** 備考4 */
  BIKO_4 = 'I_BIKO_4',
  /** 備考5 */
  BIKO_5 = 'I_BIKO_5',
}
