<template>
  <!-- ヘッダ部分 -->
  <Header :menu-view-fg="true" :isMSUser="false" sub-title="患者ID入力" />
  <!-- 検索結果 -->

  <v-dialog
    v-model="registerConfirmDialog"
    class="d-flex align-start"
  >
    <v-card class="my-2">
      <v-container>
        <v-row class="d-flex justify-center">
          <v-col class="d-flex justify-center" style="line-height: 1.6;text-align: center;">
            入力した内容で登録します。<br></br>
            よろしいですか？
          </v-col>
        </v-row class="d-flex justify-center">

        <v-row class="d-flex justify-center">
          <v-col cols="auto">
            <v-btn
              class="text-black nouki_btn_outlined"
              variant="outlined"
              @click="registerConfirmDialog = false"
              >キャンセル</v-btn
            >
          </v-col>
          <v-col cols="auto" class="d-flex justify-end">
            <c-btn
              class="nouki_btn"
              text="OK"
              @click="
                ;(registerConfirmDialog = false),
                  patientIdInput()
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
          <v-col class="d-flex justify-center" style="line-height: 1.6;text-align: center;">
            登録が完了しました。
          </v-col>
        </v-row>
        <v-row class="d-flex justify-center">
          <v-col cols="auto">
            <c-btn
              class="nouki_btn"
              text="OK"
              @click="registerCompleteDialog = false,toSPSaleAchiveList()"
          /></v-col>
        </v-row>
      </v-container>
    </v-card>
  </v-dialog>

  
    <v-container style="font-size: large">
      <v-card>
      <template v-if="mobile">
        <v-form ref="form">
          <!--スマホサイズ用レイアウト-->
          <v-row >
            <v-col >
                
              <v-row class="d-flex justify-center mb-4" style="width: 100% ; margin-top:16px;">
                <v-col cols="auto" class="required-mark" style="color: red; ">＊</v-col>
                <v-col cols="10">
                  <c-text-field
                    title="患者ID"
                    v-model="spa_knjjh_id"
                    maxlength="20"
                    :rules="[requireRule('患者ID'), patientIdFormatRule]"
                    :disabled="false"
                    @blur="onPatientIdChange(spa_knjjh_id)"
                    @input="onInputfilterKnjjhId(spa_knjjh_id)"
                    @update:modelValue="handlePatientIdInput"
                    tabindex="1"
                    inputmode="numeric"
                  />
                <p v-if="patientIdErrorFlg"  class="error_message">{{ errorMessagePatientId }}</p>
                </v-col>
              </v-row>
              <v-row justify="center">
                <v-col cols="10" sm="9">

                
                  <v-row >            
                    <v-col cols="6"  sm="4" class=" text-left item-label">納品先得意先コード：</v-col>
                    <v-col cols="6"  sm="auto" >{{ tokCod }}</v-col>
                  </v-row>

                  <v-row >            
                    <v-col cols="6"  sm="4" class=" text-left item-label" style="white-space: nowrap;">納品先施設名：</v-col>
                    <v-col cols="6"  sm="auto" >{{ tokName }}</v-col>
                  </v-row>

                  <v-row>
                    <v-col cols="6"  sm="4" class="text-left" style="white-space: nowrap;">製品名/規格/容量：</v-col>
                    <v-col cols="6" sm="8">{{ productName }}</v-col>
                  </v-row>

                  <v-row class="">                   
                    <v-col cols="6" sm="4" class="text-left">販売数：</v-col>
                    <v-col cols="6" sm="8">{{ salesCount }}</v-col>
                  </v-row>

                  <v-row >
                    <v-col cols="6" sm="4" class="text-left">伝票No.：</v-col>
                    <v-col cols="6" sm="8">{{ fullDpyNo }}</v-col>
                  </v-row>
                
                  <v-row >
                    <v-col cols="6" sm="4" class="text-left">伝票行：</v-col>
                    <v-col cols="6" sm="8">{{ dpyLno }}</v-col>
                  </v-row>

                  <v-row >
                    <v-col cols="6" sm="4" class="text-left" style="white-space: nowrap;">売上計上年月日：</v-col>
                    <v-col cols="6" sm="8">{{ formatDate(salesDate) }}</v-col>
                  </v-row>
                </v-col>
              </v-row>

              <!--空白行-->
              <v-row style="height:50px;"></v-row>

              <div >
                <v-row align="start" style="margin-bottom: 1px; margin-left: 10px;">
                  <v-col cols="auto">コメント：                   
                  </v-col>
                  <v-col  style="padding-left:0;">
                    <p v-if="connectionCandidatesMessage" class="error_message" style="font-size: 0.8rem; margin: 0; padding: 0px">{{ connectionCandidatesMessage }}</p>
                  </v-col>
                </v-row>
                <v-radio-group v-model="selectedId">
                  <v-data-table-virtual
        
                    density="compact"
                    :headers="headers"
                    :items="nohinList"
                    no-data-text=""
                    hover
                  >
                    <template #[`item.selection`]="{ item }">                      
                      <v-radio
                        :value="item.uu_id"                 
                        dense
                        hide-details
                        class="v-radio"
                      />                  
                    </template>

                    <template #[`item.chumon_jitsu_suryo`]="{ item }">
                      <div style="text-align: right;">
                        {{ item.chumon_jitsu_suryo }}
                      </div>
                    </template>

                    <template #[`item.hanbai_jitsu_suryo`]="{ item }">
                      <div style="text-align:right;">
                        {{  item.hanbai_jitsu_suryo }}
                      </div>
                    </template>
                                        
                  </v-data-table-virtual>
                </v-radio-group>
              </div>
              <!--空白行-->
              <v-row style="height:50px;"></v-row>

              <v-col cols="12" sm="12">
                <v-row class="mt-4 align-self-start" justify="center"  style="gap: 70px;" >
                  <v-col cols="4"  class=" d-flex justify-start mb-4">
                    <c-btn class="text-black nouki_btn_outlined" text="一覧" @click="showDiscardConfirmDialog"/>
                    <DiscardConfirmDialog ref="discardConfirmDialogRef" v-model:dialogShowProp="showDialog"/>
                  </v-col>

                  <v-col cols="auto"  class="mb-4">
                    <c-btn class="nouki_btn" text="登録" @click="formCheck()"/>
                  </v-col>
                </v-row>
              </v-col>
            </v-col>
          </v-row> 
        </v-form>
      </template>

      <template v-else>
        <v-row>
          <v-col>
            <v-card>
              <v-container>
                <v-form ref="form" tabindex="1">
                  <v-row>
                    <v-col>
                      <!--患者ID入力-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" class="required-mark" style="color: red;">＊</v-col>
                        <v-col cols="6" >
                          <c-text-field
                            title="患者ID"
                            v-model="spa_knjjh_id"
                            class="display_condition_select mr-6 w-100"
                            maxlength="20"
                            :rules="[requireRule('患者ID'),patientIdFormatRule]"
                            :disabled="false"
                            @blur="onPatientIdChange(spa_knjjh_id)"
                            @input="onInputfilterKnjjhId(spa_knjjh_id)"
                            @update:modelValue="handlePatientIdInput"
                            tabindex="2"
                            inputmode="numeric"
                        />
                        <p v-if="patientIdErrorFlg"  class="error_message">{{ errorMessagePatientId }}</p>
                        </v-col>
                      </v-row>

                      <!--納品先得意先コード-->
                      <v-row class="d-flex justify-center align-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" sm="3" md="3">納品先得意先コード：</v-col>
                        <v-col cols="3">{{ tokCod }}</v-col>
                      </v-row>

                      <!--納品先施設名-->
                      <v-row class="d-flex justify-center align-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" sm="3" md="3">納品先施設名：</v-col>
                        <v-col cols="3">{{ tokName }}</v-col>
                      </v-row>

                      <!--製品名/規格/容量-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" >製品名/規格/容量：</v-col>
                        <v-col cols="3">{{ productName }}</v-col>
                      </v-row>

                      <!--販売数-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" >販売数：</v-col>
                        <v-col cols="3">{{ salesCount }}</v-col>
                      </v-row>

                      <!--伝票No.-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" >伝票No.：</v-col>
                        <v-col cols="3">{{ fullDpyNo }}</v-col>
                      </v-row>

                      <!--伝票行No.-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" >伝票行：</v-col>
                        <v-col cols="3">{{ dpyLno }}</v-col>
                      </v-row>

                      <!--売上計上年月日-->
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                        <v-col cols="3" >売上計上年月日：</v-col>
                        <v-col cols="3">{{ formatDate(salesDate) }}</v-col>
                      </v-row>
                    </v-col>
                  </v-row>
                  
                  <!--空白行-->
                  <v-row style="height:50px;"></v-row>

                  <div class="table-container">
                    <v-row align="center" style="margin-bottom: 1px;">
                      <v-col cols="auto">コメント：
                        
                      </v-col>
                      <v-col>
                        <p v-if="connectionCandidatesMessage" class="error_message" style="font-size: 1rem; padding: 0px">{{ connectionCandidatesMessage }}</p>
                      </v-col>
                    </v-row>
                    <v-radio-group v-model="selectedId" tabindex="3">
                      <v-data-table-virtual
            
                        density="compact"
                        :headers="headers"
                        :items="nohinList"
                        no-data-text=""
                        hover
                      >
                        <template #[`item.selection`]="{ item }">
                          <v-radio
                          :value="item.uu_id"                 
                          dense
                          hide-details
                          tabindex="4"
                          />
                        </template>
                        
                      </v-data-table-virtual>
                    </v-radio-group>
                  </div>
                  <!--空白行-->
                  <v-row style="height:50px;"></v-row>
                  

                  <v-row justify="center" class="mb-4">
                    
                    <v-col cols="6" class="d-flex justify-center">
                      <c-btn
                        class="text-black nouki_btn_outlined"
                        text="一覧"
                        @click="showDiscardConfirmDialog"
                        style="margin-right: 8px;"
                        tabindex="6"
                      />
                      
                      <DiscardConfirmDialog ref="discardConfirmDialogRef" v-model:dialogShowProp="showDialog"/>
                    </v-col>

                    <v-col cols="6" class="d-flex justify-center"
                      ><c-btn
                        class="nouki_btn"
                        text="登録"
                        prependIcon=""
                        color=""
                        @click="formCheck()"
                        tabindex="5"
                    /></v-col>

                  </v-row>
                </v-form>
                
              </v-container>
            </v-card>
          </v-col>
        </v-row>
      </template>
      </v-card>
    </v-container>
