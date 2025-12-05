<template>
  <!-- ヘッダ部分 -->
  <Header
    :menu-view-fg="true"
    sub-title="患者ID情報一覧"
    :kikaku-name="kikaku_nm"
  />
  <div class="customer_search_content">
    <!-- 検索条件入力欄 -->
    <div class="customer_search_menu">
      <v-container fluid class="ma-0 px-0 pt-3 pb-5">
        <v-row class="mx-0">
          <v-col :cols="mobile ? 12 : ''" class="pt-1 pb-1">
            <c-text-field
              title="患者ID"
              placeholder="検索する患者IDを入力ください"
              class="display_condition_select mr-6 w-100"
              :prependInnerIcon="mdiMagnify"
              v-model="kanj_id_txt"
              :disabled="false"
              inputmode="numeric"
          /></v-col>
          <v-col :cols="mobile ? 6 : ''" class="pt-1 pb-1">
            <c-select
              title="削除状態"
              class="display_condition_select mr-6 w-100"
              :items="deleted_flag_options"
              v-model="deleted_flag_options_def"
              :disabled="false"
          /></v-col>
        </v-row>
        <v-row />
        <v-row class="mx-0">
          <v-col :cols="mobile ? 5 : ''" class="pt-1 pb-1">
            <CVueDatePicker
              v-model:date="reg_date_st_dt"
              placeholder="登録日　開始日"
              :disabled="false"
            >
            </CVueDatePicker>
          </v-col>
          <v-col :cols="mobile ? 2 : 'auto'" class="pt-1">
            <div
              class="test_text d-flex align-center justify-center fill-height"
            >
              ～
            </div>
          </v-col>
          <v-col :cols="mobile ? 5 : ''" class="pt-1">
            <CVueDatePicker
              v-model:date="reg_date_ed_dt"
              placeholder="登録日　終了日"
              :disabled="false"
            >
            </CVueDatePicker>
          </v-col>
        </v-row>
        <v-row align="center" justify="end"  class="mx-0">
          <v-col cols="auto" />

          <v-col
            v-if="!mobile && searchResultList.length > 0"
            cols="auto"
            class="d-flex align-center pt-2 pb-0"
          >
            件数：{{ all_su }}件
          </v-col>
          <v-col
            v-if="!mobile"
            cols="auto"
            class="d-flex align-center pt-2 pb-0"
          >
            <c-btn
              class="text-black nouki_btn_outlined"
              text="クリア"
              prependIcon=""
              variant="outlined"
              @click="clearSearchCriteria()"
            />
          </v-col>
          <v-col
            v-if="!mobile"
            cols="auto"
            class="d-flex align-center pt-2 pb-0"
          >
            <c-btn
              type="submit"
              text="検索"
              class="customer_search_company_btn nouki_btn"
              @click="clearSearchResult(), triggerLoad()"
            />
          </v-col>
          <v-col
            v-if="!mobile"
            cols="auto"
            class="d-flex align-center pt-2 pb-0"
          >
            <c-btn
              type="register"
              text="新規登録"
              class="customer_search_company_btn nouki_btn"
              @click="toPatientInput(1, '', kikakuId)"
            />
          </v-col>
        </v-row>
        <!-- モバイル表示用の行 -->
        <v-row v-if="mobile" class="mx-0 d-flex justify-end align-center">
          <v-col
            v-if="searchResultList.length > 0"
            cols="auto"
            class="d-flex align-center pt-0"
          >
            件数：{{ all_su }}件
          </v-col>
          <v-col cols="auto" class="pt-0">
            <c-btn
              class="text-black nouki_btn_outlined"
              text="クリア"
              prependIcon=""
              variant="outlined"
              @click="clearSearchCriteria()"
            />
          </v-col>
        </v-row>

        <v-row v-if="mobile" class="mx-0 d-flex justify-end align-center mt-1">
          <v-col cols="auto" class="pt-0">
            <c-btn
              type="submit"
              text="検索"
              class="customer_search_company_btn nouki_btn"
              @click="clearSearchResult(), triggerLoad()"
            />
          </v-col>
          <v-col cols="auto" class="pt-0">
            <c-btn
              type="register"
              text="新規登録"
              class="customer_search_company_btn nouki_btn"
              @click="toPatientInput(1, '', kikakuId)"
            />
          </v-col>
        </v-row>
      </v-container>
    </div>
  </div>

  <!-- 検索結果 -->
  <div class="customer_search_inner">
    <v-infinite-scroll
      ref="infScroll"
      :mode="offset >= 1 && searchResultList.length < all_su 
        ? 'intersect' : 'manual'"
      class="infinite-scroll-container"
      @load="tableLoad"
    >
      <v-data-table-virtual
        density="compact"
        :headers="headers"
        :items="searchResultList"
        item-value="DCFName"
        no-data-text=""
        hover
      >
        <template #[`item.knjjh_id`]="{ item }">
          <span
            class="customer_code_item_a"
            @click="toPatientInput(2, item.knjjh_id, kikakuId)"
          >
            {{ item.knjjh_id }}
          </span>
        </template>
      </v-data-table-virtual>

      <!-- スクロール状態の slot -->
      <template #load-more></template>
      <template #empty></template>
    </v-infinite-scroll>
  </div>
  <HorizontalScrollBar :offset="offset" />
