<template>
  <!-- ヘッダ部分 -->
  <Header
    :menu-view-fg="true"
    sub-title="納品可否一覧"
    :kikaku-name="kikaku_nm"
  />
  <div class="customer_search_content">
    <!-- 検索条件入力欄 -->
    <div class="customer_search_menu">
      <v-container fluid class="ma-0 px-0 pt-3 pb-5">
        <v-form ref="form">
          <v-row class="mx-0">
            <v-col :cols="''" class="pt-1 pb-1">
              <c-text-field
                title="患者ID"
                placeholder="検索する患者IDを入力ください"
                class="display_condition_select mr-6 w-100"
                :prependInnerIcon="mdiMagnify"
                v-model="knjjh_id_options_def"
                :disabled="false"
                inputmode="numeric"
            /></v-col>
            <v-col :cols="''" class="pt-1 pb-1">
              <v-row>
                <v-col cols="auto"><span style="position: relative; top: 8px;">納品可否：</span></v-col>
                <v-col>
                  <v-checkbox
                    label="依頼"
                    class="display_condition_select mr-6 w-100"
                    v-model="nouhin_kahi_handan_kekka_irai_options_def"
                    :disabled="false"
                    checked:
                /></v-col>
                <v-col
                  ><v-checkbox
                    label="納品可"
                    class="display_condition_select mr-6 w-100"
                    v-model="nouhin_kahi_handan_kekka_nouhinka_options_def"
                    :disabled="false"
                    checked:
                /></v-col>
                <v-col
                  ><v-checkbox
                    label="差し戻し"
                    class="display_condition_select mr-6 w-100"
                    v-model="nouhin_kahi_handan_kekka_sashimodoshi_options_def"
                    :disabled="false"
                    checked:
                /></v-col>
                <v-col
                  ><v-checkbox
                    label="削除"
                    class="display_condition_select mr-6 w-100"
                    v-model="nouhin_kahi_handan_kekka_sakujo_options_def"
                    :disabled="false"
                    checked:
                /></v-col> </v-row
            ></v-col>
            <v-col :cols="''" class="pt-1 pb-1">
              <c-select
                title="企画名"
                class="display_condition_select mr-6 w-100 override_disabled"
                :items="kikaku_options"
                v-model="kikaku_id_options_def"
                :disabled="!isGamenMode"
                :rules="[requireRule('企画名')]"
            /></v-col>
          </v-row>
          <v-row class="mx-0">
            <v-col :cols="''" class="pt-1 pb-1">
              <CVueDatePicker
                v-model:date="irai_kaishi_ymd_options_def"
                placeholder="依頼日開始日"
                :disabled="false"
              >
              </CVueDatePicker>
            </v-col>
            <v-col :cols="'auto'" class="pt-1">
              <div
                class="test_text d-flex align-center justify-center fill-height"
              >
                ～
              </div>
            </v-col>
            <v-col :cols="''" class="pt-1">
              <CVueDatePicker
                v-model:date="irai_shuryo_ymd_options_def"
                placeholder="依頼日終了日"
                :disabled="false"
              >
              </CVueDatePicker>
            </v-col>
            <v-col cols="full" />
            <v-col
              v-if="searchResultList.length > 0"
              cols="auto"
              class="d-flex align-center pt-1 pb-1"
            >
              件数：{{ all_su }}件
            </v-col>
            <v-col cols="auto" class="pt-2 pb-0">
              <c-btn
                class="text-black nouki_btn_outlined"
                text="クリア"
                prependIcon=""
                variant="outlined"
                @click="clearSearchCriteria()"
            /></v-col>
            <v-col cols="auto" class="pt-2 pb-0">
              <c-btn
                type="submit"
                text="検索"
                class="customer_search_company_btn nouki_btn"
                @click="validateCheck()"
            /></v-col>
            <v-col v-if="isGamenMode" cols="auto" class="pt-2 pb-0">
              <c-btn
                type="register"
                text="依頼入力"
                class="customer_search_company_btn nouki_btn"
                @click="toDeliveryRequestInput(registerMode, '', '')"
            /></v-col>
            </v-row>
        </v-form>
      </v-container>
    </div>
  </div>

  <!-- 検索結果 -->
  <div class="customer_search_inner">
    <!-- 検索結果テーブル -->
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
        no-data-text=""
        hover
      >
        <template #[`item.knjjh_id`]="{ item }">
          <span v-if="!(isGamenMode === false && item.nohin_kahi_cd === 3)"
            class="customer_code_item_a"
            @click="toDeliveryRequestInput(viewMode, item.nohinkahi_joho_id, String(item.nohin_kahi_cd))"
            >{{ item.knjjh_id }}</span
          >
          <span v-else>{{ item.knjjh_id }}</span>
        </template>
      </v-data-table-virtual>
      <template #load-more></template>
      <template #empty></template>
    </v-infinite-scroll>
  </div>
  <!-- 画面下部横スクロール -->
  <HorizontalScrollBar 
    :offset ="offset">
  </HorizontalScrollBar>