</template>

<script setup lang="ts">
import { Ref, ref, onMounted, inject,onUnmounted} from 'vue'
import CBtn from '@/components/control/CBtn.vue'
import CTextField from '@/components/control/CTextField.vue'

import Header from '@/components/view/SPHeader.vue'
import router from '@/router'
import { Headers } from '@/types/table'

import {
  spStatusPatientIdInputInitKey,
  spStatusPatientIdInputKey,
  errorSnackbarKey,
  ConnectionCandidatesKey,
} from '@/util/keys'

import {
  GetRequest as GetSPStatusPatientIdInputInitRequest,
  GetResponse as GetSPStatusPatientIdInputInitResponse,
} from '@/types/getSPStatusPatientIdInputInit'

import {
  GetRequest as GetSPStatusPatientIdInputRequest,
  GetResponse as GetSPStatusPatientIdInputResponse
}from '@/types/getSPStatusPatientIdInput'

import {
  GetRequest as GetPatientConnectionCandidateRequest,
  GetResponse as GetPatientConnectionCandidateResponse,
  NohinListInfo
}from '@/types/getPatientConnectionCandidate'

import messageList from '@/util/message.json'

import { 
  SPSaleAchiveList ,
  SPMedicalCaseInput,
  ERROR
} from '@/router/names'