</template>

<script setup lang="ts">
import { Ref, ref, reactive, onMounted, computed, inject, nextTick, useTemplateRef, ComponentPublicInstance } from 'vue'
import { useRouter } from 'vue-router'
import Header from '@/components/view/SPHeader.vue'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import { SelectsBase } from '@/types/selects'
import  HorizontalScrollBar from '@/components/view/HorizontalScrollBar.vue'
import { Headers } from '@/types/table'
import {
  errorSnackbarKey,
  getPatientListKey,
  getMakerKey,
  getMedicineKey,
  getPatientListSearchKey,
  getPatientListCsvKey,
  getProjectNamesKey,
} from '@/util/keys'
import {
  getRequestParameterS,
  setRequestParameterR,
  setRequestParameterS,
  getAuth,
} from '@/util/cookies'

import {
  GetRequest as GetPatientListRequest,
  GetResponse as GetPatientListResponse,
} from '@/types/getPatientList'

import {
  GetRequest as GetProjectNameRequest,
  GetResponse as GetProjectNameResponse,
} from '@/types/getProjectNames'

import {
  GetRequest as GetMedicineRequest,
  GetResponse as GetMedicineResponse,
} from '@/types/getMedicine'

import {
  PatientIdInfo,
  GetRequest as GetPatientListSearchRequest,
  GetResponse as GetPatientListSearchResponse,
} from '@/types/getPatientListSearch'

import {
  GetRequest as GetPatientListCsvRequest,
  GetResponse as GetPatientListCsvResponse,
} from '@/types/getPatientListCsv'

import { GetPatientListImpl } from '@/api/impl/getPatientList'
import { GetMakerImpl } from '@/api/impl/getMaker'
import { GetMedicineImpl } from '@/api/impl/getMedicine'
import { GetPatientListSearchImpl } from '@/api/impl/getPatientListSearch'
import { GetPatientListCsvImpl } from '@/api/impl/getPatientListCsv'
import { GetProjectNamesImpl } from '@/api/impl/getProjectNames'
import {
  MakerInfoWithInits,
  MedicineInfoWithInits,
} from '@/types/getPatientList'
import {
  is_changeable,
  is_not_changeable,
  has_not_default_display,
  has_default_display,
  searchLimit,
  getStatName,
  statList,
} from '@/util/constant'
import { useDisplay } from 'vuetify'
import messageList from '@/util/message.json'
import { PatientIdInput } from '@/router/names'
import { mdiMagnify } from '@mdi/js'
import { saveAs } from 'file-saver'
import { getNowDatetime } from '@/util/systemTime'
import PatientRegister from './PatientRegister.vue'
import { PatientIdList } from '@/router/paths'
import { AuthPayload } from '@/api/impl/stub/authToken'
import { getCurrentUser } from '@/api/impl/stub/authToken'
import { jwtDecode } from 'jwt-decode'

const { mobile } = useDisplay()

// API
/** 一覧画面初期表示 */
const getPatientListApi = inject(getPatientListKey) as GetPatientListImpl

/** 薬剤リスト取得 */
const getMedicineApi = inject(getMedicineKey) as GetMedicineImpl

/** 企画名リスト取得 */
const apiGetProjectNames = inject(getProjectNamesKey) as GetProjectNamesImpl

