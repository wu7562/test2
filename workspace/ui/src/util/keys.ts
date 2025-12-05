import type { InjectionKey, Ref } from 'vue'
// component
import ErrorSnackbar from '../components/view/ErrorSnackbar.vue'
import InfoSnackbar from '../components/view/InfoSnackbar.vue'
// API
import { ApiModel } from '@/api/interface/apiModel'
import { RequestBase, ResponseBase } from '@/types/http'

/**
 * エラースナックバー Injectionキー
 */
export const errorSnackbarKey = Symbol() as InjectionKey<
  Ref<InstanceType<typeof ErrorSnackbar>>
>

/**
 * インフォスナックバー Injectionキー
 */
export const infoSnackbarKey = Symbol() as InjectionKey<
  Ref<InstanceType<typeof InfoSnackbar>>
>

/**
 * ログイン API Injectionキー
 */
export const loginKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * ログインメッセージ API Injectionキー
 */
export const loginMessageKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * パスワード初回設定 API Injectionキー
 */
export const passwordFirstTimeKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * パスワード変更 API Injectionキー
 */
export const passwordKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * デバイス登録削除 API Injectionキー
 */
export const deviceUpdateKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 提案明細取得 API Injectionキー
 */
export const getOrderProposalKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 得意先検索 API Injectionキー
 */
export const searchCustomerKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 得意先一覧取得 API Injectionキー
 */
export const customerKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 提案確定 API Injectionキー
 */
export const proposalsConfirmKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * メール通知設定 API Injectionキー
 */
export const mailNotificationKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 提案履歴 API Injectionキー
 */
export const getProposalsHistoryKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 予定日取得 API Injectionキー
 */
export const dueDateKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * ログイン-社員 API Injectionキー
 */
export const synloginKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 所属者一覧取得 API Injectionキー
 */
export const getMembersKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 所属者解除 API Injectionキー
 */
export const removeMemberKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 施設情報更新 API Injectionキー
 */
export const updateCustomerFacilityKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 処方元情報取得 API Injectionキー
 */
export const getPrescriptionSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 処方元情報更新 API Injectionキー
 */
export const prescriptionUpdateKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID情報取得 API Injectionキー
 */
export const getPatientSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID情報更新 API Injectionキー
 */
export const patientUpdateKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 処方元一覧検索 API Injectionキー
 */
export const getMedicalDcfSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 医療機関一覧検索 API Injectionキー
 */
export const getDcfSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 都道府県名一覧取得 API Injectionキー
 */
export const getPrefectureKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 一覧画面初期表示 API Injectionキー
 */
export const getPrescriptionListKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 一覧画面初期表示 API Injectionキー
 */
export const getPatientListKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 会社 API Injectionキー
 */
export const getCompanyKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 営業部 API Injectionキー
 */
export const getSalesDepartmentKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 支店一覧取得 API Injectionキー
 */
export const getBranchesKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 課一覧取得 API Injectionキー
 */
export const getSectionsKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 得意先担当者一覧取得 API Injectionキー
 */
export const getAssigneesKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 企画名一覧取得 API Injectionキー
 */
export const getProjectNamesKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * メーカー API Injectionキー
 */
export const getMakerKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 薬剤 API Injectionキー
 */
export const getMedicineKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 薬剤名・規格/容量取得 API Injectionキー
 */
export const getDrugKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 一覧画面検索 API Injectionキー
 */
export const getPrescriptionListSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 一覧画面検索 API Injectionキー
 */
export const getPrescriptionListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 処方元状況一覧取得 API Injectionキー
 */
export const getPrescriptionStatusListKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 処方元状況一覧CSV取得 API Injectionキー
 */
export const getPrescriptionStatusListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * システム設定値取得 API Injectionキー
 */
export const getSystemSettingsKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID情報一情報覧画面検索 API Injectionキー
 */
export const getPatientListSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID情報一覧画面CSV API Injectionキー
 */
export const getPatientListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID情報詳細表示　API Injectionキー
 */
export const getPrescriptionDispKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否依頼一覧検索 API Injectionキー
 */
export const getDeliveryRequestListKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否初期表示 API Injectionキー
 */
export const getDeliveryRequestInitKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品先得意先取得 API Injectionキー
 */
export const getDeliveryCustomerKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否依頼入力 API Injectionキー
 */
export const createDeliveryRequestKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否依頼内容修正 API Injectionキー
 */
export const updateDeliveryRequestKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否削除 API Injectionキー
 */
export const deleteDeliveryRequestKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否判断入力 API Injectionキー
 */
export const decideDeliveryRequestKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否明細(納品可否依頼入力)検索 API Injectionキー
 */
export const getPatientIdSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否明細(納品可否依頼入力)前回納品表示 API Injectionキー
 */
export const getPatientIdSearchChangeKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * SP納品可否一覧画面CSV API Injectionキー
 */
export const getSPOrderListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * SP納品可否入力画面検索 API Injectionキー
 */
export const getSPOrderSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * SP納品可否入力画面更新 API Injectionキー
 */
export const spOrderUpdateKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 状況一覧画面初期表示 API Injectionキー
 */
export const getStatusListInitKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 状況一覧画面検索 API Injectionキー
 */
export const getStatusListSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 状況一覧画面CSV API Injectionキー
 */
export const getStatusListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 返品・取消画面初期表示 API Injectionキー
 */
export const getCancelReturnInitKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 返品・取消画面登録 API Injectionキー
 */
export const RegistCancelReturnKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 症例明細画面初期表示 API Injectionキー
 */
export const getSPMedicalCaseInitKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 症例明細画面更新 API Injectionキー
 */
export const updateMedicalCaseKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 症例明細画面更新 API Injectionキー
 */
export const registMedicalCaseKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID入力画面初期表示 API Injectionキー
 */
export const spStatusPatientIdInputInitKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID入力(結合先一覧) API Injectionキー
 */
export const ConnectionCandidatesKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 患者ID入力 API Injectionキー
 */
export const spStatusPatientIdInputKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * 納品可否判断入力画面検索 API Injectionキー
 */
export const getNohinKahiHandanKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

/**
 * SP症例一覧画面検索 API Injectionキー
 */
export const getSPMedicalCaseListSearchKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * SP症例一覧画面CSV API Injectionキー
 */
export const getSPMedicalCaseListCsvKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 患者ID情報削除　API Injectionキー
 */
export const patientDeleteKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 患者ID情報新規登録　API Injectionキー
 */
export const patientRegistKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>

export const updatePatientKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
export const getPatientIdDetailKey= Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
/**
 * 入力可否制御取得 API Injectionキー
 */
export const getInputControlKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
export const getSexKey = Symbol() as InjectionKey<
  ApiModel<RequestBase, ResponseBase>
>