</template>

<script setup lang="ts">
import { Ref, ref, reactive, onMounted, computed, inject, useTemplateRef, ComponentPublicInstance } from 'vue'
import { useRouter } from 'vue-router'
import Header from '@/components/view/SPHeader.vue'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import  HorizontalScrollBar from '@/components/view/HorizontalScrollBar.vue'
import { SelectsBase } from '@/types/selects'
import { Headers } from '@/types/table'
import { registerMode, viewMode, updateMode } from '@/util/constant'
import {
  errorSnackbarKey,
  getPatientListKey,
  getDeliveryRequestListKey,
  getSPOrderListCsvKey,
  getProjectNamesKey
} from '@/util/keys'
import {
  setRequestParameterN,
  getAuth,
} from '@/util/cookies'

import {
  DeliveryRequestListInfo,
  GetRequest as GetDeliveryRequestListRequest,
  GetResponse as GetDeliveryRequestListResponse,
} from '@/types/getDeliveryRequestList'

import {
  KikakuInfo,
  GetRequest as GetProjectNamesRequest,
  GetResponse as GetProjectNamesResponse,
} from '@/types/getProjectNames'

import { GetDeliveryRequestListImpl } from '@/api/impl/getDeliveryRequestList'
import { GetProjectNamesImpl} from '@/api/impl/getProjectNames'
import { searchLimit } from '@/util/constant'
import { useDisplay } from 'vuetify'
import messageList from '@/util/message.json'
import { DeliveryRequestInput, DeliveryRequestPossibilityInput } from '@/router/names'
import { mdiAlertOutline, mdiMagnify } from '@mdi/js'
import { log } from 'console'


// API
/** 企画名プルダウンリスト取得 */
const getProjectNamesApi = inject(
  getProjectNamesKey
) as GetProjectNamesImpl

/** 納品可否依頼一覧検索 */
const getDeliveryRequestListApi = inject(
  getDeliveryRequestListKey
) as GetDeliveryRequestListImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 送信フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

/** 企画名 */
const kikaku_nm: Ref<string> = ref<string>('')
/** 画面モードフラグ  true：依頼入力用、false：可否判断用 */
const isGamenMode: Ref<boolean> = ref<boolean>(true)

// Cookie
/** Cookie AuthToken role */
const cookieAuthTokenRole: Ref<number> = ref<number>(0)
/** Cookie AuthToken projectId */
const cookieAuthTokenProjectId: Ref<string> = ref<string>('')
/** Cookie AuthToken projectIds */
const cookieAuthProjectIds: Ref<string[]> = ref([])

/** リクエストパラメータN(モデル) */
type RequestParameterN = {
  mode: number,
  nohinkahiJohoId: string,
  nouhinKahiCd: string,
  kikakuNm: string
}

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

// 検索条件
/** 検索条件：患者ID */
const knjjh_id_options_def: Ref<string> = ref<string>('')
/** 検索条件：納品可否判断結果_依頼 */
const nouhin_kahi_handan_kekka_irai_options_def: Ref<boolean> = ref<boolean>(false)
/** 検索条件：納品可否判断結果_納品可 */
const nouhin_kahi_handan_kekka_nouhinka_options_def: Ref<boolean> = ref<boolean>(false)
/** 検索条件：納品可否判断結果_差し戻し */
const nouhin_kahi_handan_kekka_sashimodoshi_options_def: Ref<boolean> = ref<boolean>(false)
/** 検索条件：納品可否判断結果_削除 */
const nouhin_kahi_handan_kekka_sakujo_options_def: Ref<boolean> = ref<boolean>(false)
/** 検索条件：企画ID */
const kikaku_id_options_def: Ref<string> = ref<string>('')
/** 検索条件：依頼開始日 */
const irai_kaishi_ymd_options_def: Ref<string> = ref<string>('')
/** 検索条件：依頼終了日 */
const irai_shuryo_ymd_options_def: Ref<string> = ref<string>('')