/** 一覧画面検索 */
const getPatientListSearchApi = inject(
  getPatientListSearchKey
) as GetPatientListSearchImpl

/** 一覧CSV取得 */
const getPatientListCsvApi = inject(
  getPatientListCsvKey
) as GetPatientListCsvImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** ルーター */
const router = useRouter()

/** 無限スクロール */
const infScrollRef = useTemplateRef<ComponentPublicInstance>('infScroll')

/** 検索処理中かどうか管理するフラグ */
const isLoading = ref(false)

/** 無限スクロールの状態
 * ok：次を読み込む
 * empty：これ以上読み込まない
 * error：エラー
 */
const infiniteScrollEvents: Ref<
  ((value: 'ok' | 'empty' | 'error') => void) | undefined
> = ref()


// const decoded = jwtDecode<AuthPayload>(token)

/** 検索条件：削除済みフラグ */
const deleted_flag_options_def: Ref<string> = ref<string>('')
/** 検索条件：性別 */
const gender_options_def: Ref<string> = ref<string>('')

/** 検索条件：患者ID */
const kanj_id_txt: Ref<string> = ref<string>('')

/** 検索条件：登録開始日 */
const reg_date_st_dt: Ref<string> = ref<string>('')
/** 検索条件：登録終了日 */
const reg_date_ed_dt: Ref<string> = ref<string>('')
/** 検索条件：生年月日 */
const birth_dt: Ref<string> = ref<string>('')
/** 検索条件：主治医 */
const knjjh_shuji: Ref<string> = ref<string>('')
/** 登録日 */
const trk_ymd: Ref<string> = ref<string>('')
/** 診療科名 */
const knjjh_sinryoka_nm: Ref<string> = ref<string>('')
/** 投与（処方）開始予定日 */
const knjjh_toyo_st_ymd: Ref<string> = ref<string>('')
/** 投与（処方）本数 */
const knjjh_toyo_honsu: Ref<string> = ref<string>('')
/** 投与（処方）量/回or日 */
const knjjh_toyo_ryo_kai_days: Ref<string> = ref<string>('')
/** 医療機関名 */
const knjjh_iryokikan_nm: Ref<string> = ref<string>('')
/** 企画ID */
const kikakuId: Ref<string> = ref<string>('')
/** 企画リスト */
const kikaku_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])

/** 性別リスト */
const gender_options: Array<SelectsBase> = [
  { title: '不明', value: '0' },
  { title: '男性', value: '1' },
  { title: '女性', value: '2' },
  { title: '適用不能', value: '9' },
]

/** 削除済みフラグリスト */
const deleted_flag_options: Array<SelectsBase> = [
  { title: '未削除', value: '0' },
  { title: '削除済み', value: '1' },
  { title: '全て', value: '' },
]

/** 総件数 */
const all_su = ref<number>(0)
/** 開始行 */
const sta_row = ref<number>(0)
/** 終了行 */
const end_row = ref<number>(0)

// /** EPLフラグ */
// const isEpl: Ref<boolean> = ref<boolean>(false)
/** 企画名 */
const kikaku_nm: Ref<string> = ref<string>('')

/** 一覧表示情報（API）　*/
const searchResultList: Ref<Array<PatientIdInfo>> = ref<Array<PatientIdInfo>>(
  []
)

/** 検索回数 */
const offset: Ref<number> = ref(0)

