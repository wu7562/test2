<template>
  <!-- ヘッダ部分 -->
  <Header :menu-view-fg="true" :isMSUser="false" sub-title="受注取消・返品" />
  <!-- 検索結果 -->
  <v-container
    style="font-size: large"
  >
        <v-card>
          <v-container>
            <v-dialog v-model="discardConfirmDialog" class="d-flex align-start">
                    <v-card class="my-2">
                      <v-container>
                        <v-row>
                          <v-col class="d-flex justify-center" style="line-height:1.6; text-align:center;">
                            入力内容が保存されていません。<br />
                            内容を破棄して画面を遷移してよろしいですか？
                          </v-col>
                        </v-row>

                        <v-row class="d-flex justify-center">
                          <v-col cols="auto">
                            <v-btn 
                              class="text-black nouki_btn_outlined" 
                              variant="outlined" 
                              @click="discardConfirmDialog=false"
                            >キャンセル</v-btn>
                          </v-col>

                          <v-col cols="auto" class="d-flex justify-end">
                            <c-btn
                            class="nouki_btn"
                            text="OK"
                            prependIcon=""
                            color=""
                            :readonly="false"
                            @click="
                              ;(discardConfirmDialog = false),
                              toSPSaleAchiveList()
                            "
                            >

                            </c-btn>
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-card>
            </v-dialog>

            <v-dialog
              v-model="registerConfirmDialog"
              class="d-flex align-start"
            >
              <v-card class="my-2">
                <v-container>
                  <v-row>
                    <v-col class="d-flex justify-center" style="line-height: 1.6; text-align: center;"
                      >受注取消/返品処理を実行します。<br />
                      よろしいですか？
                    </v-col>
                  </v-row>
                  <v-row class="d-flex justify-center">
                    <v-col cols="auto"
                      ><v-btn
                        class="text-black nouki_btn_outlined"
                        variant="outlined"
                        @click="registerConfirmDialog = false"
                        >キャンセル</v-btn
                      ></v-col
                    >
                    <v-col cols="auto" class="d-flex justify-end"
                      ><c-btn
                        class="nouki_btn"
                        text="OK"
                        @click="
                          ;(registerConfirmDialog = false),
                            spSaleAchiveUpdate()
                        "
                    /></v-col>
                  </v-row>
                </v-container>
              </v-card>
            </v-dialog>
            
            <v-dialog
              v-model="registerCompleteDialog"
              class="d-flex align-start"
            >
              <v-card class="my-2">
                <v-container>
                  <v-row>
                    <v-col class="d-flex justify-center" style="line-height: 1.6; text-align: center;">
                      受注取消/返品処理が完了しました。
                    </v-col>
                  </v-row>
                  <v-row class="d-flex justify-center">
                    <v-col cols="auto" class="d-flex justify-end">
                      <c-btn
                        class="nouki_btn"
                        text="OK"
                        @click="registerCompleteDialog = false,toSPSaleAchiveList()"
                      />
                    </v-col>
                  </v-row>
                </v-container>
              </v-card>
            </v-dialog>
            <template v-if="mobile">
              <v-form ref="form">
                    <v-row>
                      <v-col>
                        <v-row class="mt-4">
                          <v-col >【共通】</v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="6"> 納品先得意先コード：</v-col>
                          <v-col cols="6"> {{ spa_tok_cod}}</v-col>                         
                        </v-row>

                        <v-row>
                          <v-col cols="6"> 納品先施設名：</v-col>
                          <v-col cols="6"> {{ spa_tok_nm}}</v-col>                         
                        </v-row>

                        <v-row>
                          <v-col cols="6"> 製品名/規格/容量：</v-col>
                          <v-col cols="6"> {{ spa_seihin_kikaku_yoryo}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6" class="mt-8">【依頼情報】</v-col>                          
                        </v-row>
                        <v-row>
                          <v-col cols="6"> 患者ID：</v-col>
                          <v-col cols="6"> {{ spa_kanja_id}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">処方元医療機関名：</v-col>
                          <v-col cols="6">{{spa_shoho_iryo_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">診療科名：</v-col>
                          <v-col cols="6">{{ spa_shinryoka_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">医師名：</v-col>
                          <v-col cols="6">{{ spa_ishi_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">納品予定日(希望納期)：</v-col>
                          <v-col cols="6">{{ formatDate(spa_nohin_day)}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">スズケン支店名・担当者名：</v-col>
                          <v-col cols="6">{{spa_shiten_tanto_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">注文数：</v-col>
                          <v-col cols="6">{{spa_chumon_num }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6" class="mt-8">【販売実績】</v-col> 
                        </v-row>

                        <v-row>
                          <v-col cols="6">伝票番号：</v-col>
                          <v-col cols="6">{{spa_denpyo_bango }}</v-col>   
                        </v-row>   
                        
                        <v-row>
                          <v-col cols="6">売上計上年月日：</v-col>
                          <v-col cols="6">{{ formatDate(spa_uriage_day) }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">担当営業部：</v-col>
                          <v-col cols="6">{{ spa_eigyobu_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">担当支店：</v-col>
                          <v-col cols="6">{{ spa_shiten_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">担当者名：</v-col>
                          <v-col cols="6">{{ spa_tanto_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6">販売数：</v-col>
                          <v-col cols="6">{{ spa_hanbai_nm}}</v-col>
                        </v-row>

                        <v-row align="center" style="gap: 30px; flex-wrap: nowrap;" class="mt-8">
                          <v-col cols="2" class="d-flex align-center" style="margin-top: 0; white-space: nowrap; ">
                            <span>操作選択：</span>
                            
                          </v-col>
                          <v-col cols="10" class="d-flex align-center" style="margin-top: 0;">
                            <c-radio-group
                              :buttons="[
                                { label: '受注取消', value: '1' ,disabled:isTorikeshi},
                                { label: '返品', value: '2' ,disabled:isHenpin},
                              ]"
                              v-model="spa_ope_select"
                              value="0"
                              :inline=true
                              class="display_condition_select mr-6 w-100 custom-radio-group"
                              style="display: flex; gap: 10px;"
                              
                          />                        
                          </v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="9" offset="4" style="padding-top: 0; margin-top: 0;">
                            <div v-if="errorMessage" class="error_message ">
                              {{ errorMessage }}
                            </div>
                          </v-col>
                        </v-row>                       
                      </v-col>
                    </v-row>
                                      
                    <v-row>
                      <v-col>
                        <v-row dense >
                          <v-col cols="6" class="pa-0 ma-0">
                            <c-text-field
                              title="受注取消数量"
                              v-model="spa_ccl_suryo"
                              :disabled="spa_ope_select !=='1' || spa_all_cancel"
                              class="display_condition_select  w-100 override_disabled"
                              :rules="[numberRule,positiveIntegerRule,checkTorikeshiNum]"
                              maxlength="8"
                              @blur="onInputfilterToCclSuryo(spa_ccl_suryo)"
                              @input="onInputfilterToCclSuryo(spa_ccl_suryo)"
                              inputmode="numeric"
                          />
                            <div v-if="errorMessageTorikeshi" class="error_message " style="white-space: nowrap;">
                              {{ errorMessageTorikeshi }}
                            </div>
                          </v-col>

                          <v-col cols="6"  class="d-flex align-center pa-0 ma-0">
                            <v-checkbox
                              dense
                              label="受注全取消"
                              v-model="spa_all_cancel"
                              :disabled="spa_ope_select !=='1'"                           
                              class="display_condition_select mr-6 w-100 "
                            
                          /></v-col>
                          
                          <v-col cols="6" class=" pa-0 ma-0 ">
                            <c-text-field
                              title="返品数量"
                              v-model="spa_ret_suryo"
                              :disabled="spa_ope_select !=='2' || spa_all_return"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :rules="[numberRule,positiveIntegerRule,checkHenpinNum]"
                              maxlength="8"
                              @blur="onInputfilterToRetSuryo(spa_ret_suryo)"
                              @input="onInputfilterToRetSuryo(spa_ret_suryo)"
                              inputmode="numeric"
                          />
                            <div v-if="errorMessageHenpin" class="error_message" style="white-space: nowrap;">
                              {{ errorMessageHenpin }}
                            </div>
                          </v-col>

                          <v-col cols="6" class="d-flex align-center pa-0 ma-0">
                            <v-checkbox
                              label="全返品"
                              v-model="spa_all_return"
                              :disabled="spa_ope_select !=='2'"
                              class="display_condition_select mr-6 w-100 "  
                          /></v-col>

                        </v-row>
                      </v-col>
                    </v-row>       
                  
                <v-row >

                  <v-col cols="6" class="d-flex flex-row justify-center"
                    ><c-btn
                      class="text-black nouki_btn_outlined"
                      text="一覧"
                      @click="onClickBtn()"
                  /></v-col>
                  <v-col cols="6" class="d-flex justify-center"
                    ><c-btn class="nouki_btn" text="実行" @click="validate()"
                  /></v-col>
                  
                </v-row>
              </v-form>
            </template>
            <template v-else>
              <v-form ref="form" tabindex="1">
                    <v-row style="padding-left: 50px;">
                      <v-col>
                        <v-row class="mt-4">
                          <v-col >【共通】</v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="3"> 納品先得意先コード：</v-col>
                          <v-col cols="auto"> {{ spa_tok_cod}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3"> 納品先施設名：</v-col>
                          <v-col cols="auto"> {{ spa_tok_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3"> 製品名/規格/容量：</v-col>
                          <v-col cols="auto"> {{ spa_seihin_kikaku_yoryo}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="6" class="mt-8">【依頼情報】</v-col>
                          <v-col cols="6" class="mt-8">【販売実績】</v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="3"> 患者ID：</v-col>
                          <v-col cols="3"> {{ spa_kanja_id}}</v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="3">処方元医療機関名：</v-col>
                          <v-col cols="3"> {{spa_shoho_iryo_nm }}</v-col>

                          <v-col cols="3">伝票番号：</v-col>
                          <v-col cols="3"> {{spa_denpyo_bango }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3">診療科名：</v-col>
                          <v-col cols="3"> {{ spa_shinryoka_nm}}</v-col>

                          <v-col cols="3">売上計上年月日：</v-col>
                          <v-col cols="3"> {{ formatDate(spa_uriage_day) }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3">医師名：</v-col>
                          <v-col cols="3"> {{ spa_ishi_nm}}</v-col>

                          <v-col cols="3">担当営業部：</v-col>
                          <v-col cols="3"> {{ spa_eigyobu_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3">納品予定日(希望納期)：</v-col>
                          <v-col cols="3"> {{ formatDate(spa_nohin_day)}}</v-col>

                          <v-col cols="3">担当支店：</v-col>
                          <v-col cols="3"> {{ spa_shiten_nm}}</v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="3">スズケン支店名・担当者名：</v-col>
                          <v-col cols="3"> {{spa_shiten_tanto_nm }}</v-col>

                          <v-col cols="3">担当者名：</v-col>
                          <v-col cols="3"> {{ spa_tanto_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="3">注文数：</v-col>
                          <v-col cols="3"> {{spa_chumon_num }}</v-col>

                          <v-col cols="3">販売数：</v-col>
                          <v-col cols="3"> {{ spa_hanbai_nm}}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="2" class="mt-8 d-flex flex-row align-center">
                            <span>操作選択：</span>
                          </v-col>
                          
                          <v-col cols="3" class="mt-8 d-flex flex-row align-center" style="gap: 16px;">
                            <c-radio-group
                              :buttons="[
                                { label: '受注取消', value: '1' ,disabled:isTorikeshi},
                                { label: '返品', value: '2' ,disabled:isHenpin},
                              ]"
                              v-model="spa_ope_select"
                              value="0"
                              :inline=true
                              class="display_condition_select mr-6 w-100 custom-radio-group"
                              style="display: flex; gap: 16px;"
                              tabindex="2"
                          />
                            
                          </v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="9" offset="2" style="padding-top: 0; margin-top: 0;">
                            <div v-if="errorMessage" class="error_message ">
                              {{ errorMessage }}
                            </div>
                          </v-col>
                        </v-row>
                      </v-col>
                    </v-row>
                                      
                    <v-row>
                      <v-col>
                        <v-row style="padding-left: 50px;">
                          <v-col cols="3" class="mt-8">
                            <c-text-field
                              title="受注取消数量"
                              v-model="spa_ccl_suryo"
                              :disabled="spa_ope_select !=='1' || spa_all_cancel "
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :rules="[numberRule,positiveIntegerRule,checkTorikeshiNum]"
                              maxlength="8"
                              @blur="onInputfilterToCclSuryo(spa_ccl_suryo)"
                              @input="onInputfilterToCclSuryo(spa_ccl_suryo)"
                              tabindex="3"
                              inputmode="numeric"
                          />
                            <div v-if="errorMessageTorikeshi" class="error_message">
                              {{ errorMessageTorikeshi }}
                            </div>
                          </v-col>

                          <v-col cols="3" class="mt-8">
                            <v-checkbox
                              label="受注全取消"
                              v-model="spa_all_cancel"
                              :disabled="spa_ope_select !=='1' "                           
                              class="display_condition_select mr-6 w-100"
                              tabindex="4"
                          /></v-col>
                          
                          <v-col cols="3" class="mt-8">
                            <c-text-field
                              title="返品数量"
                              v-model="spa_ret_suryo"
                              :disabled="spa_ope_select !=='2' || spa_all_return "
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :rules="[numberRule,positiveIntegerRule,checkHenpinNum]"
                              maxlength="8"
                              @blur="onInputfilterToRetSuryo(spa_ret_suryo)"
                              @input="onInputfilterToRetSuryo(spa_ret_suryo)"
                              tabindex="5"
                              inputmode="numeric"
                          />
                            <div v-if="errorMessageHenpin" class="error_message">
                              {{ errorMessageHenpin }}
                            </div>
                          </v-col>

                          <v-col cols="3" class="mt-8">
                            <v-checkbox
                              label="全返品"
                              v-model="spa_all_return"
                              :disabled="spa_ope_select !=='2' "
                              class="display_condition_select mr-6 w-100"  
                              tabindex="6"
                          /></v-col>

                        </v-row>
                      </v-col>
                    </v-row>       
                  
                <v-row >
                  <v-col cols="6" class="d-flex flex-row justify-start"
                    ><c-btn
                      class="text-black nouki_btn_outlined"
                      text="一覧"
                      @click=" onClickBtn()"
                      tabindex="8"
                  /></v-col>
                  <v-col cols="6" class="d-flex justify-end"
                    ><c-btn class="nouki_btn" text="実行" @click="validate()" tabindex="7"
                  /></v-col>                 
                </v-row>
              </v-form>
            </template>
          </v-container>
        </v-card>
  
  </v-container>
</template>

<script setup lang="ts">
import { Ref, ref, onMounted, inject,watch, onUnmounted} from 'vue'
import CBtn from '@/components/control/CBtn.vue'
import CRadioGroup from '@/components/control/CRadioGroup.vue'
import CTextField from '@/components/control/CTextField.vue'

import Header from '@/components/view/SPHeader.vue'
import router from '@/router'

import {
  getCancelReturnInitKey,
  errorSnackbarKey,
  RegistCancelReturnKey,
} from '@/util/keys'
import { GetRequest, GetResponse } from '@/types/getReturnCancelInit'
import { PostRequest, PostResponse } from '@/types/registCancelReturn'

import messageList from '@/util/message.json'

import { SPSaleAchiveList } from '@/router/names'

import { GetCancelReturnInitImpl } from '@/api/impl/getCancelReturnInit'
import { RegistCancelReturnImpl } from '@/api/impl/registCancelReturn' 
import { getRequestParameterJ } from '@/util/cookies'
import { useDisplay } from 'vuetify'
import { confirmRequired } from '@/util/constant'

// API
/** 依頼情報、販売実績取得 */
const apiGetCancelReturnInit=inject(getCancelReturnInitKey) as GetCancelReturnInitImpl

/**受注取消・返品登録 */
const apiRegistCancelReturn=inject(RegistCancelReturnKey) as RegistCancelReturnImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 送信フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

/** 破棄確認ダイアログ開閉フラグ */
const discardConfirmDialog: Ref<boolean> =ref(false)

/** 登録・更新確認ダイアログ開閉フラグ */
const registerConfirmDialog: Ref<boolean> = ref(false)

/** 登録・更新完了ダイアログ開閉フラグ */
const registerCompleteDialog: Ref<boolean> = ref(false)

/** 納品先施設名 */
const spa_tok_nm: Ref<string> = ref('')

/** 納品先得意先コード */
const spa_tok_cod: Ref<string> = ref('')

/** 製品名 */
const spa_seihin_nm: Ref<string> = ref('')

/** 規格/容量 */
const spa_kikaku_ryo: Ref<string> = ref('')

/** 患者ID */
const spa_kanja_id: Ref<string> = ref('')

/** 処方元医療機関名 */
const spa_shoho_iryo_nm: Ref<string> = ref('')

/** 診療科名 */
const spa_shinryoka_nm: Ref<string> = ref('')

/** 医師名*/
const spa_ishi_nm: Ref<string> = ref('')

/** 納品予定日(希望納期) */
const spa_nohin_day: Ref<string> = ref('')

/** スズケン支店名・担当者名 */
const spa_shiten_tanto_nm: Ref<string> = ref('')

/** 注文数 */
const spa_chumon_num: Ref<string> = ref('')

/** 売上計上年月日 */
const spa_uriage_day: Ref<string> = ref('') 

/** 伝票番号 */
const spa_denpyo_bango: Ref<string> = ref('') 

/** 担当営業部 */
const spa_eigyobu_nm: Ref<string> = ref('') 

/** 担当支店 */
const spa_shiten_nm: Ref<string> = ref('') 

/** 担当者名 */
const spa_tanto_nm: Ref<string> = ref('') 

/** 販売数 */
const spa_hanbai_nm: Ref<string> = ref('') 

/** 操作選択 */
const spa_ope_select: Ref<string> = ref('')

/** 全返品 */
const spa_all_return: Ref<boolean> = ref(false)

/** 全返品(値保持用) */
const spa_all_return_hidden: Ref<boolean> = ref(false)

/** 返品数量 */
const spa_ret_suryo: Ref<string> = ref('')

/** 返品数量(値保持用) */
const spa_ret_suryo_hidden: Ref<string> = ref('')

/** 全取消 */
const spa_all_cancel: Ref<boolean> = ref(false)

/** 全取消(値保持用) */
const spa_all_cancel_hidden: Ref<boolean> = ref(false)

/** 取消数量 */
const spa_ccl_suryo: Ref<string> = ref('')

/** 取消数量(値保持用) */ 
const spa_ccl_suryo_hidden: Ref<string> = ref('')

/** 実行フラグ */
const execute_flg: Ref<boolean> = ref(false)

/** ラジオボタンの選択可否フラグ */
const isTorikeshi:Ref<boolean>=ref(false)
const isHenpin:Ref<boolean>=ref(false)

/**製品名/規格/容量 */
const spa_seihin_kikaku_yoryo:Ref<string>=ref('')

/**エラーメッセージ */
const errorMessage:Ref<string>=ref('')
/**エラーメッセージ(取消数量) */
const errorMessageTorikeshi: Ref<string>=ref('')
/**エラーメッセージ(返品数量) */
const errorMessageHenpin: Ref<string> =ref('')

const { mobile } =useDisplay()

/** 初期表示時 */
onMounted(async (): Promise<void> => {
  await getReturnCancelInit()
  confirmRequired.value=true
})

onUnmounted(() => {
  confirmRequired.value=false
})
/** 依頼情報、販売実績の取得 */
const getReturnCancelInit: () => Promise<void> = async () => {

  const param=getDecodedRequestParamete()
  console.log('param1:',param)

  const request: GetRequest = {
    nohinkahi_id:param.nohinkahi_id,
    dpy_bno:param.dpy_bno,
    dpy_kno_gb:param.dpy_kno_gb,
    dpy_no:param.dpy_no,
    dpy_lno:param.dpy_lno,
    dpy_ymd:formatDateToYyyymmdd(param.dpy_ymd),
    dpy_uriage_ymd:formatDateToYyyymmdd(param.dpy_uriage_ymd)
  }
  console.log('ReturnCancel request:', request)
  const res: GetResponse = (await apiGetCancelReturnInit.get(
    request
  )) as GetResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000042.replace('{0}','依頼情報、販売実績情報'))
    }
    return
  }

  console.log('del_re_infの状態:', res.del_re_inf);
  //販売実績情報を取得できない場合
  if(!res.del_re_inf[0].hanbai_nm){
    isHenpin.value=true
  }
   //依頼情報を取得できない場合
  if(!res.del_re_inf[0].chumon_nm){
    isTorikeshi.value=true
  }

  const rawTokCod=res.del_re_inf[0].tok_cod ?? res.del_re_inf[0].tokuisaki_cod ?? ''
  //取得データを設定する
  spa_tok_nm.value=res.del_re_inf[0].tok_nm ?? res.del_re_inf[0].tokuisaki_nm ?? ''
  spa_tok_cod.value=formatTokCod(rawTokCod)
  spa_seihin_nm.value=res.del_re_inf[0].seihin_nm ?? res.del_re_inf[0].syohin_nm ?? ''
  spa_kikaku_ryo.value=res.del_re_inf[0].kikaku_ryo ?? res.del_re_inf[0].syohin_ryo ?? ''
  spa_kanja_id.value=res.del_re_inf[0].kanja_id ? res.del_re_inf[0].kanja_id :''
  spa_shoho_iryo_nm.value=res.del_re_inf[0].shoho_iryo_nm ? res.del_re_inf[0].shoho_iryo_nm : ''
  spa_shinryoka_nm.value=res.del_re_inf[0].shinryoka_nm ? res.del_re_inf[0].shinryoka_nm : ''
  spa_ishi_nm.value=res.del_re_inf[0].ishi_nm ?res.del_re_inf[0].ishi_nm : ''
  spa_nohin_day.value=res.del_re_inf[0].nohin_day ? res.del_re_inf[0].nohin_day : ''
  spa_shiten_tanto_nm.value=res.del_re_inf[0].shiten_tanto_nm ? res.del_re_inf[0].shiten_tanto_nm : ''
  spa_chumon_num.value=res.del_re_inf[0].chumon_nm ? res.del_re_inf[0].chumon_nm : ''
  spa_uriage_day.value=res.del_re_inf[0].uriage_day ? res.del_re_inf[0].uriage_day : ''
  spa_denpyo_bango.value=res.del_re_inf[0].denpyo_bango ? res.del_re_inf[0].denpyo_bango : ''
  spa_eigyobu_nm.value=res.del_re_inf[0].eigyobu_nm ? res.del_re_inf[0].eigyobu_nm: ''
  spa_shiten_nm.value=res.del_re_inf[0].shiten_nm ? res.del_re_inf[0].shiten_nm: ''
  spa_tanto_nm.value=res.del_re_inf[0].tanto_nm ? res.del_re_inf[0].tanto_nm: ''
  spa_hanbai_nm.value=res.del_re_inf[0].hanbai_nm ? res.del_re_inf[0].hanbai_nm : ''

  spa_ret_suryo.value=res.del_re_inf[0].henpin_ryo ? (res.del_re_inf[0].henpin_ryo === '0' ? '' : res.del_re_inf[0].henpin_ryo) : ''
  spa_ccl_suryo.value=res.del_re_inf[0].torikeshi_ryo  ? (res.del_re_inf[0].torikeshi_ryo === '0' ? '' : res.del_re_inf[0].torikeshi_ryo) : ''
  spa_ret_suryo_hidden.value=res.del_re_inf[0].henpin_ryo ? (res.del_re_inf[0].henpin_ryo === '0' ? '' : res.del_re_inf[0].henpin_ryo) : ''
  spa_ccl_suryo_hidden.value=res.del_re_inf[0].torikeshi_ryo  ? (res.del_re_inf[0].torikeshi_ryo === '0' ? '' : res.del_re_inf[0].torikeshi_ryo) : ''

  spa_all_return.value=res.del_re_inf[0].henpin_status === '2'
  spa_all_cancel.value=res.del_re_inf[0].torikeshi_status === '2'
  spa_all_return_hidden.value=res.del_re_inf[0].henpin_status === '2'
  spa_all_cancel_hidden.value=res.del_re_inf[0].torikeshi_status === '2'

  spa_seihin_kikaku_yoryo.value=spa_seihin_nm.value + '/' + spa_kikaku_ryo.value
}

/** 受注取消・返品登録*/
const spSaleAchiveUpdate: () => Promise<void> = async () => {
  // if (execute_flg.value) {
  //   // 状況一覧へ遷移
  //   router.push({ name: SPSaleAchiveList })
  // } else {
  //   // 完了メッセージの表示
  //   execute_flg.value = !execute_flg.value
  // }

  const param=getDecodedRequestParamete()

  const request :PostRequest={
    dpy_bno:param.dpy_bno,
    dpy_kno_gb:param.dpy_kno_gb,
    dpy_no:param.dpy_no,
    dpy_lno:param.dpy_lno,
    dpy_ymd:formatDateToYyyymmdd(param.dpy_ymd),
    dpy_uriage_ymd:formatDateToYyyymmdd(param.dpy_uriage_ymd),
    nohinkahi_joho_id:param.nohinkahi_id,
    sousa_kbn:spa_ope_select.value,
    torikeshi_su:spa_ccl_suryo.value,
    torikeshi_flg:spa_all_cancel.value ? "1" : "0",
    henpin_suryo:spa_ret_suryo.value,
    henpin_flg:spa_all_return.value ? "1" : "0"
  }
  console.log('ReturnCancel register request:', request)
  const res : PostResponse = (await apiRegistCancelReturn.post(
    request
  )) as PostResponse

  if (res.nb_err_cod.toString() !== '200'){
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000050)
    }else if(res.nb_err_cod === '404'){
      snackbar!.value.show(messageList.E000050)
    }else if(res.nb_err_cod === '4001'){
      snackbar!.value.show(messageList.E000027.replace('{0}','受注取消不可'))
    }else if(res.nb_err_cod === '4002'){
      errorMessageTorikeshi.value=messageList.E000026
      
    }else if(res.nb_err_cod === '4003'){
      errorMessageTorikeshi.value=messageList.E000029.replace('{0}','受注取消数量')
    }else if(res.nb_err_cod === '4004'){
      snackbar!.value.show(messageList.E000027.replace('{0}','返品不可'))
    }else if(res.nb_err_cod === '4005'){
      errorMessageHenpin.value=messageList.E000028
    }else if(res.nb_err_cod === '4006'){
      errorMessageHenpin.value=messageList.E000029.replace('{0}','返品数量')
    }

    return
  }


  registerCompleteDialog.value = true
  return
  
}


/** 入力情報検証 */
const formCheck: () => Promise<void> = async () => {
  const { valid }: { valid: boolean } = await form.value?.validate()
  if (valid) {
    registerConfirmDialog.value = true
  }
}

async function validate(){
  

  console.log('取り消しエラーメッセージ：',errorMessageTorikeshi.value)
  if(spa_ope_select.value !== '1' && spa_ope_select.value !=='2'){
    errorMessage.value='操作選択をしてください'
  }

  if(spa_ope_select.value==='1' ){
    if(!spa_ccl_suryo.value && !spa_all_cancel.value){
      errorMessageTorikeshi.value='取消数量を入力してください'
    }

  }else if(spa_ope_select.value==='2'){
    if(!spa_ret_suryo.value && !spa_all_return.value){
      errorMessageHenpin.value='返品数量を入力してください'
    }
  }

  if(errorMessageHenpin.value || errorMessageTorikeshi.value || errorMessage.value){
    return
  }

  const isValid = await form.value?.validate()
  console.log('isValid:',isValid)
  if(!isValid?.valid){
    return
  }
   registerConfirmDialog.value = true
  // formCheck()

}

watch(spa_ccl_suryo,()=>{
  if(errorMessageTorikeshi.value){
    errorMessageTorikeshi.value=''
  }
})

/**半角数字のみ許可するルール */
const numberRule=(value: string) => {
  if(!value) return true;
  return /^\d+$/.test(value) || '半角数字で入力してください'
}

/**1以上の整数チェック */
const positiveIntegerRule =(value: string)=> {
  return !(parseInt(value,10) < 1) || messageList.E000023.replace('{0}','1以上の整数')
}

/**受注取消数量が注文数を超えていないかのチェック */
const checkTorikeshiNum=(value:number) => {
  if(value>parseInt(spa_chumon_num.value,10)){
    return messageList.E000026
  }
  return true
}

/**返品数量が販売数を超えていないかのチェック */
const checkHenpinNum=(value: number) => {
  if(value > parseInt(spa_hanbai_nm.value,10)){
     return messageList.E000028
  }
  return true
}

/** 入力項目．受注取消数量　入力フィルター */ 
const onInputfilterToCclSuryo = (val: string) => {
  // 半角数字のみを残す
  spa_ccl_suryo.value = val.replace(/[^0-9]/g, '')
}

/** 入力項目．返品数量　入力フィルター */ 
const onInputfilterToRetSuryo = (val: string) => {
  // 半角数字のみを残す
  spa_ret_suryo.value = val.replace(/[^0-9]/g, '')
}

//Cookieから値を取得して、デコードする関数
function getDecodedRequestParamete(){
  //Cookieから値を取得
  let paramEncoded: string | undefined = getRequestParameterJ()

  const decodedStr=decodeBase64Url(paramEncoded)
  console.log('Decoded JSON string:',decodedStr)

  let baseURL64=JSON.parse(decodedStr)

  return baseURL64
}

//Base64URLをデコード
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


/**ラジオボタンの監視 */
watch(spa_ope_select,(newVal) => {
  if (newVal === '1'){
    //受注取消選択時は返品数量、全返品チェックボックスをリセット・非活性
    spa_ret_suryo.value=''
    spa_all_return.value=false
    errorMessage.value=''
    errorMessageTorikeshi.value=''
    errorMessageHenpin.value=''
    //初期表示で取得した受注取消数量を設定
    spa_all_cancel.value=spa_all_cancel_hidden.value
    if (spa_all_cancel.value) {
      // 全取消の場合は空を設定
      spa_ccl_suryo.value = ''
    } else {
      spa_ccl_suryo.value=spa_ccl_suryo_hidden.value
    }
  }else if(newVal === '2'){
    //返品選択時は受注取消数量、受注全取消チェックボックスをリセット・非活性
    spa_ccl_suryo.value=''
    spa_all_cancel.value=false
    errorMessage.value=''
    errorMessageTorikeshi.value=''
    errorMessageHenpin.value=''
    //初期表示で取得した返品数量を設定
    spa_all_return.value=spa_all_return_hidden.value
    if (spa_all_return.value) {
      spa_ret_suryo.value=''
    } else {
      spa_ret_suryo.value=spa_ret_suryo_hidden.value
    }
  }
})

/**受注全取消チェックボックスの監視 */
watch(spa_all_cancel,(newVal)=> {
  if(newVal){
    spa_ccl_suryo.value=''
    errorMessageTorikeshi.value=''
  }
})

/**全返品チェックボックスの監視 */
watch(spa_all_return,(newVal)=>{
  if(newVal){
    spa_ret_suryo.value=''
    errorMessageHenpin.value=''
  }
})

/**受注取消数量の監視 */
watch(spa_ccl_suryo,(newVal)=> {
  if(newVal !== ''){
    errorMessageTorikeshi.value=''
  }
})

/**返品数量の監視 */
watch(spa_ret_suryo,(newVal)=>{
  if(newVal !== ''){
    errorMessageHenpin.value=''
  }
})

//日付の形式を変更する(yyyymmdd→yyyy/m/d)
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

//納品先コードを4桁-3桁に加工する関数
function formatTokCod(code: string): string{
  if(!code || code.length !==7) return code
  return code.slice(0,4) + '-' + code.slice(4,7)
}

const onClickBtn:() => void = () =>{
  discardConfirmDialog.value=true
}

const toSPSaleAchiveList: () => void = () => {

  spa_ope_select.value = ''
  spa_all_return.value = false
  spa_ret_suryo.value = ''
  spa_all_cancel.value = false
  spa_ccl_suryo.value = ''


  router.push({ name: SPSaleAchiveList })
}

</script>
<style>
.v-checkbox * {
  /* テキストボックスの高さ */
  padding: 0px !important;
  min-height: 40px !important;
}

.custom-radio-group > * {
  display: flex !important;
  flex-direction: row !important;
  gap: 16px;
}

/** 非活性時文字を黒くする。 */
.override_disabled .v-field.v-field--disabled {
  opacity: 1 !important;
  background-color: #f6f6f6 !important;
}
</style>
