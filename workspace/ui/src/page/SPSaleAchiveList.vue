<template>
  <!-- ヘッダ部分 -->
  <Header :menu-view-fg="true" sub-title="状況一覧" />
  <div class="customer_search_content">
    <!-- 検索条件入力欄 -->
    <div class="customer_search_menu">
      <v-container fluid class="ma-0 px-0 pt-3 pb-5">
        <v-row class="mx-0">
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="会社"
              maxlength="30"
              class="display_condition_select mr-6 w-100"
              :items="company_options"
              v-model="company_options_def"
              :disabled="!kshChangeableFlag"
              @update:model-value="onCompanyChange"
          /></v-col>
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="営業部"
              maxlength="30"
              class="display_condition_select mr-6 w-100"
              :items="eigyobu_options"
              v-model="eigyobu_options_def"
              :disabled="
                company_options_def == null ||
                company_options_def === '' ||
                !buChangeableFlag
              "
              @update:model-value="onEigyobuChange"
          /></v-col>
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="支店名"
              maxlength="30"
              class="display_condition_select mr-6 w-100"
              :items="siten_options"
              v-model="siten_options_def"
              :disabled="
                eigyobu_options_def==null ||
                eigyobu_options_def===''||
                !sitenChangeableFlag
              "
              @update:model-value="onSitenChange"
            />
          </v-col>
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="課"
              maxlength="30"
              class="display_condition_select mr-6 w-100"
              :items="ka_options"
              v-model="ka_options_def"
              :disabled="
                siten_options_def==null ||
                siten_options_def===''||
                !kaChangeableFlag
              "
            />
          </v-col>
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="状態(患者ID)"
              class="display_condition_select mr-6 w-100"
              :items="status_kanjaId"
              v-model="stat_kanj_id_options_def"
          /></v-col>
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="状態(症例情報)"
              class="display_condition_select mr-6 w-100"
              :items="status_medicalCase"
              v-model="stat_syorei_options_def"
          /></v-col>
        </v-row>
        <v-row class="mx-0">
          <v-col :cols="mobile ? 6 : 2" class="pt-1 pb-1">
            <c-select
              title="企画名"
              class="display_condition_select mr-6 w-100"
              :items="kkk_options"
              v-model="kikaku_options_def"
          /></v-col>
          <v-col :cols="mobile ? 12 : 2" class="pt-1 pb-1">
            <c-text-field
              label="患者ID"
              placeholder="検索する患者IDを入力ください"
              :prependInnerIcon="mdiMagnify"
              v-model="spa_knjjh_id"
              class="display_condition_select mr-6 w-100"
              inputmode="numeric"
              
          /></v-col>
    
          <v-col :cols="mobile ? 5 : 2" class="pt-1 pb-1">
            <CVueDatePicker
              title="売上開始日"
              v-model:date="sale_date_st"
              placeholder="売上開始日"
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
          <v-col :cols="mobile ? 5 : 2" class="pt-1">
            <CVueDatePicker
              v-model:date="sale_date_ed"
              placeholder="売上終了日"
              :disabled="false"
            >
            </CVueDatePicker>
          </v-col>

          <!--空白のカラム-->
          <v-col :cols="mobile ? 0 : 4" />
        </v-row>

        <v-row  class="mx-0 align-center">
          <v-col cols="full" />
          <v-col
            v-if="!mobile && searchResultList.length > 0"
            cols="auto"
            class="d-flex align-center pt-2 pb-0"
          >
            件数：{{ all_su }}件
          </v-col>

          <v-col v-if="!mobile" cols="auto" class="pt-2 pb-0">
            <c-btn
              class="text-black nouki_btn_outlined"
              text="csv出力"
              prependIcon=""
              variant="outlined"
              :disabled="false"
              @click="downloadSPSaleAchiveListCsv()"
            />
          </v-col>
          <v-col v-if="!mobile" cols="auto" class="pt-2 pb-0">
            <c-btn
              class="text-black nouki_btn_outlined"
              offset="8"
              text="クリア"
              prependIcon=""
              variant="outlined"
              @click="clearSearchCriteria()"
          /></v-col>
          <v-col v-if="!mobile" cols="auto" class="pt-2 pb-0">
            <c-btn
              type="submit"
              text="検索"
              class="customer_search_company_btn nouki_btn"
              @click="clearSearchResult(), triggerLoad()"
          /></v-col>
          
        </v-row>

        <!-- モバイル表示用の行 -->
        <v-row v-if="mobile" class="mx-0 d-flex justify-end">
          <v-col
            v-if="searchResultList.length > 0"
            cols="auto"
            class="d-flex align-center pt-0"
          >
            件数：{{ all_su }}件
          </v-col>
          <!-- <v-col cols="auto" class="pt-0">
            <c-btn
              class="text-black nouki_btn_outlined"
              text="csv出力"
              prependIcon=""
              variant="outlined"
              :disabled="false"
              @click="downloadSPSaleAchiveListCsv()"
            />
          </v-col> -->
          <v-col cols="auto" class="pt-0">
            <c-btn
              class="text-black nouki_btn_outlined"
              text="クリア"
              prependIcon=""
              variant="outlined"
              @click="clearSearchCriteria()"
          /></v-col>

          <v-col cols="auto" class="pt-0">
            <c-btn
              type="submit"
              text="検索"
              class="customer_search_company_btn nouki_btn"
              @click="clearSearchResult(), triggerLoad()"
          /></v-col>
        </v-row>
      </v-container>
    </div>
  </div>

  <!-- 検索結果 -->
  <div class="customer_search_inner">
    <!-- 検索結果テーブル -->
    <v-infinite-scroll
      ref="infScroll"
      :mode=" searchCount >= 1 && searchResultList.length < all_su ?'intersect' : 'manual' "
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
        
        <!-- 返品/取消 -->
        <template #[`item.ret_del_link`]="{ item }">
          <td style="width: 10%; white-space: nowrap;">
            <template v-if=" item.toyo_vial_count == ''  && item.uriage_num == ''">
              
              <span>{{ '受注取消/返品' }}</span>
            </template>
            <template v-else>
              <span
                class="customer_code_item_a"
                @click="toReturnCancelInput(item.dpy_bno, item.dpy_kno_gb, item.dpy_no,item.dpy_lno,item.dpy_ymd,item.uriage_ymd,item.nohinkahi_joho_id)"
              >

              {{ item.ret_del_link }}
              </span>
            </template>
          </td>
        </template>

        <!-- 納品先施設名 -->
        <template #[`item.tok_ryk_mei_kj`]="{ item }">
          <template v-if="item.tok_name_link">
            <span
              class="customer_code_item_a"
              @click="decideNavigationTarget
                (item.nohinkahi_joho_id,item.dpy_bno, item.dpy_kno_gb, item.dpy_no,item.dpy_lno,item.dpy_ymd,item.uriage_ymd)"
            >
              {{ item.tok_name_link }} 
            </span>
          </template>
          <template v-else>
            <span>{{ item.tok_ryk_mei_kj }}</span>
          </template>
          
        </template>
        
      </v-data-table-virtual>
      <template #load-more></template>
      <template #empty></template>
    </v-infinite-scroll>
  </div>
  <!--画面下部横スクロール-->
  <HorizontalScrollBar
    :offset="searchCount">
  </HorizontalScrollBar>