/** 企画名リスト */
const kikaku_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])

/** 総件数 */
const all_su = ref<number>(0)
/** 終了行 */
const end_row = ref<number>(0)

/** 納品可否依頼一覧情報　*/
const searchResultList: Ref<Array<DeliveryRequestListDisplayInfo>> = ref<Array<DeliveryRequestListDisplayInfo>>([])
/** 納品可否依頼一覧情報（モデル） */
type DeliveryRequestListDisplayInfo = {
  /** 製品名/規格/容量 */
  seihin_mei_kikaku_yoryo: string
} & DeliveryRequestListInfo

/** 検索回数 */
const offset: Ref<number> = ref(0)

/** ヘッダー */
const headers: Array<Headers> = [
  {
    key: 'knjjh_id',
    title: '患者ID',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'kikaku_mei',
    title: '企画名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'nohin_kahi',
    title: '納品可否',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'trk_ymd',
    title: '依頼日',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'shoho_moto_iryokikan_mei',
    title: '処方元医療機関名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '8%',
  },
  {
    key: 'shinryoka_mei',
    title: '診療科名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'ishi_mei',
    title: '医師名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '6%',
  },
  {
    key: 'seihin_mei_kikaku_yoryo',
    title: '製品名/規格/容量',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '13%',
  },
  {
    key: 'toyo_vial_count',
    title: '数量',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
  {
    key: 'kibo_shoho_yotei_ymd',
    title: '納品予定日(希望納期)',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
  {
    key: 'tok_ryk_mei_kj',
    title: '納品先施設名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
  {
    key: 'shiten_tanto_mei',
    title: 'スズケン支店名・担当者名',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
  {
    key: 'tok_tel_no',
    title: '電話番号',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
  {
    key: 'tok_fax_no',
    title: 'FAX番号',
    sortable: false,
    tdAlign: 'left',
    class: '',
    width: '7%',
  },
]

/** 必須項目チェック */
const requireRule = (fieldName: string) => {
  return (value: string) => {
      return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/**
 * 企画名一覧取得
 */
const projectNames: () => Promise<void> = async () => {
  // リクエストを設定
  const request: GetProjectNamesRequest = {}

  // 企画名一覧取得APIを呼び出す。
  const res: GetProjectNamesResponse = (await getProjectNamesApi.get(
    request
  )) as GetProjectNamesResponse

   if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000048.replace('{0}', '企画名'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000048.replace('{0}', '企画名'))
    }
    return
  }

  // 取得結果をプルダウンリストに設定
  kikaku_options.value = kikaku_options.value.concat(
      res.lst_kkk_inf.filter((x) => cookieAuthProjectIds.value.includes(x.kkk_no)).map((x) => {
        return { title: x.kkk_nm.slice(0, 80), value: x.kkk_no }  
      })
    )
}

/** 入力項目バリデーションチェック */
const validateCheck: () => Promise<void> = async () => {
  // バリデーションチェック
  const { valid }: { valid: boolean } = await form.value?.validate()

  if (valid ) {
    // チェックOKの場合、納品可否依頼一覧検索を行う
    await clearSearchResult()
    await triggerLoad()
  }
}

/**
 * 納品可否依頼一覧検索
 */
const getDeliveryRequestList: () => Promise<void> = async () => {
  // 処理が実行中の場合
  if (isLoading.value) return
  isLoading.value = true

  // リクエストを設定
  const request: GetDeliveryRequestListRequest = {
    limit: searchLimit,
    offset: offset.value * searchLimit + 1,
    knjjh_id: knjjh_id_options_def.value,
    nohin_kahi_handan_kekka_irai: nouhin_kahi_handan_kekka_irai_options_def.value ? '1' : '0',
    nohin_kahi_handan_kekka_nouhinka: nouhin_kahi_handan_kekka_nouhinka_options_def.value ? '1' : '0',
    nohin_kahi_handan_kekka_sashimodoshi: nouhin_kahi_handan_kekka_sashimodoshi_options_def.value ? '1' : '0',
    nohin_kahi_handan_kekka_sakujo: nouhin_kahi_handan_kekka_sakujo_options_def.value ? '1' : '0',
    kikaku_id: kikaku_id_options_def.value,
    irai_kaishi_ymd: irai_kaishi_ymd_options_def.value === null ? '' : irai_kaishi_ymd_options_def.value,
    irai_shuryo_ymd: irai_shuryo_ymd_options_def.value === null ? '' : irai_shuryo_ymd_options_def.value, 
  }

  // 納品可否依頼一覧APIを呼び出す。
  const res: GetDeliveryRequestListResponse = (await getDeliveryRequestListApi.get(
    request
  )) as GetDeliveryRequestListResponse

  // 処理が終了した場合
  isLoading.value = false

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000040)
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000040)
    }
    return
  }

  // 取得データを設定する
  const searchResultListEdit : DeliveryRequestListDisplayInfo[] = res.sp_nohin.map(
    (info) => {
      return info as DeliveryRequestListDisplayInfo
    }
  )
  searchResultListEdit.forEach((info) => {
    // 製品名/規格/容量を設定
    info.seihin_mei_kikaku_yoryo = (`${info.seihin_mei ? info.seihin_mei : ''}/${info.kikaku_yoryo ? info.kikaku_yoryo : ''}`)
  })
  searchResultList.value = searchResultList.value.concat(
    searchResultListEdit
  )

  offset.value++
  all_su.value = res.all_su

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
    await getDeliveryRequestList()
    done('ok')
  } catch (e) {
    done('empty')
  }
  
}