/** ヘッダー（モバイル表示） */
const mobileHeaders: Array<Headers> = [
  {
    key: 'knjjh_id',
    title: '患者ID',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'trk_ymd',
    title: '登録日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_dlt_fg',
    title: '削除状態',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_iryokikan_mei',
    title: '医療機関名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'shinryoka_mei',
    title: '診療科名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'ishi_mei',
    title: '医師名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'pt_id_for_hco',
    title: '院内識別番号',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_initial',
    title: '患者イニシャル',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'knjjh_sex',
    title: '性別',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '2%',
  },
  {
    key: 'knjjh_birthday',
    title: '生年月日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_weight',
    title: '体重',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'toyo_shoho_start_ymd',
    title: '投与(処方)開始予定日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'toyo_shoho_su',
    title: '投与(処方)数',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'toyo_shoho_ryo',
    title: '投与(処方)量',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
]

/** ヘッダー（PC表示） */
const pcHeaders: Array<Headers> = [
  {
    key: 'knjjh_id',
    title: '患者ID',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'trk_ymd',
    title: '登録日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_dlt_fg',
    title: '削除状態',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_iryokikan_mei',
    title: '医療機関名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'shinryoka_mei',
    title: '診療科名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'ishi_mei',
    title: '医師名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'pt_id_for_hco',
    title: '院内識別番号',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_initial',
    title: '患者イニシャル',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'knjjh_sex',
    title: '性別',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '2%',
  },
  {
    key: 'knjjh_birthday',
    title: '生年月日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '4%',
  },
  {
    key: 'knjjh_weight',
    title: '体重',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'toyo_shoho_start_ymd',
    title: '投与(処方)開始予定日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'toyo_shoho_su',
    title: '投与(処方)数',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
  {
    key: 'toyo_shoho_ryo',
    title: '投与(処方)量',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '3%',
  },
]

/** ヘッダー */
const headers = computed(() => {
  return mobile.value ? mobileHeaders : pcHeaders
})

/**
 * 一覧画面検索
 */
// const patientListSearch: () => Promise<void> = async () => {
//   const request: GetPatientListSearchRequest = {
//     limit: searchLimit,
//     offset: offset.value,
//     kanjj_id: kanj_id_txt.value,
//     trk_ymd_stt: reg_date_st_dt.value,
//     trk_ymd_end: reg_date_ed_dt.value,
//     knjjh_dlt_fg: deleted_flag_options_def.value,
//   }

//   const res: GetPatientListSearchResponse = (await getPatientListSearchApi.get(
//     request
//   )) as GetPatientListSearchResponse

//   if (res.nb_err_cod !== '200') {
//     // ネットワーク関連エラー
//     snackbar!.value.showIfNetworkError(res.nb_err_cod)
//     if (res.nb_err_cod === '404') {
//       // 検索結果が取得できない場合、スナックバーを表示する
//       snackbar!.value.show(messageList.E000002)
//       throw new Error()
//     }
//     return
//   }
//   console.log('offset=', offset.value)

//   //取得データを設定する
//   searchResultList.value = res.knj_inf.map((info) => {
//     // 性別,メール送信ステータス,削除フラグの名称を取得
//     const gender = gender_options.find((opt) => opt.value === info.knjjh_sex)
//     const deleted_flag = deleted_flag_options.find(
//       (opt) => opt.value === info.knjjh_dlt_fg
//     )
//     return {
//       ...info,
//       gender_name: gender ? gender.title : '不明',
//       i_knjjh_del_stat: deleted_flag ? deleted_flag.title : '',
//     } as PatientIdInfo
//   })
//   offset.value++
//   all_su.value = res.all_su
//   end_row.value = res.end_row
//   sta_row.value = res.sta_row
// }
/**
 * 一覧画面検索
 */
const patientListSearch: () => Promise<void> = async () => {
  // 処理が実行中の場合
  if (isLoading.value) return
  isLoading.value = true

  const request: GetPatientListSearchRequest = {
    limit: searchLimit,
    offset: offset.value * searchLimit + 1,
    knjjh_id: kanj_id_txt.value,
    trk_ymd_stt: reg_date_st_dt.value,
    trk_ymd_end: reg_date_ed_dt.value,
    knjjh_dlt_fg: deleted_flag_options_def.value,
  }

  const res = (await getPatientListSearchApi.get(
    request
  )) as GetPatientListSearchResponse

  // 処理が終了した場合
  isLoading.value = false

  if (res.nb_err_cod !== '200') {
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      snackbar!.value.show(messageList.E000034)
      throw new Error()
    }
    if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000036)
      throw new Error()
    }
    return
  }

  searchResultList.value = searchResultList.value.concat(
    res.knj_inf
  )

  // 次回開始行
  offset.value++

  // 件数情報を更新
  all_su.value = res.all_su
  end_row.value = res.end_row
  sta_row.value = res.sta_row
  // console.log('end_row2=',end_row.value,' offset2=',offset.value)

  // 現在の取得件数が総件数よりも少ない場合は、次回の検索を行うようにする
  // そうでない場合は、これ以上検索しない
  if (all_su.value <= searchResultList.value.length) {
    // これ以上検索しない
    throw new Error()
  }
}