</template>

<script setup lang="ts">
import { Ref, ref, reactive, onMounted, computed, inject, AriaAttributes, useTemplateRef, ComponentPublicInstance } from 'vue'
import { useRouter } from 'vue-router'
import Header from '@/components/view/SPHeader.vue'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import { SelectsBase } from '@/types/selects'
import { Headers } from '@/types/table'
import {
  errorSnackbarKey,
  getPrescriptionListKey,
  getCompanyKey,
  getSalesDepartmentKey,
  getBranchesKey,
  getSectionsKey,
  getProjectNamesKey,
  getStatusListInitKey,
  getStatusListSearchKey,
  getStatusListCsvKey,
  getNohinKahiHandanKey,
  spStatusPatientIdInputInitKey
  
} from '@/util/keys'
import {
  getRequestParameterS,
  setRequestParameterS,
  getRequestParameterH,
  setRequestParameterH,
  setRequestParameterJ,
  getAuth
} from '@/util/cookies'

// import {
//   GetRequest as GetPrescriptionListRequest,
//   GetResponse as GetPrescriptionListResponse,
// } from '@/types/getPrescriptionList'

import {
  GetRequest as GetCompanyRequest,
  GetResponse as GetCompanyResponse,
} from '@/types/getCompany'

import {
  GetRequest as GetSalesDepartmentRequest,
  GetResponse as GetSalesDepartmentResponse,
} from '@/types/getSalesDepartment'

import {
  GetRequest as GetBranchesRequest,
  GetResponse as GetBranchesResponse,
}from '@/types/getBranches'

import {
  GetRequest as GetSectionsRequest,
  GetResponse as GetSectionsResponse
}from '@/types/getSections'

import {
  GetRequest as GetProjectNamesRequest,
  GetResponse as GetProjectNamesResponse
}from '@/types/getProjectNames'

import {
  StatusListInfo,
  GetRequest as GetStatusListSearchRequest,
  GetResponse as GetStatusListSearchResponse,
} from '@/types/getStatusListSearch'

import{
  GetRequest as GetStatusListInitRequest,
  GetResponse as GetStatusListInitResponse
}from '@/types/getStatusListInit'

import {
  GetRequest as GetSPStatusPatientIdInputInitRequest,
  GetResponse as GetSPStatusPatientIdInputInitResponse
}from '@/types/getSPStatusPatientIdInputInit'

import{
  GetRequest as GetSPMedicalCaseInitRequest,
  GetResponse as GetSPMedicalCaseInitResponse
}from '@/types/getSPMedicalCaseInit'

import{
  GetRequest as GetReturnCancelInitRequest,
  GetResponse as GetReturnCancelInitResponse
}from '@/types/getReturnCancelInit'


import {
  GetRequest as GetSPSaleAchiveListCsvRequest,
  GetResponse as GetSPSaleAchiveListCsvResponse,
} from '@/types/getSPSaleAchiveListCsv'

// import { PatientIdInfo } from '@/types/getPatientListSearch'

// import { GetPrescriptionListImpl } from '@/api/impl/getPrescriptionList'
import { GetCompanyImpl } from '@/api/impl/getCompany'
import { GetSalesDepartmentImpl } from '@/api/impl/getSalesDepartment'
import { GetBranchesImpl } from '@/api/impl/getBranches'
import { GetSectionsImpl } from '@/api/impl/getSections'
import { GetProjectNamesImpl } from '@/api/impl/getProjectNames'
import { GetStatusListInitImpl } from '@/api/impl/getStatusListInit'
import { GetStatusListSearchImpl } from '@/api/impl/getStatusListSearch'
import { GetStatusListCsvImpl } from '@/api/impl/getStatusListCsv'
import {
  KaishaInfoWithInits,
  EigyobuInfoWithInits,
  ShitenInfoWithInits,
  KaInfoWithInits
} from '@/types/getStatusListInit'
import {
  searchLimit,
  is_changeable,
  has_default_display,
  viewMode,
  registerMode,
} from '@/util/constant'
import { useDisplay } from 'vuetify'
import messageList from '@/util/message.json'
import {
  ReturnCancelInput,
  SPMedicalCaseInput,
  SPStatusPatientIdInput,
} from '@/router/names'
import { saveAs } from 'file-saver'
import { getNowDatetime } from '@/util/systemTime'
import { GetSPStatusPatientIdInputInitImpl } from '@/api/impl/getSPStatusPatientIdInputInit'
import { getOffset } from 'vuetify/lib/components/VSlider/slider.mjs'
import { all } from 'axios'
import HorizontalScrollBar from '@/components/view/HorizontalScrollBar.vue'
import { formatTextTemplate } from 'vuetify/lib/labs/VPie/utils.mjs'
import { mdiMagnify } from '@mdi/js'
import { watch } from 'vue'
import { HttpHelper } from '@/api/impl/httpHelper'
import { RequestBase,ResponseBase } from '@/types/http'
import { AxiosResponse } from 'axios'