/** 
 * 納品可否明細画面遷移 
 */
const toDeliveryRequestInput: (mode: number, nohinkahiJohoId: string, nouhinKahiCd: string) => void = (
  mode: number,
  nohinkahiJohoId: string,
  nouhinKahiCd: string,
) => {
  const paramJson = creatRequestParameterNJson(mode, nohinkahiJohoId, nouhinKahiCd)
  setRequestParameterN(encodeBase64Url(paramJson))
  if (isGamenMode.value) {
    // 納品可否明細(納品可否依頼入力/閲覧)に遷移
    router.push({ name: DeliveryRequestInput })
  } else {
    // 納品可否明細(納品可否判断入力)に遷移
    router.push({ name: DeliveryRequestPossibilityInput })
  }
}

/** 
 * ビット判定(4のビットが立っている場合trueを返す) 
 */
const hasBitTest = (value: number) => {
  return (value & 0b0100) !== 0
}
/** 
 * 一覧画面初期表示 
 */
const getDeliveryRequestListInit: () => Promise<void> = async () => {
  // roleから画面のモードを判断
  // roleに4が含まれる場合、依頼入力用、それ以外の場合、可否判断用
  isGamenMode.value = hasBitTest(cookieAuthTokenRole.value)

  // 企画名一覧取得
  await projectNames()
  if (isGamenMode.value) {
    // 依頼入力用の場合
    // ヘッダーに表示する企画名を空文字(表示なし)に設定
    kikaku_nm.value = ''
    // 検索条件．企画名を設定
    kikaku_id_options_def.value = kikaku_options.value[0]?.value ? kikaku_options.value[0].value : ''
    // 検索条件．納品可否：差し戻しをtrue(チェックON)に設定
    nouhin_kahi_handan_kekka_sashimodoshi_options_def.value = true
  } else {
    // 納品可否判断用の場合
    if (kikaku_options.value.length > 0 ) {
      // ヘッダーに表示する企画名を設定
      const kikakuItem = kikaku_options.value.find(entry => entry.value === cookieAuthTokenProjectId.value)
      kikaku_nm.value = String(kikakuItem?.title)
      // 検索条件．企画名を設定
      kikaku_id_options_def.value = cookieAuthTokenProjectId.value
    } else {
      kikaku_nm.value = ''
      kikaku_id_options_def.value = ''
    }
    // 検索条件．納品可否：依頼をtrue(チェックON)に設定
    nouhin_kahi_handan_kekka_irai_options_def.value = true
  }
}

/** 
 * 検索条件削除 
 */
