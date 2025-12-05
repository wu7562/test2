<template>
  <v-dialog v-model="dialogShow" class="force-full-width">
    <v-card class="w-100 h-100">
      <v-container style="font-size: large">
        <v-form ref="form">
          <v-row class="d-flex align-center"
            ><v-col cols="auto" style="color: red">＊</v-col
            ><v-col class="py-1 pl-0"
              ><c-text-area
                v-model:input="perscriptionName"
                variant="outlined"
                density="compact"
                hide-details="auto"
                label="医療機関名"
                :rules="[!isEmptyPhoneNumber || requireRule('医療機関名')]"
                maxlength="100"
                rows="1"
                auto-grow
              ></c-text-area></v-col
          ></v-row>
          <v-row class="d-flex align-center"
            ><v-col cols="auto" style="color: red">＊</v-col
            ><v-col class="py-1 pl-0"
              ><v-select
                v-model="prefecture"
                variant="outlined"
                density="compact"
                :items="prefectureList"
                item-title="prf_nm"
                item-value="prf_cod"
                hide-details="auto"
                label="都道府県"
                no-data-text=""
                :rules="[!isEmptyPhoneNumber || requireRule('都道府県')]"
              ></v-select></v-col
          ></v-row>
          <v-row class="d-flex align-center"
            ><v-col cols="auto" style="visibility: hidden">＊</v-col
            ><v-col class="py-1 pl-0"
              ><c-text-area
                v-model:input="address"
                variant="outlined"
                density="compact"
                :hide-details="true"
                label="住所"
                maxlength="100"
                rows="1"
                auto-grow
              ></c-text-area></v-col
          ></v-row>
          <v-row class="d-flex align-center"
            ><v-col cols="auto" style="color: red">＊</v-col
            ><v-col class="py-1 pl-0"
              ><v-text-field
                v-model="phoneNumber"
                type="tel"
                variant="outlined"
                density="compact"
                hide-details="auto"
                label="電話番号（-なし）"
                @input="validatePhoneNumber"
                maxlength="13"
                :rules="[
                  !isEmptyPerscriptionNameAndPrefecture ||
                    requireRule('電話番号'),
                ]"
              ></v-text-field></v-col
          ></v-row>
          <v-row>
            <v-col class="pt-1 pb-0" style="color: red; font-size: x-small"
              >※医療機関名と都道府県を入力するか電話番号を入力ください。</v-col
            >
          </v-row>
          <v-row class="d-flex justify-end">
            <v-col
              v-if="prescriptionSearchResultList.length > 0"
              cols="auto"
              class="d-flex align-center"
              >件数：{{ prescriptionSearchAllResultCount }}件
            </v-col>
            <v-col cols="auto">
              <c-btn
                class="nouki_btn"
                style="border: thin solid #106bcc"
                text="クリア"
                prependIcon=""
                color="#fff"
                :disabled="false"
                @click="clearSearchCriteria()"
              ></c-btn>
            </v-col>
            <v-col cols="auto">
              <c-btn
                class="nouki_btn"
                text="検索"
                prependIcon=""
                color=""
                :disabled="false"
                @click="clearSearchResult(), triggerLoad()"
              ></c-btn> </v-col
          ></v-row>
          <v-row
            ><v-col class="pa-0">
              <v-infinite-scroll
                ref="infScroll"
                :mode="
                  searchCount >= 1 &&
                  prescriptionSearchResultList.length <
                    prescriptionSearchAllResultCount
                    ? 'intersect'
                    : 'manual'
                "
                class="infinite-scroll-container"
                @load="tableLoad"
              >
                <v-data-table-virtual
                  density="compact"
                  :headers="headers"
                  :items="prescriptionSearchResultList"
                  item-value="DCFName"
                  no-data-text=""
                  hover
                  @click:row="selectResult"
                >
                </v-data-table-virtual>
                <template #load-more></template>
                <template #empty></template> </v-infinite-scroll></v-col
          ></v-row>
        </v-form>
      </v-container>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import {
  onMounted,
  Ref,
  ref,
  inject,
  watch,
  useTemplateRef,
  ComponentPublicInstance,
  computed,
} from 'vue'
import CBtn from '@/components/control/CBtn.vue'
import CTextArea from '@/components/control/CTextArea.vue'
import {
  errorSnackbarKey,
  getPrefectureKey,
  getMedicalDcfSearchKey
} from '@/util/keys'