const { mobile } = useDisplay()

// API
/** 会社リスト取得 */
const getCompanyApi = inject(getCompanyKey) as GetCompanyImpl

/** 営業部リスト取得 */
const getSalesDepartmentApi = inject(getSalesDepartmentKey) as GetSalesDepartmentImpl

/**支店名リスト取得*/
const getBranchApi=inject(getBranchesKey) as GetBranchesImpl

/**課リスト取得 */
const getSectionApi=inject(getSectionsKey) as GetSectionsImpl

/**企画名リスト取得 */
const getProjectNamesApi=inject(getProjectNamesKey) as GetProjectNamesImpl

/**状況一覧画面初期表示 */
const getStatusListInitAPI=inject(getStatusListInitKey)as GetStatusListInitImpl

/** 一覧画面検索 */
const getStatusListSearchApi = inject(getStatusListSearchKey) as GetStatusListSearchImpl

/** 一覧CSV取得 */
const getStatusListCsvApi = inject(getStatusListCsvKey) as GetStatusListCsvImpl

const getSpStatusPatientIdInputInitApi=inject(spStatusPatientIdInputInitKey)as GetSPStatusPatientIdInputInitImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** ルーター */
const router = useRouter()

/**無限スクロール */
const infScrollRef=useTemplateRef<ComponentPublicInstance>('infScroll')

/** 会社リスト */
const company_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])
/** 営業部リスト */
const eigyobu_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])
/**支店名リスト */
const siten_options:Ref<Array<SelectsBase>>=ref<Array<SelectsBase>>([])
/**課リスト */
const ka_options:Ref<Array<SelectsBase>>=ref<Array<SelectsBase>>([])
/** 企画名リスト */
const kkk_options:Ref<Array<SelectsBase>>=ref<Array<SelectsBase>>([])

/** 会社リスト変更可能フラグ　true…変更可能　false…変更不可 */
const kshChangeableFlag: Ref<boolean> = ref<boolean>(true)
/** 営業部リスト変更可能フラグ　true…変更可能　false…変更不可 */
const buChangeableFlag: Ref<boolean> = ref<boolean>(true)
/**支店リスト変更可能フラグ true…変更可能　false…変更不可*/
const sitenChangeableFlag:Ref<boolean>=ref<boolean>(true)
/**  課リスト変更可能フラグ　true…変更可能　false…変更不可*/
const kaChangeableFlag:Ref<boolean>=ref<boolean>(true)

/** 検索条件：会社名 */
const company_options_def: Ref<string> = ref<string>('')
/** 検索条件：営業部 */
const eigyobu_options_def: Ref<string> = ref<string>('')
/** 検索条件:支店名*/
const siten_options_def:Ref<string>=ref<string>('')
/**検索条件:課 */
const ka_options_def:Ref<string>=ref<string>('')
/** 検索条件：状態(患者ID) */
const stat_kanj_id_options_def: Ref<string> = ref<string>('')
/** 検索条件：状態(症例) */
const stat_syorei_options_def: Ref<string> = ref<string>('')
/** 検索条件：企画名 */
const kikaku_options_def: Ref<string> = ref<string>('')
/** 検索条件：患者ID */
const spa_knjjh_id: Ref<string> = ref<string>('')
/** 検索条件：売上開始日 */
const sale_date_st: Ref<string> = ref<string>('')
/** 検索条件：売上終了日 */
const sale_date_ed: Ref<string> = ref<string>('')

/**状態(患者ID) */
const status_kanjaId:Array<SelectsBase>=[
  {title:'未入力',value:'0'},
  {title:'入力済',value:'1'},
  {title:'全て',value:'2'}
]

/**状態(症例入力) */
const status_medicalCase:Array<SelectsBase>=[
  {title:'未入力',value:'0'},
  {title:'入力済',value:'1'},
  {title:'全て',value:'2'}
]

/**検索処理中かどうか管理するフラグ */
const isLoading=ref(false)

/** 総件数 */
const all_su = ref<number>(0)
/** 終了行 */
const end_row = ref<number>(0)

/** 無限スクロールの状態
 * ok：次を読み込む
 * empty：これ以上読み込まない
 * error：エラー
 */
const infiniteScrollEvents:Ref<((value:'ok' | 'empty' | 'error')=>void) | undefined>=ref()

/** 一覧表示情報（API）　*/
const searchResultList: Ref<Array<StatusListInfo>> = ref<
  Array<StatusListInfo>
>([])

/** 検索回数 */
const searchCount: Ref<number> = ref(0)

/**本部フラグ */
const isHonbu =ref(false)