const clearSearchCriteria: () => Promise<void> = async () => {
  knjjh_id_options_def.value = ''
  if (isGamenMode.value) {
    // 依頼入力用の場合 
    // 検索条件．納品可否：依頼をfalse(チェックOFF)に設定
    nouhin_kahi_handan_kekka_irai_options_def.value = false
    // 検索条件．納品可否：差し戻しをtrue(チェックON)(初期状態)に設定
    nouhin_kahi_handan_kekka_sashimodoshi_options_def.value = true
    // 検索条件．企画名を未入力に設定
    kikaku_id_options_def.value = kikaku_options.value[0]?.value ? kikaku_options.value[0].value : ''
  } else {
    // 依頼入力用の場合 
    // 検索条件．納品可否：依頼をtrue(チェックON)(初期状態)に設定
    nouhin_kahi_handan_kekka_irai_options_def.value = true
    // 検索条件．納品可否：差し戻しをfalse(チェックOFF)に設定
    nouhin_kahi_handan_kekka_sashimodoshi_options_def.value = false
  }
  // 検索条件．納品可否：納品可をfalse(チェックOFF)に設定
  nouhin_kahi_handan_kekka_nouhinka_options_def.value = false
  // 検索条件．納品可否：削除をfalse(チェックOFF)に設定
  nouhin_kahi_handan_kekka_sakujo_options_def.value = false
  // 検索条件．依頼日開始日を未入力に設定
  irai_kaishi_ymd_options_def.value = ''
  // 検索条件．依頼日終了日を未入力に設定
  irai_shuryo_ymd_options_def.value = ''
}

/** 
 * 検索結果初期化 
 */
const clearSearchResult: () => void = () => {
  if (infiniteScrollEvents.value) {
    infiniteScrollEvents.value('ok')
  }
  offset.value = 0
  searchResultList.value = []
  all_su.value = 0
}

/**
 * Base64URLにエンコード
 */
function encodeBase64Url(value:string) {
  // UTF-8バイト配列に変換
  const utf8Bytes = new TextEncoder().encode(value)
  // Base64エンコード
  const base64String = btoa(String.fromCharCode(...utf8Bytes))
  // Base64URL形式に変換
  const base64URLString = base64String
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/, '')
  
    return base64URLString
}

/**
 * Base64URLをデコード
 */
function decodeBase64Url(base64URLString: string) {
  // Base64URL を Base64 に変換
  let base64 = base64URLString.replace(/-/g, '+').replace(/_/g, '/')

  // 4の倍数になるようにパディングを追加
  while (base64.length % 4) {
    base64 += '='
  }

  // Base64 をデコードして Uint8Array に変換
  const binaryString = atob(base64)
  const bytes = new Uint8Array(binaryString.length)
  for (let i = 0; i < binaryString.length; i++) {
    bytes[i] = binaryString.charCodeAt(i)
  }

  // Uint8Array を UTF-8 の文字列にデコード
  return new TextDecoder().decode(bytes)
}

/**
 * リクエストパラメータNjson作成
 */
const creatRequestParameterNJson = (valMode: number, valNohinkahiJohoId: string, valNouhinKahiCd: string) => {
  const requestParameterN: RequestParameterN = {
    mode: valMode,
    nohinkahiJohoId: valNohinkahiJohoId,
    nouhinKahiCd: valNouhinKahiCd,
    kikakuNm: kikaku_nm.value,
  }
  return JSON.stringify(requestParameterN)
}

/**
 * 初期表示処理
 */
onMounted(async (): Promise<void> => {
  // cookieからroleとprojectIdとprojectIdsを取得
  const jwtPayload = getAuth().split('.')[1]
  const jwtPayloadJson = decodeBase64Url(jwtPayload)
  const jwtList = JSON.parse(jwtPayloadJson)
  cookieAuthTokenRole.value = Number(jwtList.role)
  cookieAuthProjectIds.value = jwtList.projectId ? String(jwtList.projectId).split(',') : []
  cookieAuthTokenProjectId.value = cookieAuthProjectIds.value[0]

  await getDeliveryRequestListInit()
})
</script>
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
<style>
/** 非活性時文字を黒くする。 */
.override_disabled .v-field.v-field--disabled {
  opacity: 1 !important;
  background-color: #f6f6f6 !important;
}
</style>