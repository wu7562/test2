<template>
  <!-- ヘッダ部分 -->
  <Header
    :menu-view-fg="true"
    :sub-title="currentMode==='1' ? '納品可否判断入力' : '納品可否判断結果'"
    :kikaku-name="kikaku_nm"
  />

  <!-- メインコンテナ -->
  <v-container style="font-size: large" class="container-70">
    <v-row>
      <v-col>
        <v-card>
          <v-container class="container-full" id="print-area">
            <v-form ref="form">
              <v-row v-if="currentMode==='2'" class="mt-5">
                <v-col>
                  <v-row class="d-flex justify-center">
                    <v-col cols="3"></v-col>
                    <v-col cols="6" style="font-size: 40px" class="d-flex justify-center">
                      納品可否判断結果
                    </v-col>
                    <v-col cols="3" style="font-size: 20px" class="d-flex justify-center">
                      {{ system_ymd }}
                    </v-col>
                  </v-row>
                  <v-row class="d-flex justify-center">
                    <v-col style="font-size: 40px" class="d-flex justify-center"
                      >【{{ nouhin_kahi_options_def }}】</v-col
                    >
                  </v-row>
                  <v-row style="font-size: 30px" class="mt-10">
                    <v-spacer />
                    <v-col cols="1"></v-col>
                    <v-col cols="4">
                      {{ shiten_tanto_mei_options_def }}
                    </v-col>
                    <v-col cols="2" class="pl-7">
                      電話番号：
                    </v-col>
                    <v-col cols="4" class="pl-10">
                      {{ tok_tel_no_options_def }}
                    </v-col>
                    <v-spacer />
                  </v-row>
                  <v-row style="font-size: 30px">
                    <v-spacer />
                    <v-col cols="5"></v-col>
                    <v-col cols="2" class="pl-7">
                      FAX番号：
                    </v-col>
                    <v-col cols="4" class="pl-10">
                      {{ tok_fax_no_options_def }}
                    </v-col>
                    <v-spacer />
                  </v-row>
                </v-col>
              </v-row>
              <!-- 納品可否判断入力結果_表示項目 -->
              <v-row v-if="currentMode==='2'" class="mt-10" style="font-size: 20px">
                <v-col>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">患者ID：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ knjjh_id_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">納品先得意先コード：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ tok_cod_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">納品先施設名：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ tok_ryk_mei_kj_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">製品名/規格/容量：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ seihin_mei_kikaku_yoryo_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">JANコード：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ jan_cod_yoryo_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">数量：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ toyo_vial_count_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row class="mt-10">
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">受発注日：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ juhachu_ymd_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">納品予定日(希望納期)：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ kibo_shoho_yotei_ymd_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">投与(処方)予定日：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ toyo_yotei_ymd_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row class="mt-10">
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">エンドユーザー施設名：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ endoyuza_shisetsu_mei_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">補足：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ nohin_kahi_handan_kekka_hosoku_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">備考1：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ biko1_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">備考2：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ biko2_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">備考3：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ biko3_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">備考4：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ biko4_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">備考5：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ biko5_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">依頼元への連絡：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ iraisakiheno_renraku_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row class="mt-10">
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">処方元DCFコード：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ shoho_moto_dcf_cod_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">処方元医療機関：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ shoho_moto_iryokikan_name_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">診療科名：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ shinryoka_mei_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                  <v-row>
                    <v-spacer />
                     <v-col cols="1"></v-col>
                     <v-col cols="4">医師名：</v-col>
                     <v-spacer />
                     <v-col cols="5" class="pl-12">{{ ishi_mei_options_def }}</v-col>
                     <v-spacer />
                  </v-row>
                </v-col>
              </v-row>
              <v-row v-if="currentMode==='2'" class="d-flex justify-center">
                <v-col cols="3"></v-col>
                <v-col style="font-size: 20px" class="mt-5">
                  ※本資料は10年間保管とします。
                </v-col>
              </v-row>
              <!-- 納品可否判断入力_表示項目 -->
              <v-row v-if="currentMode==='1'" class="mt-2">
                <v-spacer />
                <v-col cols="10">
                  <v-row>
                    <v-col cols="3"> 患者ID：</v-col>
                    <v-col cols="9"> {{ knjjh_id_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3" class="font-weight-bold"> 【依頼内容】</v-col>
                    <v-col cols="9"></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 納品先得意先コード：</v-col>
                    <v-col cols="9"> {{ tok_cod_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 納品先施設名：</v-col>
                    <v-col cols="9"> {{ tok_ryk_mei_kj_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 製品名/規格/容量：</v-col>
                    <v-col cols="9"> {{ seihin_mei_kikaku_yoryo_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 数量：</v-col>
                    <v-col cols="9"> {{ toyo_vial_count_options_def }} </v-col>
                  </v-row>
                  <v-row class="mt-10">
                    <v-col cols="3"> 受発注日：</v-col>
                    <v-col cols="9"> {{ juhachu_ymd_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 納品予定日(希望納期)：</v-col>
                    <v-col cols="9"> {{ kibo_shoho_yotei_ymd_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 投与(処方)予定日：</v-col>
                    <v-col cols="9"> {{ toyo_yotei_ymd_options_def }} </v-col>
                  </v-row>
                  <v-row class="mt-10">
                    <v-col cols="3"> エンドユーザー施設名：</v-col>
                    <v-col cols="9"> {{ endoyuza_shisetsu_mei_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 補足：</v-col>
                    <v-col cols="9"> {{ nohin_kahi_handan_kekka_hosoku_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 備考1：</v-col>
                    <v-col cols="9"> {{ biko1_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 備考2：</v-col>
                    <v-col cols="9"> {{ biko2_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 備考3：</v-col>
                    <v-col cols="9"> {{ biko3_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 備考4：</v-col>
                    <v-col cols="9"> {{ biko4_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 備考5：</v-col>
                    <v-col cols="9"> {{ biko5_options_def }} </v-col>
                  </v-row>
                  <v-row class="mt-10">
                    <v-col cols="3" class="font-weight-bold"> 【処方元情報】</v-col>
                    <v-col cols="9"></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 処方元DCFコード：</v-col>
                    <v-col cols="9"> {{ shoho_moto_dcf_cod_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 処方元医療機関：</v-col>
                    <v-col cols="9"> {{ shoho_moto_iryokikan_name_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 診療科名：</v-col>
                    <v-col cols="9"> {{ shinryoka_mei_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 医師名：</v-col>
                    <v-col cols="9"> {{ ishi_mei_options_def }} </v-col>
                  </v-row>
                  <v-row class="mt-10">
                    <v-col cols="3" class="font-weight-bold"> 【その他の情報】</v-col>
                    <v-col cols="9"></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> スズケン支店名・担当者名：</v-col>
                    <v-col cols="9"> {{ shiten_tanto_mei_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> 電話番号：</v-col>
                    <v-col cols="9"> {{ tok_tel_no_options_def }} </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="3"> FAX番号：</v-col>
                    <v-col cols="9"> {{ tok_fax_no_options_def }} </v-col>
                  </v-row>
                  <v-row class="mt-10">
                    <c-text-field
                        title="依頼元への連絡"
                        class="display_condition_select mr-6 w-100"
                        maxlength="256"
                        :deleteLineBreakFlag="false"
                        v-model="iraisakiheno_renraku_options_def"
                        tabindex="1"
                      />
                  </v-row>
                </v-col>
                <v-spacer />
              </v-row>
              <!-- ボタン行 -->
              <v-row class="mt-5">
                <v-spacer />
                <v-col cols="5" class="pl-0">
                  <v-btn variant="outlined" @click="currentMode==='2' ? toDeliveryRequestList() : discardConfirmDialogFlg = true" tabindex="4">一覧</v-btn>
                </v-col>
                <v-col cols="5" class="d-flex justify-end pr-6">
                  <c-btn
                    v-if="currentMode==='1'"
                    text="差し戻し"
                    variant="none"
                    class="customer_code_item_a"
                    @click=";(confirmDialog = true), (handan_result = '差し戻し'), (handan_result_cd = '2')"
                    tabindex="3"
                  />
                  <c-btn
                    v-if="currentMode==='1'"
                    text="納品可"
                    class="ml-12 nouki_btn"
                    @click=";(confirmDialog = true), (handan_result = '納品可'), (handan_result_cd = '1')"
                    tabindex="2"
                  />
                </v-col>
                <v-spacer />
              </v-row>
            </v-form>
          </v-container>
        </v-card>
      </v-col>
    </v-row>
    <!-- 確認ダイアログ -->
    <v-dialog v-model="confirmDialog" class="d-flex align-start">
      <v-card>
        <v-container>
          <v-row>
            <v-col class="d-flex justify-center text-center">
              「{{ handan_result }}」を確定します。<br />
              よろしいですか？
            </v-col>
          </v-row>
          <v-row class="d-flex justify-center">
            <v-col cols="auto">
              <c-btn
                text="キャンセル"
                class="text-black nouki_btn_outlined"
                variant="outlined"
                @click=";(confirmDialog = false), (handan_result = ''), (handan_result_cd = '')"
              />
            </v-col>
            <v-col cols="auto">
              <c-btn
                text="OK"
                class="nouki_btn"
                @click=";(confirmDialog = false) , decideDeliveryRequest()"
              />
            </v-col>
          </v-row>
        </v-container>
      </v-card>
    </v-dialog>
    <!-- 破棄確認ダイアログ -->
    <v-dialog
      v-model="discardConfirmDialogFlg"
      class="d-flex align-start"
    >
      <v-card class="my-2">
        <v-container>
          <v-row>
            <v-col
              class="d-flex justify-center text-center"
              style="line-height: 1.6"
              >入力内容が保存されていません。<br />
              内容を破棄して画面を遷移してよろしいですか？
            </v-col>
          </v-row>
          <v-row class="d-flex justify-center">
            <v-col cols="auto"
              ><v-btn
                class="text-black nouki_btn_outlined"
                variant="outlined"
                @click="discardConfirmDialogFlg = false"
                >キャンセル</v-btn
              ></v-col
            >
            <v-col cols="auto" class="d-flex justify-end"
              ><c-btn
                class="nouki_btn"
                text="OK"
                prependIcon=""
                color=""
                :disabled="false"
                @click="
                  ;(discardConfirmDialogFlg = false),
                  toDeliveryRequestList()
                "
            /></v-col>
          </v-row>
        </v-container>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup lang="ts">
import { Ref, ref, onMounted, inject, onUnmounted } from 'vue'
import CBtn from '@/components/control/CBtn.vue'
import CTextField from '@/components/control/CTextField.vue'
import Header from '@/components/view/SPHeader.vue'
import router from '@/router'

import { 
  errorSnackbarKey,
  getDeliveryRequestInitKey,
  decideDeliveryRequestKey,
} from '@/util/keys'
import { 
  GetRequest as GetDeliveryRequestInitRequest, 
  GetResponse as GetDeliveryRequestInitResponse,
} from '@/types/getDeliveryRequestInit'
import { 
  PostRequest as DecideDeliveryRequestRequest, 
  PostResponse as DecideDeliveryRequestResponse,
} from '@/types/decideDeliveryRequest'

import messageList from '@/util/message.json'

import { DeliveryRequestList } from '@/router/names'

import { GetDeliveryRequestInitImpl } from '@/api/impl/getDeliveryRequestInit'
import { DecideDeliveryRequestImpl } from '@/api/impl/decideDeliveryRequest'
import { getRequestParameterN } from '@/util/cookies'
import {confirmRequired} from '@/util/constant'

/** スナックバー */
const snackbar = inject(errorSnackbarKey)

/** API */
/** 納品可否初期表示 */
const getDeliveryRequestInitApi = inject(
  getDeliveryRequestInitKey
) as GetDeliveryRequestInitImpl
/** 納品可否判断入力 */
const decideDeliveryRequestApi = inject(
  decideDeliveryRequestKey
) as DecideDeliveryRequestImpl

/** 表示情報モデル */
type DisplayInfo = {
  /** 項目名 */
  title: string
  /** 値 */
  value: string
}

/** 納品可否判断入力結果表示情報リスト */
const resultDisplayInfo: Ref<Array<DisplayInfo>> = ref<Array<DisplayInfo>>([])

/** 納品可否判断情報内部ID */
const nohinkahiJohoId: Ref<string> = ref('')
/** 納品可否判断結果コード 0：未判断　1：納品可　2：差し戻し */
const nouhinKahiCd: Ref<string> = ref('0')

/** 現在のモード 1：納品可否判断入力、2：納品可否判断入力結果 */
const currentMode: Ref<string> = ref('1')

/** 判断結果 */
const handan_result: Ref<string> = ref('')
/** 判断結果コード 1：納品可、2：差し戻し */
const handan_result_cd: Ref<string> = ref('')

/** ダイアログ */
const confirmDialog = ref(false)
/** 破棄確認ダイアログ開閉フラグ */
const discardConfirmDialogFlg: Ref<boolean> = ref(false)

// 表示項目
/** 患者ID */
const knjjh_id_options_def: Ref<string> = ref('')
/** 企画名 */
const kikaku_mei_options_def: Ref<string> = ref('')
/** 処理結果 */
const nouhin_kahi_options_def: Ref<string> = ref('')
/** 処方元医療機関 */
const shoho_moto_iryokikan_name_options_def: Ref<string> = ref('')
/** 処方元DCFコード */
const shoho_moto_dcf_cod_options_def: Ref<string> = ref('')
/** 処方元医療機関(DCFコード) */
const shoho_moto_iryokikan_mei_dcf_cod_options_def: Ref<string> = ref('')
/** 診療科名 */
const shinryoka_mei_options_def: Ref<string> = ref('')
/** 医師名 */
const ishi_mei_options_def: Ref<string> = ref('')
/** 製品名/規格/容量 */
const seihin_mei_kikaku_yoryo_options_def: Ref<string> = ref('')
/** JANコード */
const jan_cod_yoryo_options_def: Ref<string> = ref('')
/** 注文数 */
const toyo_vial_count_options_def: Ref<string> = ref('')
/** 受発注日 */
const juhachu_ymd_options_def: Ref<string> = ref('')
/** 納品予定日(希望納期) */
const kibo_shoho_yotei_ymd_options_def: Ref<string> = ref('')
/** 投与(処方)予定日 */
const toyo_yotei_ymd_options_def: Ref<string> = ref('')
/** 納品先得意先コード */
const tok_cod_options_def: Ref<string> = ref('')
/** 納品先施設名 */
const tok_ryk_mei_kj_options_def: Ref<string> = ref('')
/** 納品先施設名(コード) */
const tok_ryk_mei_kj_cod_options_def: Ref<string> = ref('')
/** スズケン支店名・担当者名 */
const shiten_tanto_mei_options_def: Ref<string> = ref('')
/** 電話番号 */
const tok_tel_no_options_def: Ref<string> = ref('')
/** FAX番号 */
const tok_fax_no_options_def: Ref<string> = ref('')
/** エンドユーザー施設名 */
const endoyuza_shisetsu_mei_options_def: Ref<string> = ref('')
/** 可否判断における補足 */
const nohin_kahi_handan_kekka_hosoku_options_def: Ref<string> = ref('')
/** 備考1 */
const biko1_options_def: Ref<string> = ref('')
/** 備考2 */
const biko2_options_def: Ref<string> = ref('')
/** 備考3 */
const biko3_options_def: Ref<string> = ref('')
/** 備考4 */
const biko4_options_def: Ref<string> = ref('')
/** 備考5 */
const biko5_options_def: Ref<string> = ref('')
/** 依頼先への連絡 */
const iraisakiheno_renraku_options_def: Ref<string> = ref('')

/** 納品可否判断入力結果用スズケン支店名 */
const result_shiten_tanto_mei: Ref<string> = ref('')
/** 納品可否判断入力結果用電話番号 */
const result_tok_tel_no: Ref<string> = ref('')
/** 納品可否判断入力結果用FAX番号 */
const result_tok_fax_no: Ref<string> = ref('')
/** システム日時 */
const system_ymd: Ref<string> = ref('')

/** 表示用企画名 */
const kikaku_nm: Ref<string> = ref('')

/** 初期表示 */
onMounted(async (): Promise<void> => {
  // cookieからリクエストパラメータNを取得
  const requestPrameterN  = JSON.parse(decodeBase64Url(getRequestParameterN()))
  // ヘッダー表示用企画名を取得
  kikaku_nm.value = requestPrameterN.kikakuNm
  // 納品可否判断情報内部IDを取得
  nohinkahiJohoId.value = requestPrameterN.nohinkahiJohoId
  // 納品可否判断結果コードを取得
  nouhinKahiCd.value = requestPrameterN.nouhinKahiCd
  // 納品可否判断結果コードが「0：依頼」の場合、「1：納品可否判断入力」を設定、それ以外の場合、「2：納品可否判断結果」を設定
  currentMode.value = nouhinKahiCd.value === '0' ? '1' : '2'
  // 納品可否判断入力の場合、メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示する
  if (currentMode.value ==='1') {
    confirmRequired.value = true
  }
  // 納品可否初期表示APIを呼び出す
  await getDeliveryRequestSearch()
})

onUnmounted(() => {
  confirmRequired.value = false 
})

/** 
 * 納品可否初期表示
 */
const getDeliveryRequestSearch: () => Promise<void> = async () => {
  // リクエストを設定
  const request: GetDeliveryRequestInitRequest = {
    nohinkahi_joho_id: nohinkahiJohoId.value,
  }

  // 納品可否初期表示APIを呼び出す。
  const res: GetDeliveryRequestInitResponse = (await getDeliveryRequestInitApi.get(
    request
  )) as GetDeliveryRequestInitResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000048.replace('{0}', '納品可否明細情報'))
    }
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000048.replace('{0}', '納品可否明細情報'))
    }
    return
  }

  // 取得データを設定する
  // 患者IDを設定
  knjjh_id_options_def.value = res.knjjh_id ? res.knjjh_id : ''
  // 企画名を設定
  kikaku_mei_options_def.value = res.kikaku_mei ? res.kikaku_mei : ''
  // 処理結果を設定
  nouhin_kahi_options_def.value = res.nouhin_kahi ? res.nouhin_kahi : ''
  // 処方元医療機関
  shoho_moto_iryokikan_name_options_def.value = res.shoho_moto_iryokikan_name ? res.shoho_moto_iryokikan_name : ''
  // 処方元DCFコード
  shoho_moto_dcf_cod_options_def.value = res.shoho_moto_dcf_cod ? res.shoho_moto_dcf_cod : ''
  // 処方元医療機関(DCFコード)を設定
  shoho_moto_iryokikan_mei_dcf_cod_options_def.value = `${res.shoho_moto_iryokikan_name ? res.shoho_moto_iryokikan_name : ''}(${res.shoho_moto_dcf_cod ? res.shoho_moto_dcf_cod : ''})`
  // 診療科名を設定
  shinryoka_mei_options_def.value = res.shinryoka_mei ? res.shinryoka_mei : ''
  // 医師名を設定
  ishi_mei_options_def.value = res.ishi_mei ? res.ishi_mei : ''
  // 製品名/規格/容量を設定
  seihin_mei_kikaku_yoryo_options_def.value = `${res.seihin_mei ? res.seihin_mei : ''}/${res.kikaku_yoryo ? res.kikaku_yoryo : ''}`
  // JANコードを設定
  jan_cod_yoryo_options_def.value = res.jan_cod ? res.jan_cod : ''
  // 注文数を設定
  toyo_vial_count_options_def.value = res.toyo_vial_count ? res.toyo_vial_count : ''
  // 受発注日を設定
  juhachu_ymd_options_def.value = res.juhachu_ymd ? res.juhachu_ymd : ''
  // 納品予定日(希望納期)を設定
  kibo_shoho_yotei_ymd_options_def.value = res.kibo_shoho_yotei_ymd ? res.kibo_shoho_yotei_ymd : ''
  // 投与(処方)予定日を設定
  toyo_yotei_ymd_options_def.value = res.toyo_yotei_ymd ? res.toyo_yotei_ymd : ''
  // 納品先得意先コード
  tok_cod_options_def.value = res.tok_cod ? formatCode(res.tok_cod) : ''
  // 納品先施設名
  tok_ryk_mei_kj_options_def.value = res.tok_ryk_mei_kj ? res.tok_ryk_mei_kj : ''
  // 納品先施設名(コード)を設定
  tok_ryk_mei_kj_cod_options_def.value = `${res.tok_ryk_mei_kj ? res.tok_ryk_mei_kj : ''}(${res.tok_cod ? formatCode(res.tok_cod) : ''})`
  // スズケン支店名・担当者名を設定
  shiten_tanto_mei_options_def.value = res.shiten_tanto_mei ? res.shiten_tanto_mei : ''
  // 電話番号を設定
  tok_tel_no_options_def.value = res.tok_tel_no ? res.tok_tel_no : ''
  // FAX番号を設定
  tok_fax_no_options_def.value = res.tok_fax_no ? res.tok_fax_no : ''
  // エンドユーザー施設名を設定
  endoyuza_shisetsu_mei_options_def.value = res.endoyuza_shisetsu_mei ? res.endoyuza_shisetsu_mei : ''
  // 可否判断における補足を設定
  nohin_kahi_handan_kekka_hosoku_options_def.value = res.nohin_kahi_handan_kekka_hosoku ? res.nohin_kahi_handan_kekka_hosoku : ''
  // 備考1を設定
  biko1_options_def.value = res.biko1 ? res.biko1 : ''
  // 備考2を設定
  biko2_options_def.value = res.biko2 ? res.biko2 : ''
  // 備考3を設定
  biko3_options_def.value = res.biko3 ? res.biko3 : ''
  // 備考4を設定
  biko4_options_def.value = res.biko4 ? res.biko4 : ''
  // 備考5を設定
  biko5_options_def.value = res.biko5 ? res.biko5 : ''
  // 依頼先への連絡を設定
  iraisakiheno_renraku_options_def.value = res.iraisakiheno_renraku ? res.iraisakiheno_renraku : ''
  

  if (currentMode.value === '2') {
    // 現在のモードが「2：納品可否判断入力結果」の場合
    // システム日時を設定
    setSystemYmd()
  }
}

/**
 * 納品可否判断入力
 */
const decideDeliveryRequest: () => Promise<void> = async () => {
  // リクエストを設定
  const request: DecideDeliveryRequestRequest = {
    nohinkahi_joho_id: nohinkahiJohoId.value,
    nohin_kahi_handan_kekka: handan_result_cd.value,
    iraisakiheno_renraku: iraisakiheno_renraku_options_def.value,
  }

  // 納品可否判断入力APIを呼び出す。
  const res: DecideDeliveryRequestResponse = (await decideDeliveryRequestApi.post(
    request
  )) as DecideDeliveryRequestResponse

  if (res.nb_err_cod.toString() !== '200') {
    // 判定結果と判定結果コードを初期化
    handan_result.value = ''
    handan_result_cd.value = ''
    // ダイアログを閉じる
    confirmDialog.value = false
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '更新'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '更新'))
    } 
    return
  }

  // 判定結果を設定
  nouhin_kahi_options_def.value = handan_result.value
  // 「2：納品可否判断結果」を設定
  currentMode.value = '2'
  // システム日時を設定
  setSystemYmd()
  // メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示しない
  confirmRequired.value = false 
  //スクロールを一番上に戻す。
  document.documentElement.scrollTop = 0
  // Safari・古いブラウザ向け
  document.body.scrollTop = 0
}

/**
 * 納品可否依頼一覧画面へ戻る 
 */
const toDeliveryRequestList = () => {
  router.push(DeliveryRequestList)
}

/**
 * システム日時設定
 */
const setSystemYmd = () => {
  const now = new Date()

  // 西暦 (例: 2025)
  const year = String(now.getFullYear())
  // 月 (0〜11なので +1 必要)
  const month = String(now.getMonth() + 1).padStart(2, "0")
  // 日 (1〜31)
  const date = String(now.getDate()).padStart(2, "0")

  system_ymd.value = `${year}/${month}/${date}`
}

/**
 * 得意先コードフォーマット
 */
function formatCode(input: string): string{
  // 入力が7桁かどうかをチェック
  if (typeof input === 'string' && input.length === 7) {
    return input.slice(0, 4) + '-' + input.slice(4);
  }
  // 7桁の数字でない場合は、そのまま返す
  return input;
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
</script>
<style>
html, body {
  overflow: auto;
}
.container-70 {
  max-width: 70% !important;
}
.container-full {
  max-width: 100% !important;
}
/** 印刷用スタイル */
@media print {
  /** 印刷時の縦横幅設定 */
  @page { 
    width: 311.85mm;
    height: 441mm;
    margin: 0;
  }
  /** 全体を非表示 */
  body * {
    visibility: hidden;
  }
  /** cssを設定した部分のみ表示 */
  #print-area, #print-area * {
    visibility: visible;
  }
  /** 表示を中央に設定 */
  #print-area {
    position: fixed;
    left: 50vw;
    transform: translate(-50%, 0%) scale(1.1);
  }
}
</style>