/** ヘッダー（モバイル表示・本部） */
const mobileHeaders: Array<Headers> = [
  {key: 'ret_del_link', title: '受注取消/返品', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_id', title: '患者ID', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_initial', title: '患者イニシャル', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_sex', title: '性別', sortable: false, tdAlign: 'left', class: '', width: '2%' },
  { key: 'knjjh_weight', title: '体重', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'knjjh_birthday', title: '生年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_iryokikan_mei', title: '医療機関名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_iryokikan_dcf', title: '医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'pt_id_for_hco', title: '院内識別番号', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kensa_1_mei',title: '検査名①', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_1_umu',title: '検査名①有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_2_mei',title: '検査名②', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_2_umu',title: '検査名②有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'sesshuzumi_wakuchin_mei',title: '接種済ワクチン', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'sesshuzumi_wakuchin_umu',title: '接種済ワクチン有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'chiryoreki_mei',title: '治療歴', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'chiryoreki_umu',title: '治療歴有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_start_ymd',title: '投与(処方)開始予定日', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_su',title: '投与(処方)数', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_ryo',title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'biko_1_knjjh', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_knjjh', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_knjjh', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_knjjh', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_knjjh', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'tok_cod', title: '納品先得意先コード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'tok_ryk_mei_kj', title: '得意先施設名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'jan_cod', title: 'JANコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'seihin_mei', title: '製品名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kikaku_yoryo', title: '規格/容量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_vial_count', title: '注文数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_no_full', title: '伝票No.', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_lno', title: '伝票行', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_ymd', title: '売上計上年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_num', title: '販売数', sortable: false, tdAlign: 'left', class: '', width: '4%' },  
  { key: 'knjjh_id_nyuryoku_status', title: '患者ID入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'spnohin_his_status', title: '症例入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohin_kahi_nyuryoku_status', title: '納品可否入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kibo_nohin_ymd', title: '納品予定日(希望納期)', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_yotei_ymd', title: '投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_dcf_cod', title: '処方元医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_iryokikan_mei', title: '処方元医療機関', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shinryoka_mei', title: '診療科名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'ishi_mei', title: '医師名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'endoyuza_shisetsu_mei', title: 'エンドユーザー施設名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kahi_handan_kekka_hosoku', title: '可否判断における補足', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_cnt', title: '投与(処方)回数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd', title: '処方日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd_fumei', title: '処方日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_days', title: '処方日数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_ymd', title: '投与日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_ymd_fumei', title: '投与日不明', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'toyo_amt', title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'next_toyo_ymd', title: '次回投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'next_toyo_ymd_fumei', title: '次回処方予定日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'mr_rnrk_zku', title: 'MRへの連絡', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'his_nyuryoku_sya', title: '症例入力者', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_dlt_ymd', title: '患者ID削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohinkahi_joho_dlt_ymd', title: '納品可否依頼削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_1_nohin', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_2_nohin', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_3_nohin', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_4_nohin', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '4%' },      
  { key: 'biko_5_nohin', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_1_his', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_his', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_his', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_his', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_his', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
]
/** ヘッダー（モバイル表示・支店） */
const mobileHeadersSiten: Array<Headers> = [
  {key: 'ret_del_link', title: '受注取消/返品', sortable: false, tdAlign: 'left', class: '', width: '10%' },
  { key: 'knjjh_id', title: '患者ID', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'tok_cod', title: '納品先得意先コード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'tok_ryk_mei_kj', title: '得意先施設名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'jan_cod', title: 'JANコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'seihin_mei', title: '製品名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kikaku_yoryo', title: '規格/容量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_vial_count', title: '注文数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_no_full', title: '伝票No.', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_lno', title: '伝票行', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_ymd', title: '売上計上年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_num', title: '販売数', sortable: false, tdAlign: 'left', class: '', width: '4%' },  
  { key: 'knjjh_id_nyuryoku_status', title: '患者ID入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'spnohin_his_status', title: '症例入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohin_kahi_nyuryoku_status', title: '納品可否入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kibo_nohin_ymd', title: '納品予定日(希望納期)', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_yotei_ymd', title: '投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_dcf_cod', title: '処方元医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_iryokikan_mei', title: '処方元医療機関', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shinryoka_mei', title: '診療科名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'ishi_mei', title: '医師名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'endoyuza_shisetsu_mei', title: 'エンドユーザー施設名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kahi_handan_kekka_hosoku', title: '可否判断における補足', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_cnt', title: '投与(処方)回数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd', title: '処方日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd_fumei', title: '処方日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_days', title: '処方日数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_ymd', title: '投与日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_ymd_fumei', title: '投与日不明', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'toyo_amt', title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'next_toyo_ymd', title: '次回投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'next_toyo_ymd_fumei', title: '次回処方予定日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'mr_rnrk_zku', title: 'MRへの連絡', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'his_nyuryoku_sya', title: '症例入力者', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'nohinkahi_joho_dlt_ymd', title: '納品可否依頼削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_1_nohin', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_2_nohin', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_3_nohin', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_4_nohin', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '4%' },      
  { key: 'biko_5_nohin', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_1_his', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_his', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_his', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_his', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_his', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
]

/** ヘッダー（PC表示・本部） */
const pcHeaders: Array<Headers> = [
  {key: 'ret_del_link', title: '受注取消/返品', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_id', title: '患者ID', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_initial', title: '患者イニシャル', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'knjjh_sex', title: '性別', sortable: false, tdAlign: 'left', class: '', width: '2%' },
  { key: 'knjjh_weight', title: '体重', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'knjjh_birthday', title: '生年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_iryokikan_mei', title: '医療機関名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_iryokikan_dcf', title: '医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'pt_id_for_hco', title: '院内識別番号', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kensa_1_mei',title: '検査名①', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_1_umu',title: '検査名①有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_2_mei',title: '検査名②', sortable: false, tdAlign: 'left', class: '', width: '3%'},
  { key: 'kensa_2_umu',title: '検査名②有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'sesshuzumi_wakuchin_mei',title: '接種済ワクチン', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'sesshuzumi_wakuchin_umu',title: '接種済ワクチン有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'chiryoreki_mei',title: '治療歴', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'chiryoreki_umu',title: '治療歴有無', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_start_ymd',title: '投与(処方)開始予定日', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_su',title: '投与(処方)数', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'toyo_shoho_ryo',title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '3%'},  
  { key: 'biko_1_knjjh', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_knjjh', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_knjjh', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_knjjh', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_knjjh', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'tok_cod', title: '納品先得意先コード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'tok_ryk_mei_kj', title: '得意先施設名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'jan_cod', title: 'JANコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'seihin_mei', title: '製品名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kikaku_yoryo', title: '規格/容量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_vial_count', title: '注文数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_no_full', title: '伝票No.', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_lno', title: '伝票行', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_ymd', title: '売上計上年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_num', title: '販売数', sortable: false, tdAlign: 'left', class: '', width: '4%' },  
  { key: 'knjjh_id_nyuryoku_status', title: '患者ID入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'spnohin_his_status', title: '症例入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohin_kahi_nyuryoku_status', title: '納品可否入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kibo_nohin_ymd', title: '納品予定日(希望納期)', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_yotei_ymd', title: '投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_dcf_cod', title: '処方元医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_iryokikan_mei', title: '処方元医療機関', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shinryoka_mei', title: '診療科名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'ishi_mei', title: '医師名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'endoyuza_shisetsu_mei', title: 'エンドユーザー施設名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kahi_handan_kekka_hosoku', title: '可否判断における補足', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_cnt', title: '投与(処方)回数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd', title: '処方日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd_fumei', title: '処方日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_days', title: '処方日数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_ymd', title: '投与日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_ymd_fumei', title: '投与日不明', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'toyo_amt', title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'next_toyo_ymd', title: '次回投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'next_toyo_ymd_fumei', title: '次回処方予定日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'mr_rnrk_zku', title: 'MRへの連絡', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'his_nyuryoku_sya', title: '症例入力者', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'knjjh_dlt_ymd', title: '患者ID削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohinkahi_joho_dlt_ymd', title: '納品可否依頼削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_1_nohin', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_2_nohin', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_3_nohin', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_4_nohin', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '4%' },      
  { key: 'biko_5_nohin', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_1_his', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_his', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_his', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_his', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_his', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  
]
/** ヘッダー（PC表示・支店） */
const pcHeadersSiten: Array<Headers> = [
  {key: 'ret_del_link', title: '受注取消/返品', sortable: false, tdAlign: 'left', class: '', width: '10%' },
  { key: 'knjjh_id', title: '患者ID', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'tok_cod', title: '納品先得意先コード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'tok_ryk_mei_kj', title: '得意先施設名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'jan_cod', title: 'JANコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'seihin_mei', title: '製品名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kikaku_yoryo', title: '規格/容量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_vial_count', title: '注文数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_no_full', title: '伝票No.', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'dpy_lno', title: '伝票行', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_ymd', title: '売上計上年月日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'uriage_num', title: '販売数', sortable: false, tdAlign: 'left', class: '', width: '4%' },  
  { key: 'knjjh_id_nyuryoku_status', title: '患者ID入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'spnohin_his_status', title: '症例入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'nohin_kahi_nyuryoku_status', title: '納品可否入力ステータス', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'kibo_nohin_ymd', title: '納品予定日(希望納期)', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_yotei_ymd', title: '投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_dcf_cod', title: '処方元医療機関DCFコード', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_moto_iryokikan_mei', title: '処方元医療機関', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shinryoka_mei', title: '診療科名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'ishi_mei', title: '医師名', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'endoyuza_shisetsu_mei', title: 'エンドユーザー施設名', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'kahi_handan_kekka_hosoku', title: '可否判断における補足', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_cnt', title: '投与(処方)回数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd', title: '処方日', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_ymd_fumei', title: '処方日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'shoho_days', title: '処方日数', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'toyo_ymd', title: '投与日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'toyo_ymd_fumei', title: '投与日不明', sortable: false, tdAlign: 'right', class: '', width: '3%' },
  { key: 'toyo_amt', title: '投与(処方)量', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'next_toyo_ymd', title: '次回投与(処方)予定日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'next_toyo_ymd_fumei', title: '次回処方予定日不明', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'mr_rnrk_zku', title: 'MRへの連絡', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'his_nyuryoku_sya', title: '症例入力者', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'nohinkahi_joho_dlt_ymd', title: '納品可否依頼削除日', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_1_nohin', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_2_nohin', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_3_nohin', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_4_nohin', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '4%' },      
  { key: 'biko_5_nohin', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '4%' },
  { key: 'biko_1_his', title: '備考1', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_2_his', title: '備考2', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_3_his', title: '備考3', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_4_his', title: '備考4', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  { key: 'biko_5_his', title: '備考5', sortable: false, tdAlign: 'left', class: '', width: '3%' },
]


/** ヘッダー */
const headers = computed(() => {
  if (mobile.value){
    return isHonbu.value ? mobileHeaders : mobileHeadersSiten
  } else{
    return isHonbu.value ? pcHeaders : pcHeadersSiten
  }
})

/**
 * 一覧画面検索
 */
const spSaleAchiveListSearch: () => Promise<void> = async () => {
  // 処理が実行中の場合
  if (isLoading.value) return
  isLoading.value = true

  const request: GetStatusListSearchRequest = {
    limit: searchLimit,
    offset: searchCount.value*searchLimit+1,
    ksh_cod: company_options_def.value,
    egb_cod: eigyobu_options_def.value,
    stn_cod:siten_options_def.value,
    ka_cod:ka_options_def.value,
    sts_knjjh_id: stat_kanj_id_options_def.value,
    sts_shore_nyuryoku: stat_syorei_options_def.value,
    kkk_id: kikaku_options_def.value,
    knjjh_id: spa_knjjh_id.value,
    urg_ymd_stt: sale_date_st.value,
    urg_ymd_end: sale_date_ed.value,
  }
  console.log("searchCount:",searchCount.value)
  console.log("offset:",searchCount.value*searchLimit+1)
  console.log("売上計上年月日開始日：",sale_date_st.value)
  console.log("売上計上年月日終了日：",sale_date_ed.value)

  const res: GetStatusListSearchResponse =
    (await getStatusListSearchApi.get(
      request
    )) as GetStatusListSearchResponse

  // 処理が終了した場合
  isLoading.value = false

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000042.replace('{0}','データ'))
      throw new Error()
    }
    return
  }

  searchResultList.value = searchResultList.value.concat(
  res.status_list.map((info) => {
    const hasDpyInfo = 
      info.dpy_no != null && info.dpy_no !== '' &&
      info.dpy_bno != null && info.dpy_bno !== '' &&
      info.dpy_kno_gb != null && info.dpy_kno_gb !== '';
    return{
      ...info,
      ret_del_link: info.torikeshi_sakujo_kahi === '1' ? '受注取消/返品' : '',
      tok_cod:info.tok_cod ? info.tok_cod.substring(0,4)+ '-' + info.tok_cod.substring(4,7) : '',
      tok_name_link: info.tok_mei_kahi === '1' ? info.tok_ryk_mei_kj : '',
      dpy_no_full:hasDpyInfo ?`${info.dpy_no}-${info.dpy_bno}-${info.dpy_kno_gb}` :'',
      knjjh_birthday: formatDate(info.knjjh_birthday),
      toyo_shoho_start_ymd: formatDate(info.toyo_shoho_start_ymd),
      uriage_ymd:formatDate(info.uriage_ymd),
      kibo_nohin_ymd:formatDate(info.kibo_nohin_ymd),
      toyo_yotei_ymd:formatDate(info.toyo_yotei_ymd),
      shoho_ymd:formatDate(info.shoho_ymd),
      toyo_ymd:formatDate(info.toyo_ymd),
      next_toyo_ymd:formatDate(info.next_toyo_ymd),
      knjjh_dlt_ymd:formatDate(info.knjjh_dlt_ymd),
      nohinkahi_joho_dlt_ymd:formatDate(info.nohinkahi_joho_dlt_ymd),
    }
  }) as StatusListInfo[]
  )
  console.log("searchResultList:",searchResultList.value)
  searchCount.value++
  all_su.value = res.all_su
  console.log("all_su:",all_su.value)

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
  infiniteScrollEvents.value = done
  try {
    await spSaleAchiveListSearch()
    done('ok')
  } catch (e) {
    done('empty')
  }
}

/** 状況一覧CSV出力 */
const downloadSPSaleAchiveListCsv: () => Promise<void> = async () => {
  const request: GetSPSaleAchiveListCsvRequest = {
    ksh_cod: company_options_def.value,
    egb_cod: eigyobu_options_def.value,
    stn_cod:siten_options_def.value,
    ka_cod:ka_options_def.value,
    sts_knjjh_id: stat_kanj_id_options_def.value,
    sts_shore_nyuryoku: stat_syorei_options_def.value,
    kkk_id:kikaku_options_def.value,
    knjjh_id: spa_knjjh_id.value,
    urg_ymd_stt: sale_date_st.value,
    urg_ymd_end: sale_date_ed.value,
  }
  
  const res:AxiosResponse<GetSPSaleAchiveListCsvResponse>=(await getStatusListCsvApi.getFile(
    request
  ))as AxiosResponse<GetSPSaleAchiveListCsvResponse>

  console.log('AxiosResponse:',res);
  console.log('Response data:', res.data);
  console.log('Response headers:',res.headers)
  if (res.data.nb_err_cod && res.data.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.data.nb_err_cod)
    if (res.data.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000042.replace('{0}','データ'))
    }
    return
  }

  try {
    // レスポンスからCSV文字列（data）とヘッダー（headers）を取得
    const csvString = String(res.data)
    const headers = res.headers

    // データの種類 (MIMEタイプ) をヘッダーから取得
    const contentType = headers['content-type'];
    // ファイル名をヘッダーから取得
    let fileName = 'shorekanrijoho_list.csv'; // 取得失敗時のデフォルト名
    const contentDisposition = headers['content-disposition']
    if (contentDisposition) {
      const match = contentDisposition.match(/filename="?([^"]+)"?/)
      if (match && match[1]) {
        fileName = decodeURIComponent(match[1]) // "shorekanrijoho_list.csv"
      }
    }
    // CSV文字列 (csvString) から Blob オブジェクトを生成
    const bom = "\uFEFF" // エクセルにUTF-8の文字列と認識させる 
    const blob = new Blob([bom + csvString], { type: contentType })

    // ダウンロード用の見えない<a>タグを作成
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    // ファイル名を設定
    link.setAttribute('download', fileName)
    document.body.appendChild(link)

    // リンクをクリックしてダウンロードを実行
    link.click()

    // 後処理(リンクの削除やファイルURLの削除)
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

  } catch (error) {
    snackbar!.value.show(messageList.E000043)
  }
}

/** 遷移先画面の判定 */
const decideNavigationTarget: (
  nohinkahi_joho_id:string,
  dpy_bno:string,
  dpy_kno_gb:string,
  dpy_no:string,
  dpy_lno:string,
  dpy_ymd:string,
  dpy_uriage_ymd:string
) => Promise<void> = async(
  nohinkahi_joho_id:string,
  dpy_bno:string,
  dpy_kno_gb:string,
  dpy_no:string,
  dpy_lno:string,
  dpy_ymd:string,
  dpy_uriage_ymd:string
) => {
  //納品可否判断情報内部IDがnullの場合は患者ID入力画面へ遷移
  if(nohinkahi_joho_id==='' ||nohinkahi_joho_id === null){
    const request:GetSPStatusPatientIdInputInitRequest={
      dpy_bno:dpy_bno,
      dpy_kno_gb:dpy_kno_gb,
      dpy_no:dpy_no,
      dpy_lno:dpy_lno,
      dpy_ymd:formatDateToYyyymmdd(dpy_ymd),//日付形式をyyyyMMddに変換
      dpy_uriage_ymd:formatDateToYyyymmdd(dpy_uriage_ymd),
    }
    setRequestParameterH(updaterequestParameter(request))
    router.push({ name: SPStatusPatientIdInput })
  }else{
    //納品可否判断情報内部IDがnullではない場合は症例明細画面へ遷移
    const request:GetSPMedicalCaseInitRequest={
      nohinkahi_joho_id:nohinkahi_joho_id
    }
    setRequestParameterS(updaterequestParameter(request))
    router.push({ name: SPMedicalCaseInput })
  }
  
}

/** 受注取消・返品画面遷移 */
const toReturnCancelInput: (
  dpy_bno:string, 
  dpy_kno_gb:string, 
  dpy_no:string,
  dpy_lno:string,
  dpy_ymd:string,
  dpy_uriage_ymd:string,
  nohinkahi_joho_id:string
  ) => Promise<void> = async(
    dpy_bno: string,
    dpy_kno_gb: string,
    dpy_no:string,
    dpy_lno: string,
    dpy_ymd:string,
    dpy_uriage_ymd:string,
    nohinkahi_joho_id:string,
  ) => 
{
  const requestReturnCancel:GetReturnCancelInitRequest={
    nohinkahi_id:nohinkahi_joho_id,
    dpy_bno:dpy_bno, 
    dpy_kno_gb:dpy_kno_gb, 
    dpy_no:dpy_no,
    dpy_lno:dpy_lno,
    dpy_ymd:dpy_ymd,
    dpy_uriage_ymd:formatDateToYyyymmdd(dpy_uriage_ymd),
    
  }
  // cookieのrequestParameterを更新
  console.log('request:',requestReturnCancel)
  setRequestParameterJ(updaterequestParameter(requestReturnCancel))
  router.push({ name: ReturnCancelInput })
}



//Jwtをデコードする関数
function parseJwt(token:string){
  const base64Url = token.split('.')[1]
  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
  const jsonPayload = decodeURIComponent(atob(base64).split('').map(c =>
    '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
  ).join(''))
  return JSON.parse(jsonPayload)
}

const updaterequestParameter:(obj:Record<string,any>)=>string=(obj) =>{

  const jsonStr=JSON.stringify(obj)

  const utf8Bytes=new TextEncoder().encode(jsonStr)

  const base64String=btoa(String.fromCharCode(...utf8Bytes))

  // Base64URL形式に変換
  const base64URLString = base64String
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/, '')

  return base64URLString
}

/** 状況一覧画面初期表示 */
const getSPSaleAchiveListInit: () => Promise<void> = async () => {
  const param: GetStatusListInitRequest = {}
  //状況一覧画面初期表示APIを呼び出す
  const res: GetStatusListInitResponse = (await getStatusListInitAPI.get(
    param
  )) as GetStatusListInitResponse

  // エラーの場合
  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','対象の所属情報'))
    }
    else if(res.nb_err_cod==='404'){
      snackbar!.value.show(messageList.E000042.replace('{0}','所属情報'))
    }
  
    return
  } else {
    // 正常終了
    await setStatusListinfo(res)
    return
  }
}

/** 状況一覧画面初期表示APIで取得した情報を設定 */
const setStatusListinfo: (
  res: GetStatusListInitResponse
) => Promise<void> = async (res: GetStatusListInitResponse) => {
  // 会社情報
  if (res.lst_ksh_inf != null) {
    // リスト
    company_options.value = [{ title: res.lst_ksh_inf.ksh_nm ?? '', value: res.lst_ksh_inf.ksh_cod ?? ''}]
     
    // 変更可/不可
    kshChangeableFlag.value = isChangeableFlag(res.lst_ksh_inf.hnk_flg)

    if (kshChangeableFlag.value) {
      await getCompany()
    }

    // デフォルト表示
    if (isDefaultViewFlag(res.lst_ksh_inf.def_flg)) {
      company_options_def.value = res.lst_ksh_inf.ksh_cod ?? ''
    }
  }

  // 営業部情報
  if (res.lst_bu_inf != null) {
    // リスト
    eigyobu_options.value = [{ title: res.lst_bu_inf.bu_nm ?? '', value: res.lst_bu_inf.bu_cod ?? ''}]

    // 変更可/不可
    buChangeableFlag.value = isChangeableFlag(res.lst_bu_inf.hnk_flg)

    if (buChangeableFlag.value && company_options_def.value) {
      await getSalesDepartment()
    }

    // デフォルト表示
    if (isDefaultViewFlag(res.lst_bu_inf.def_flg)) {
      eigyobu_options_def.value = res.lst_bu_inf.bu_cod ?? ''
      console.log('デフォルト営業部:',eigyobu_options_def.value)
    }
  }
  //支店情報
  if(res.lst_stn_inf !=null){
    //リスト
    siten_options.value=[{title: res.lst_stn_inf.stn_nm ?? '', value: res.lst_stn_inf.stn_cod ?? ''}]
    //変更可/不可
    sitenChangeableFlag.value=isChangeableFlag(res.lst_stn_inf.hnk_flg)

    if(sitenChangeableFlag.value && eigyobu_options_def.value){
      await getSiten()
    }
    //デフォルト表示
    if(isDefaultViewFlag(res.lst_stn_inf.def_flg)){
      siten_options_def.value=res.lst_stn_inf.stn_cod ?? ''
    }
  }

  //課情報
  if(res.lst_ka_inf !=null){
    //リスト
    ka_options.value=[{title: res.lst_ka_inf.ka_nm ?? '',value: res.lst_ka_inf.ka_cod ?? ''}]

    //変更可/不可
    kaChangeableFlag.value=isChangeableFlag(res.lst_ka_inf.hnk_flg)

    if(kaChangeableFlag.value && siten_options_def.value){
      await getKa()
    }

    //デフォルト表示
    if(isDefaultViewFlag(res.lst_ka_inf.def_flg)){
      ka_options_def.value=res.lst_ka_inf.ka_cod ?? ''
    }
  }
}


/** 変更コード→変更フラグへの変換 */
const isChangeableFlag: (hnk_flg_code: string) => boolean = (
  hnk_flg_code: string
) => {
  return hnk_flg_code === is_changeable.toString()
}

/** デフォルト表示コード→デフォルト表示フラグへの変換 */
const isDefaultViewFlag: (def_flg: string) => boolean = (def_flg: string) => {
  return def_flg === has_default_display.toString()
}

/** 会社リスト取得 */
const getCompany: () => Promise<void> = async () => {
  const param: GetCompanyRequest = {}

  //一覧初期表示APIを呼び出す
  const res: GetCompanyResponse = (await getCompanyApi.get(
    param
  )) as GetCompanyResponse

  // エラーの場合
  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','会社名'))
    }
    else if (res.nb_err_cod === '404') {
      // 取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000008)
    }
    return
  } else {
    company_options.value = res.lst_ksh_inf.map((x) => {
      return { title: x.ksh_nm, value: x.ksh_no }
    })

    console.log('会社リスト（ksh_no, ksh_nm）:', res.lst_ksh_inf.map(x => ({ ksh_no: x.ksh_no, ksh_nm: x.ksh_nm })))
  }
}

/** 営業部リスト取得 */
const getSalesDepartment: () => Promise<void> = async () => {
  const param: GetSalesDepartmentRequest = {
    ksh_no: company_options_def.value,
  }
  console.log('param:',param)
  // 営業部リスト取得APIを呼び出す
  const res: GetSalesDepartmentResponse = (await getSalesDepartmentApi.get(
    param
  )) as GetSalesDepartmentResponse

  // エラーの場合
  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','営業部'))
    }
    else if (res.nb_err_cod === '404') {
      // 取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000009)
    }
    return
  } else {
    eigyobu_options.value = res.lst_bu_inf.map((x) => {
      return { title: x.bu_nm, value: x.bu_no }
    })
  }
}