import { 
  GetSPStatusPatientIdInputInitImpl 
} from '@/api/impl/getSPStatusPatientIdInputInit'

import{
  GetSPStatusPatientIdInputImpl
}from '@/api/impl/getSPStatusPatientIdInput'

import { 
  getRequestParameterH, 
  setRequestParameterH,
  setRequestParameterS
} from '@/util/cookies'

import DiscardConfirmDialog from '@/components/view/DiscardConfirmDialog.vue'
import { useDisplay } from 'vuetify'
import { useRoute } from 'vue-router'
import { red } from 'vuetify/util/colors'
import { watch } from 'vue'
import { getConnectionCandidateImpl } from '@/api/impl/getPatientConnectionCandidates'
import { confirmRequired } from '@/util/constant'

// API
/** 販売実績情報取得 */
const apiGetSPStatusPatientIdInputSearch = inject(
  spStatusPatientIdInputInitKey
) as GetSPStatusPatientIdInputInitImpl

/**患者ID入力(結合先一覧) */
const apiGetConnectionCandidates =inject(
  ConnectionCandidatesKey 
) as getConnectionCandidateImpl

/**患者ID入力
 */
const apiGetSPStatusPatientIdInput = inject(
  spStatusPatientIdInputKey
)as GetSPStatusPatientIdInputImpl
const valid=ref(false)

const { mobile } =useDisplay()

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 送信フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

/** 登録・更新確認ダイアログ開閉フラグ */
const registerConfirmDialog: Ref<boolean> = ref(false)