import { setPrePrfCod, getPrePrfCod, deletePrePrfCod } from '@/util/cookies'

import {
  MedicalInfo,
  GetRequest as DcfSearchGetRequest,
  GetResponse as DcfSearchGetResponse,
} from '@/types/getMedicalDcfSearch'

import {
  PrefectureInfo,
  GetRequest as PrefectureGetRequest,
  GetResponse as PrefectureGetResponse,
} from '@/types/getPrefecture'
import { Headers } from '@/types/table'
import { GetPrefectureImpl } from '@/api/impl/getPrefecture'
import { GetMedicalDcfSearchImpl } from '@/api/impl/getMedicalDcfSearch'
import { searchLimit } from '@/util/constant'
import messageList from '@/util/message.json'
import { wait } from '@/util/promises'
import { de } from 'vuetify/locale'

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 無限スクロール */
const infScrollRef = useTemplateRef<ComponentPublicInstance>('infScroll')

/** 県リスト取得 */
const apiGetPrefecture = inject(getPrefectureKey) as GetPrefectureImpl

/** DCFコード検索 */
const apiGetMedicalDcfSearch = inject(getMedicalDcfSearchKey) as GetMedicalDcfSearchImpl

/**
 * props　表示項目
 */
interface Props {
  dialogShowProp: boolean
}
defineProps<Props>()

/** ダイアログ開閉フラグ */
const dialogShow = defineModel<boolean>('dialogShowProp')

const emit = defineEmits<{
  (e: 'selectResult', v: MedicalInfo): void
}>()

/** 都道府県リスト */
const prefectureList: Ref<Array<PrefectureInfo>> = ref([])

/** 検索条件：医療機関名名（カナ） */
const perscriptionName: Ref<string> = ref('')
/** 検索条件：都道府県 */
const prefecture: Ref<string> = ref('')
/** 検索条件：住所 */
const address: Ref<string> = ref('')
/** 検索条件：電話番号 */
const phoneNumber: Ref<string> = ref('')

/** 検索回数 */
const searchCount: Ref<number> = ref(0)

/** 検索結果 */
const prescriptionSearchResultList: Ref<Array<MedicalInfo>> = ref([])

/** 総検索結果件数 */
const prescriptionSearchAllResultCount: Ref<number> = ref(0)

/** 入力フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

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

/** 検索結果ヘッダー */
const headers: Array<Headers> = [
  {
    class: '',
    key: 'pre_nm',
    title: '医療機関名',
    sortable: false,
    tdAlign: 'left',
    width: 'auto',
  },
  {
    class: '',
    key: 'pre_adr',
    title: '住所',
    sortable: false,
    tdAlign: 'left',
    width: '30%',
  },
  {
    class: '',
    key: 'pre_tel_no',
    title: '電話番号',
    sortable: false,
    tdAlign: 'left',
    width: '20%',
  },
]

/** 検索結果行選択時 */
const selectResult = (
  event: MouseEvent,
  { item }: { item: MedicalInfo }
) => {
  // 医療機関名検索ダイアログを閉じ、選択情報を親画面に送信
  emit('selectResult', item)
  dialogShow.value = false
}

/** 都道府県一覧取得 */
const getPrefecture: () => Promise<void> = async () => {
  const request: PrefectureGetRequest = {}

  const res: PrefectureGetResponse = (await apiGetPrefecture.get(
    request
  )) as PrefectureGetResponse

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000033)
    }
    return
  }
  //取得データを設定する
  prefectureList.value = res.prf_inf
}

/** バリデーションチェック */
const formCheck: () => Promise<void> = async () => {
  const { valid }: { valid: boolean } = await form.value?.validate()
  if (valid) {
    await getDcfSearch()
  }
}