/**支店リスト取得 */
const getSiten:() => Promise<void> = async() =>{
  const param: GetBranchesRequest ={
    ksh_no:company_options_def.value,
    bu_no:eigyobu_options_def.value
  }

  //支店リスト取得APIを呼び出す
  const res: GetBranchesResponse=(await getBranchApi.get(
    param
  )) as GetBranchesResponse

  //エラーの場合
  if(res.nb_err_cod !=='200'){
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','支店'))
    }
    else if(res.nb_err_cod==='404'){
      //取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000010)
    }
    return
  } else {
    siten_options.value=res.lst_stn_inf.map((x)=>{
      return { title: x.stn_nm, value: x.stn_no}
    })
  }
}

/**課リスト取得 */
const getKa:() => Promise<void>=async() =>{
  const param: GetSectionsRequest ={
    ksh_cod:company_options_def.value,
    bu_cod:eigyobu_options_def.value,
    stn_cod:siten_options_def.value
  }

  //課リスト取得APIを呼び出す
  const res:GetSectionsResponse=(await getSectionApi.get(
    param
  )) as GetSectionsResponse

  //エラーの場合
  if(res.nb_err_cod !=='200'){
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','課'))
    }
    else if(res.nb_err_cod==='404'){
      //取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000011)
    }
    return
  }else{
    ka_options.value=res.lst_ka_inf.map((x)=>{
      return {title:x.ka_nm, value:x.ka_cod}
    })
  }
}