/** 登録・更新完了ダイアログ開閉フラグ */
const registerCompleteDialog: Ref<boolean> = ref(false)

/**破棄確認ダイアログ開閉フラグ */
const discardConfirmDialogRef=ref<InstanceType<typeof DiscardConfirmDialog> | null>(null)

/** 患者ID */
const spa_knjjh_id: Ref<string> = ref('')

/**得意先名 */
const tokName:Ref<string> = ref('')

/** 得意先コード */
const tokCod: Ref<string> = ref('')

/**製品名 */
const productName:Ref<string> = ref('')

/** 販売数 */
const salesCount: Ref<string> = ref('')

/** 伝票部No. */
const dpyBno:Ref<string>=ref('')

/** 伝票課No.(外部) */
const dpyKno:Ref<string>=ref('')

/** 伝票No. */
const dpyNo:Ref<string>=ref('')

/** 伝票No.(伝票No.-伝票部No.-伝票課No.(外部)) */
const fullDpyNo: Ref<string> = ref('')

/** 伝票行No. */
const dpyLno: Ref<string> = ref('')

/** 売上計上月日 */
const salesDate: Ref<string> = ref('')

/**企画名 */
const kikakuName:Ref<string>=ref('')

/**納品可否判断情報内部ID */
const nohinkahiId:Ref<string>=ref('')

const showDialog=ref(false)

const route=useRoute()

/**患者IDエラーフラグ */
const patientIdErrorFlg: Ref<boolean> =ref(false)

/**患者IDエラーメッセージ */
const errorMessagePatientId:Ref<string>=ref('')

/**結合先リスト */
const nohinList:Ref<Array<NohinListInfo>>=ref<
  Array<NohinListInfo>
>([])

/**結合先選択リストラジオボタン */
const selectedId:Ref<string> = ref('')

/**結合先コメント */
const connectionCandidatesMessage:Ref<string>=ref('')