/** 医療機関名検索 */
const getDcfSearch: () => Promise<void> = async () => {
  // 処理が実行中の場合
  if (isLoading.value) return
  isLoading.value = true

  // 検索条件：都道府県の値を確認
  if (prefecture.value != null && prefecture.value !== '') {
    // 都道府県の値が設定されている場合は、cookieに設定（新規登録または上書き）
    setPrePrfCod(prefecture.value)
  } else {
    // 都道府県の値が設定されていない場合は、cookieの値を確認
    const prePrfCod = getPrePrfCod()
    console.log('cookie=' + prePrfCod)
    if (prePrfCod != null && prePrfCod !== '') {
      // cookieが設定されている場合は、cookieを削除する（「空の値で上書き」はできないため）
      console.log('delete cookie')
      deletePrePrfCod()
    }
  }

  const request: DcfSearchGetRequest = {
    limit: searchLimit,
    offset: searchCount.value * searchLimit + 1,
    pre_nm: perscriptionName.value,
    pre_prf_cod: prefecture.value,
    pre_adr: address.value,
    pre_tel_no: phoneNumber.value,
  }
  const res: DcfSearchGetResponse = (await apiGetMedicalDcfSearch.get(
    request
  )) as DcfSearchGetResponse

  // 処理が終了した場合
  isLoading.value = false

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000002)
      throw new Error()
    }
    return
  }

  // 取得データを設定する
  // 検索結果
  prescriptionSearchResultList.value =
    prescriptionSearchResultList.value.concat(res.lst_pre_inf)
  // 検索回数
  searchCount.value++
  // 総検索件数
  prescriptionSearchAllResultCount.value = res.all_su

  // 現在の取得件数が総件数よりも少ない場合は、次回の検索を行うようにする
  // そうでない場合は、これ以上検索しない
  if (
    prescriptionSearchAllResultCount.value <=
    prescriptionSearchResultList.value.length
  ) {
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

/** 検索条件初期化 */
const clearSearchCriteria: () => void = () => {
    form.value?.reset()
}

/** 検索結果初期化 */
const clearSearchResult: () => void = () => {
  if (infiniteScrollEvents.value) {
    infiniteScrollEvents.value('ok')
  }
  searchCount.value = 0
  prescriptionSearchResultList.value = []
  prescriptionSearchAllResultCount.value = 0
}

/** スクロールが一番下まで達した際のイベント */
const tableLoad: ({
  done,
}: {
  done: (status: 'error' | 'loading' | 'empty' | 'ok') => void
}) => Promise<void> = async ({
  done,
}: {
  done: (status: 'error' | 'loading' | 'empty' | 'ok') => void
}) => {
  //初回検索では検索されないようにする
  infiniteScrollEvents.value = done
  try {
    await formCheck()
    done('ok')
  } catch (e) {
    done('empty')
  }
}

/**
 * 医療機関名と都道府県の両方が空かどうか
 * （両方が空なら、電話番号は必須になる）
 */
 const isEmptyPerscriptionNameAndPrefecture = computed(() => {
  return (
    (perscriptionName.value == null || perscriptionName.value === '') &&
    (prefecture.value == null || prefecture.value === '')
  )
})

/**
 * 電話番号が空かどうか
 * （空なら、医療機関名と都道府県は必須になる）
 */
const isEmptyPhoneNumber = computed(() => {
  return phoneNumber.value == null || phoneNumber.value === ''
})

/** 必須項目チェック */
const requireRule = (fieldName: string) => {
  return (value: string) => {
    return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/** 電話番号は半角数字のみを受け付ける */
const validatePhoneNumber = () => {
  // 全角数字は半角にする
  phoneNumber.value = phoneNumber.value.replace(/[０-９]/g, function (s) {
    return String.fromCharCode(s.charCodeAt(0) - 65248)
  })
  // その他の文字は削除する（つまり半角数字のみを受け付ける）
  phoneNumber.value = phoneNumber.value.replace(/[^0-9]/g, '')
}

/** 医療機関名検索ダイアログの開閉時処理 */
watch(dialogShow, async (newDialogShow) => {
  /** 医療機関名情報検索ダイアログが閉じる際 */
  if (!newDialogShow) {
    // 検索条件、検索結果をリセットする
    // リセットしているところが画面に映らないように、少し待つ
    await wait(100)
    clearSearchCriteria()
    clearSearchResult()
  } else {
    /** 医療機関名情報検索ダイアログが開く際 */
    // 検索条件、検索結果をリセットする
    clearSearchCriteria()
    clearSearchResult()

    // 都道府県リストを取得する
    await getPrefecture()

    // cookieに都道府県コードが設定されている場合は、検索条件：都道府県に設定する
    const prePrfCod = getPrePrfCod()
    if (prePrfCod != null && prePrfCod !== '') {
      prefecture.value = prePrfCod
    }
  }
})
</script>
<style>
.force-full-width.v-dialog > .v-overlay__content {
  width: 100% !important;
}
</style>