/** 企画名リスト取得 */
const getProjectNames: () => Promise<void> = async () => {
  const param: GetProjectNamesRequest = {}

  // 企画名リスト取得APIを呼び出す
  const res: GetProjectNamesResponse = (await getProjectNamesApi.get(
    param
  )) as GetProjectNamesResponse

  // エラーの場合
  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','企画名'))
    }
    else if (res.nb_err_cod === '404') {
      // 取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000013)
    }
    return
  } else {
    kkk_options.value = res.lst_kkk_inf.map((x) => {
      return { title: x.kkk_nm, value: x.kkk_no }
    })
  }
}

//会社プルダウンを変更時に営業部プルダウンの値を再取得する
const onCompanyChange =async() =>{
  console.log('onCompanyChange called')
  eigyobu_options_def.value=''
  siten_options_def.value=''
  ka_options_def.value=''
  await getSalesDepartment()
}

//営業部プルダウンを変更時に支店プルダウンの値を再取得する
const onEigyobuChange = async() =>{
  siten_options_def.value=''
  ka_options_def.value=''
  await getSiten()
}

//支店プルダウンを変更時に課プルダウンの値を再取得する
const onSitenChange =async() => {
  ka_options_def.value=''
  await getKa()
}

/** 検索条件削除 */
const clearSearchCriteria: () => Promise<void> = async () => {
  
  company_options_def.value = ''
  eigyobu_options_def.value = ''
  siten_options_def.value=''
  ka_options_def.value=''
  stat_kanj_id_options_def.value=''
  stat_syorei_options_def.value=''
  kikaku_options_def.value=''
  spa_knjjh_id.value = ''
  sale_date_st.value=''
  sale_date_ed.value=''
  await getSPSaleAchiveListInit()
}