/** 無限ロードを発火させる */
const triggerLoad: () => Promise<void> = async () => {
  if (infScrollRef.value) {
    infScrollRef.value.$emit('load', { side: 'end', done() {} })
  }
}

/** 
 * スクロールが一番下まで達した際のイベント 
 */
const tableLoad: ({
  done,
}: {
  done: (status: 'error' | 'loading' | 'empty' | 'ok') => void
}) => Promise<void> = async ({
  done,
}: {
  done: (status: 'error' | 'loading' | 'empty' | 'ok') => void
}) => {
  infiniteScrollEvents.value = done
  try {
    await patientListSearch()
    done('ok')
  } catch (e) {
    done('empty')
  }
}


/** 患者ID入力画面遷移 */
const toPatientInput: (
  mode: Number,
  knjjh_id: string,
  kikaku_id: string
) => void = (mode: Number, knjjh_id: string, kikaku_id: string) => {
  // cookieのrequestParameterを更新
  encodeRequestParameter(knjjh_id, kikaku_id)
  setRequestParameterS(mode.toString())
  router.push({ name: PatientIdInput })
}

/** cookieのrequestParameterを更新 */
const encodeRequestParameter: (knjjh_id: string, kikaku_id: string) => void = (
  knjjh_id: string,
  kikaku_id: string
) => {
  const rpJson = `{"knjjh_id": "${knjjh_id}","kikaku_id": "${kikaku_id}"}`

  // UTF-8バイト配列に変換
  const utf8Bytes = new TextEncoder().encode(rpJson)

  // Base64エンコード
  const base64String = btoa(String.fromCharCode(...utf8Bytes))

  // Base64URL形式に変換
  const base64URLString = base64String
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/, '')

  setRequestParameterR(base64URLString)
}

/** 検索条件削除 */
const clearSearchCriteria: () => Promise<void> = async () => {
  kanj_id_txt.value = ''
  deleted_flag_options_def.value = ''
  reg_date_st_dt.value = ''
  reg_date_ed_dt.value = ''

}

/** 検索結果初期化 */
const clearSearchResult = async () => {
  if (infiniteScrollEvents.value) {
    infiniteScrollEvents.value('ok')
  }
  offset.value = 0
  searchResultList.value = []
  all_su.value = 0
  sta_row.value = 0
  end_row.value = 0
}

/**
 * 初期表示処理
 */
onMounted(async (): Promise<void> => {
  await getProjectNameList()
  if( kikaku_options.value.length > 0 && getProjectIds().length > 0){
  const kikakuItem = kikaku_options.value.find(
    (entry) => entry.value === getProjectIds()[0]
  )
  kikaku_nm.value = String(kikakuItem?.title).slice(0, 80)
  }
  else{
    snackbar!.value.show(messageList.E000039)
    kikaku_nm.value = ''
  }
})
// JWTからプロジェクトIDを取得
function getProjectIds(): string[] {
  const token = getAuth()
  if (!token) return []
  const decoded = (jwtDecode as any)(token) as AuthPayload
  return decoded.projectId ? String(decoded.projectId).split(',') : []
}
const getProjectNameList: () => Promise<void> = async () => {
  const param: GetProjectNameRequest = {}
  const res: GetProjectNameResponse = (await apiGetProjectNames.get(
    param
  )) as GetProjectNameResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    kikaku_options.value = []
    return
  }
  kikaku_options.value = res.lst_kkk_inf.map((x) => {
    return { title: x.kkk_nm, value: x.kkk_no }
  })
}
</script>
<style scoped>
:deep(.v-infinite-scroll--vertical) {
  display: flex;
  flex-direction: column;
  overflow-y: unset;
}
</style>
<style scoped>
:deep(.v-infinite-scroll--vertical) {
  display: flex;
  flex-direction: column;
  overflow-y: unset;
}
:deep(.v-table__wrapper) {
  overflow-x: hidden !important;
}
.v-checkbox * {
  /* テキストボックスの高さ */
  --v-input-control-height: 36px !important;
  /* テキストボックスの入力部分の上下のパディングの値 */
  --v-input-padding-top: 6px !important;
  --v-field-padding-bottom: 6px !important;
}
</style>