/**ヘッダー */
const headers:Array<Headers>=[
  {key: 'selection', title: '選択', sortable: false, tdAlign: 'left', class:"select-column", width: '2%' },
  {key: 'kikan_nm', title: '処方元医療機関名', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  {key: 'shinryo_nm', title: '診療科名', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  {key: 'ishi_nm', title: '医師名', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  {key: 'chumon_jitsu_suryo', title: '注文数', sortable: false, tdAlign: 'left', class: 'order-count-cell', width: '3%' },
  {key: 'hanbai_jitsu_suryo', title: '販売数', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  {key: 'nohin_yotei_day', title: '納品予定日（希望納期）', sortable: false, tdAlign: 'left', class: '', width: '3%' },
  {key: 'himozuke_kekka', title: '結合状態', sortable: false, tdAlign: 'left', class: '', width: '3%' },
]

/** 初期表示時 */
onMounted(async (): Promise<void> => {
  await getSPSaleAchiveSearch()
  confirmRequired.value = true
})

onUnmounted(() => {
  confirmRequired.value = false 
})

//破棄確認ダイアログ呼び出し
const showDiscardConfirmDialog=async()=>{
  if(!discardConfirmDialogRef.value) return
  const result=await discardConfirmDialogRef.value.openDialog()
  if(result === 'confirm'){
    toSPSaleAchiveList();
  }else{
    
  }
}

/** 必須項目チェック */
const requireRule = (fieldName: string) => {
  return (value: string) => {
    return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/**半角数字記号のみ許可するルール */
const patientIdFormatRule=(value: string)=>{
  if(!value) return true;
  const pattern=/^[\x21-\x7E]+$/;
  return pattern.test(value) || '患者IDは半角英数字記号のみ入力可能です';
}

/** 入力項目．患者ID　入力フィルター */ 
const onInputfilterKnjjhId = (val: string) => {
  // 半角英数字記号カナのみを残す
  spa_knjjh_id.value = val.replace(/[^0-9A-Za-z\uFF61-\uFF9F#_-]/g, '')
}

watch(selectedId, (newVal) => {
  console.log('selectedId changed:', newVal)
})

/** 販売実績情報取得 */
const getSPSaleAchiveSearch: () => Promise<void> = async () => {

  //Cookieから値を取得
  let paramEncoded : string | undefined =getRequestParameterH()

  const decodedStr=decodeBase64Url(paramEncoded)
    
  const baseURL64=JSON.parse(decodedStr)

  const request: GetSPStatusPatientIdInputInitRequest = {
    dpy_bno: baseURL64.dpy_bno,
    dpy_kno_gb:baseURL64.dpy_kno_gb,
    dpy_no:baseURL64.dpy_no,
    dpy_lno:baseURL64.dpy_lno,
    dpy_ymd:formatDateToYyyymmdd(baseURL64.dpy_ymd),
    dpy_uriage_ymd:formatDateToYyyymmdd(baseURL64.dpy_uriage_ymd)
  }
  console.log('request:',request)
  const res: GetSPStatusPatientIdInputInitResponse = (await apiGetSPStatusPatientIdInputSearch.get(
    request
  )) as GetSPStatusPatientIdInputInitResponse
  console.log("内部エラーコード：",res.nb_err_cod)
  console.log("患者ID入力初期表示レスポンス：",res)
  if(res.nb_err_cod === '200'){

    //取得データを設定する
    tokName.value = res.lst_shoki_inf[0].tokuisaki_nm ? res.lst_shoki_inf[0].tokuisaki_nm : ''
    const tokCodRaw =res.lst_shoki_inf[0].tokuisaki_cod ?? ''
    tokCod.value=tokCodRaw.length == 7 ? tokCodRaw.substring(0,4) + '-' + tokCodRaw.substring(4,7) : tokCodRaw
    const syohinNm = res.lst_shoki_inf[0].syohin_nm ? res.lst_shoki_inf[0].syohin_nm : ''
    const syohinRyo = res.lst_shoki_inf[0].syohin_ryo ? res.lst_shoki_inf[0].syohin_ryo : ''
    productName.value=syohinNm && syohinRyo ? syohinNm +'/' +syohinRyo : syohinNm || syohinRyo || ''
    salesCount.value=res.lst_shoki_inf[0].hanbai_nm ? res.lst_shoki_inf[0].hanbai_nm : ''
    dpyBno.value=res.lst_shoki_inf[0].dpy_bno  ? res.lst_shoki_inf[0].dpy_bno : ''
    dpyKno.value=res.lst_shoki_inf[0].dpy_kno_gb ? res.lst_shoki_inf[0].dpy_kno_gb : ''
    dpyNo.value= res.lst_shoki_inf[0].dpy_no ? res.lst_shoki_inf[0].dpy_no : ''
    fullDpyNo.value = dpyBno.value && dpyKno.value && dpyNo.value ? dpyNo.value +'-'+ dpyBno.value +'-'+ dpyKno.value :''
    dpyLno.value = res.lst_shoki_inf[0].dpy_lno ? res.lst_shoki_inf[0].dpy_lno : ''
    salesDate.value = res.lst_shoki_inf[0].uriage_day ? res.lst_shoki_inf[0].uriage_day :''
    nohinkahiId.value=res.nabu_id ? res.nabu_id : ''
  }else if(res.nb_err_cod === '220'){
    // 患者ID入力済みの場合は症例明細画面へ遷移
    nohinkahiId.value=res.nabu_id ? res.nabu_id : ''
    const requestShorei={ 
      nohinkahi_joho_id:nohinkahiId.value
    }
    setRequestParameterS(updaterequestParameter(requestShorei))
    router.push({ name: SPMedicalCaseInput })
  }else{
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      snackbar!.value.show(messageList.E000042.replace('{0}','販売実績情報'))
      
    }
    return
  }
}

const onPatientIdChange = async (val: string) => {
  // 患者ID入力フィルター
  onInputfilterKnjjhId(val)
  if(!spa_knjjh_id.value){
    return
  }

  //患者ID入力完了時に結合先リストを取得
  await getConnectionCandidate()
}

const handlePatientIdInput = async(newVal: string | undefined) => {
  console.log('handlePatientIdInputが呼び出されました')
  selectedId.value = ''
  nohinList.value=[]
  connectionCandidatesMessage.value=''
  // await getConnectionCandidate()
}

/**結合先リスト取得 */
const getConnectionCandidate:() => Promise<void> = async() =>{
  connectionCandidatesMessage.value = '' 
  let paramEncoded : string | undefined =getRequestParameterH()

  const decodedStr=decodeBase64Url(paramEncoded)
    
  const baseURL64=JSON.parse(decodedStr)

  const request: GetPatientConnectionCandidateRequest= {
    knjjh_id:spa_knjjh_id.value,
    dpy_bno: baseURL64.dpy_bno,
    dpy_kno_gb:baseURL64.dpy_kno_gb,
    dpy_no:baseURL64.dpy_no,
    dpy_lno:baseURL64.dpy_lno,
    dpy_ymd:formatDateToYyyymmdd(baseURL64.dpy_ymd),
    dpy_uriage_ymd:formatDateToYyyymmdd(baseURL64.dpy_uriage_ymd)
  }
  console.log('結合先リスト取得リクエスト：',request)
  const res: GetPatientConnectionCandidateResponse =
    (await apiGetConnectionCandidates.get(
      request
    )) as GetPatientConnectionCandidateResponse
  console.log('結合先リスト取得レスポンス',res)
  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','結合先情報'))
    }
    else if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000047.replace('{0}','結合先情報'))
    }
    else if(res.nb_err_cod === '4001'){
      patientIdErrorFlg.value=true
      errorMessagePatientId.value=messageList.E000030
    }
    else if(res.nb_err_cod === '4002'){
      patientIdErrorFlg.value=true
      errorMessagePatientId.value=messageList.E000031
    }
    return
  }

  console.log('nohin_inf',res.nohin_inf)
  //結合リスト件数取得
  const totalCount=res.nohin_inf.length
  //未結合件数カウント
  const unconnectedCount=res.nohin_inf.filter(item => item.himozuke_kekka === '未結合').length

  if(totalCount === 0){
    connectionCandidatesMessage.value=''
  }
  //未結合が1つの場合
  else if(totalCount === 1 && unconnectedCount === 1){
    connectionCandidatesMessage.value=messageList.E000044
    selectedId.value = res.nohin_inf[0].uu_id
  //未結合が複数ある場合
  }else if(unconnectedCount > 1){
    connectionCandidatesMessage.value=messageList.E000045
  //未結合がない場合
  }else if(unconnectedCount === 0){
    connectionCandidatesMessage.value=messageList.E000046
  }
  console.log('コメント：',connectionCandidatesMessage.value)
  nohinList.value=res.nohin_inf.map(item => ({
      ...item,
      nohin_yotei_day:formatDate(item.nohin_yotei_day)
    }))
    

}

/**患者ID入力 */
const patientIdInput:()=>Promise<void> = async() =>{
  const baseURL=decodeBase64Url(getRequestParameterH())
  const baseURL64=JSON.parse(baseURL)
  console.log('baseURL64:',baseURL64)
  const request:GetSPStatusPatientIdInputRequest={
    nohinkahi_joho_id:selectedId.value,
    dpy_bno:baseURL64.dpy_bno,
    dpy_kno_gb:baseURL64.dpy_kno_gb,
    dpy_no:baseURL64.dpy_no,
    dpy_lno:baseURL64.dpy_lno,
    dpy_ymd:formatDateToYyyymmdd(baseURL64.dpy_ymd),
    dpy_uriage_ymd:formatDateToYyyymmdd(baseURL64.dpy_uriage_ymd),
  }
  console.log('patientID input request:',request)
  const res:GetSPStatusPatientIdInputResponse=(await apiGetSPStatusPatientIdInput.post(
    request
  )) as GetSPStatusPatientIdInputResponse

  if(res.nb_err_cod === '200'){
    registerCompleteDialog.value=true
  }

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000021.replace('{0}','登録'))
    }
    else if(res.nb_err_cod === '404'){
      snackbar!.value.show(messageList.E000021.replace('{0}','登録'))
    }

    return
  }
}

/** 入力情報検証 */
const formCheck: () => Promise<void> = async () => {
  const result  = await form.value?.validate()
  if (!result.valid) {
    return
  }
  if(!selectedId.value){
    return
  }
  registerConfirmDialog.value = true
}

/**患者IDの監視 */
watch(spa_knjjh_id, () =>{
  if(errorMessagePatientId.value){
    patientIdErrorFlg.value=false
    errorMessagePatientId.value=''
  }
})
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

//状況一覧画面へ遷移
const toSPSaleAchiveList: () => void = () => {
  spa_knjjh_id.value = ''

  router.push({ name: SPSaleAchiveList })
}

</script>
<style>
.v-checkbox * {
  /* テキストボックスの高さ */
  padding: 0px !important;
}

@media (min-width: 600px) and (max-width: 959px) {
  .your-container-class {
    margin-left: auto !important;
    margin-right: auto !important;
    text-align: center; 
  }
}

.table-container {
  max-width: 1000px; /* 幅を制限 */
  margin: 0 auto; /* 中央寄せ */
  padding: 16px;

}

.order-count-cell {
  text-align: right !important;
  padding-right: 8px; /* 余白調整 */
}
</style>