/** 検索結果初期化 */
const clearSearchResult: () => void = () => {
  if (infiniteScrollEvents.value) {
    infiniteScrollEvents.value('ok')
  }
  searchCount.value = 0
  searchResultList.value = []
  all_su.value = 0
  console.log("searchCount:",searchCount.value)
  console.log("searchResultList:",searchResultList.value.length)
  console.log("all_su:",all_su.value)
}

/**
 * 初期表示処理
 */
onMounted(async (): Promise<void> => {
  await getSPSaleAchiveListInit()
  await getProjectNames()
  
  const token =getAuth()
  console.log('token:',token)
  if(token){
    const payload= parseJwt(token)
    console.log('payload:',payload)
    const role =payload.role
    console.log('role',role)
    isHonbu.value=(role & 1 )!==0
    console.log('isHonbu',isHonbu.value)
  }
})

//日付の形式を変更する(yyyymmdd→yyyy/mm/dd)
const formatDate=(yyyymmdd:string) =>{
  if(!yyyymmdd || yyyymmdd.length!==8) return yyyymmdd
  const year=yyyymmdd.slice(0,4)
  const month=yyyymmdd.slice(4,6)
  const day=yyyymmdd.slice(6,8)
  return `${year}/${month}/${day}`
}

//yyyy/mm/dd→yyyymmdd
const formatDateToYyyymmdd=(dateStr:string):string=>{
  if(!dateStr) return ''
  return dateStr.replace(/\//g, '')
}

</script>

<style scoped>
:deep(.v-infinite-scroll--vertical) {
  display: flex;
  flex-direction: column;
  overflow-y: unset;
}
/** PCの場合のみ適応 */
@media screen and (min-width: 800px), (pointer: fine) {
  :deep(.v-table__wrapper) {
    /** 一覧テーブルの横スクロールを非活性に設定 */
    overflow-x: hidden !important;
  }
}
</style>

<style>
.v-data-table thead th,
.v-data-table-virtual thead th {
  writing-mode: horizontal-tb !important;
  transform: none !important;
  white-space: nowrap !important;
  text-align: left !important;
  vertical-align: middle !important;
}
.v-data-table-virtual tbody tr td:nth-child(1),
.v-data-table-virtual thead tr th:nth-child(1) {
  width: 300px !important;
  white-space: nowrap !important;
}

.v-data-table-virtual table {
  table-layout: fixed;
  width: 100%;
}



</style>
