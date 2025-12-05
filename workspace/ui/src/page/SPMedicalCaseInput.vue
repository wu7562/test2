<template>
  <!-- ヘッダ部分 -->
  <Header
    :menu-view-fg="true"
    :isMSUser="false"
    :sub-title="
      currentMode === registerMode
        ? '症例情報入力'
        : currentMode === viewMode
        ? '症例閲覧'
        : '症例修正'
    "
    
  />
  <!-- 検索結果 -->
  <v-container
    style="font-size: large"
    :key="currentMode"
    :class="currentMode === viewMode ? 'bg-grey-lighten-2' : ''"
  >
    <v-row>
      <v-col>
        <v-card>
          <v-container>
            <template v-if="mobile">
              <v-form ref="form">
                <v-row>
                  <v-col>
                    <v-row
                      v-if="
                        currentMode === viewMode || currentMode === updateMode
                      "
                    >
                      <v-spacer />
                      <v-spacer />
                      <v-col
                        v-if="
                          currentMode === viewMode || currentMode === updateMode
                        "
                        cols="auto"
                        class="pb-0 mb-4"
                        style="text-decoration: underline; font-size: medium"
                        @click="switchModeViewAndUpdate()"
                        >{{
                          currentMode === viewMode
                            ? '閲覧モード'
                            : currentMode === updateMode
                            ? '編集モード'
                            : ''
                        }}</v-col
                      >
                                        
                    </v-row>
                    
                    <v-row>
                      <v-col cols="12">
                        <v-row >
                          <v-col cols="1" style="visibility: hidden">＊</v-col>
                          <v-col cols="6" >患者ID：</v-col>
                          <v-col cols="5" >{{ sph_patient_id }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" >処方元医療機関名：</v-col>
                          <v-col cols="5" >{{ sph_iryokikan_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" >診療科名：</v-col>
                          <v-col cols="5" >{{ sph_sinryoka_nm }}</v-col>
                        </v-row>
                          
                        <v-row>
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" >医師名：</v-col>
                          <v-col cols="5">{{ sph_doctor_nm }}</v-col>
                        </v-row>
                          
                        <v-row>
                          <v-col cols="1" class="required-mark" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" >納品先得意先コード：</v-col>
                          <v-col cols="5"> {{ sph_nohin_cod }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="1" class="required-mark" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" >納品先施設名：</v-col>
                          <v-col cols="5"> {{ sph_nohin_nm }}</v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>
                          <v-col cols="6" style="white-space: nowrap;">製品名/規格/容量：</v-col>
                          <v-col cols="5">{{ sph_medicine_nm }}</v-col>
                        </v-row>

                        
                        <v-row>        
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>               
                          <v-col cols="6" >数量：</v-col>
                          <v-col cols="5" >{{ sph_ord_num }}</v-col>
                        </v-row>
                          
                        <v-row>        
                          <v-col cols="1" style="visibility: hidden;">＊</v-col>                
                          <v-col cols="6" >納品日：</v-col>
                          <v-col cols="5" >{{ formatDate(sph_nohin_ymd) }}</v-col>
                        </v-row>
                          
                         

                        <v-row>                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)? 'hidden' : 'visible'}">＊</v-col>                       
                          <v-col cols="7" class="mb-3" style="text-align: left;">
                            <CVueDatePicker
                              placeholder="投与日"
                              v-model:date="sph_toyo_ymd"
                              class="display_condition_select mr-6 w-100"
                              :class="toyoYmdErrorFlg ? 'datepicker_error' : ''"
                              :disabled="
                                currentMode === viewMode || sph_toyo_ymd_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)
                              "          
                              @focusout="onToyoYmdFirstFocusFlg"   
                            />
                            <p v-if="toyoYmdErrorFlg" class="error_message">{{ errorMessageToyo }}</p>
                          </v-col>
                          <v-col cols="4"  class="d-flex align-center pa-0">
                            <v-checkbox
                              v-model="sph_toyo_ymd_unknown"
                              label="不明"
                              class="display_condition_select mr-6 w-100"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)"
                              @change="onToyoYmdUnknownChange"
                            />
                          </v-col>
                          <!-- <v-col cols="1" />                       -->
                        </v-row>

                        <v-row>                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)? 'hidden' : 'visible'}">＊</v-col>
                          <v-col cols="7" class="mb-3">
                            <CVueDatePicker
                              placeholder="処方日"
                              v-model:date="sph_shoho_date"
                              class="display_condition_select mr-6 w-100"
                              :class="shohoYmdErrorFlg ? 'datepicker_error' : ''"
                              :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD) ? [requireRule('処方日')] :[]"
                              :disabled="
                                currentMode === viewMode || sph_shoho_date_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)
                              "
                              @focusout="onShohoYmdFirstFocusFlg"
                            />
                            <p v-if="shohoYmdErrorFlg" class="error_message">{{ errorMessageShoho }}</p>
                          </v-col>                      
                          <v-col cols="4"  class="d-flex align-center pa-0">
                            <v-checkbox
                              v-model="sph_shoho_date_unknown"
                              label="不明"
                              class="display_condition_select mr-6 w-100"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)"
                              @change="onShohoDateUnknownChange"
                            />
                          </v-col>                                                      
                        </v-row>

                        <v-row >                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)? 'hidden' : 'visible'}">＊</v-col>
                          <v-col cols="7" class="mb-3">
                            <c-text-field
                              title="投与（処方）回数"
                              v-model="sph_toyo_kaisu"
                              class="display_condition_select w-100 override_disabled"
                              maxlength="8"
                              :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU) && !sph_toyo_kaisu_unknown ? [requireRuleWithToyoKaisu('投与（処方）回数',sph_toyo_kaisu_unknown),numberRule,positiveIntegerRule] :[]"
                              :disabled="
                                currentMode === viewMode || sph_toyo_kaisu_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)
                              "
                              ref="toyoKaisuFieldRef"
                              @blur="onInputfilterToToyoKaisu(sph_toyo_kaisu), () => { touchedToyoKaisu = true; }"
                              @input="onInputfilterToToyoKaisu(sph_toyo_kaisu)"
                              inputmode="numeric"
                            />
                            <p v-if="toyoKaisuErrorFlg"  class="error_message">{{ errorMessageToyoKaisu }}</p>
                          </v-col>
                          <v-col cols="4" class="d-flex align-center pa-0">
                            <v-checkbox
                              v-model="sph_toyo_kaisu_unknown"
                              label="不明"
                              class="display_condition_select w-100"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)"
                              @change="onToyoKaisuUnknownChange"
                            />
                          </v-col>                       
                        </v-row>

                        <v-row>                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo) ? 'hidden' : 'visible'}">＊</v-col>
                          <v-col cols="7" class="mb-3">
                            <c-text-field
                              title="投与（処方）量"
                              v-model="sph_toyo_ryo"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              maxlength="5"
                              :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo) ? [requireRule('投与（処方）量'),numberRule,positiveIntegerRule] :[]"
                              :disabled="
                                currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo)
                              "
                              @blur="onInputfilterToToyoRyo(sph_toyo_ryo)"
                              @input="onInputfilterToToyoRyo(sph_toyo_ryo)"
                              inputmode="numeric"
                          /></v-col>                                             
                        </v-row>

                        <v-row>                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days) ? 'hidden' : 'visible'}">＊</v-col>
                          <v-col cols="7" class="mb-3">
                            <c-text-field
                              title="処方日数"
                              v-model="sph_shoho_days"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              maxlength="8"
                              :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days) ? [requireRule('投与（処方）日数'),numberRule,positiveIntegerRule] :[]"
                              :disabled="
                                currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days)
                              "
                              @blur="onInputfilterToShohoDays(sph_shoho_days)"
                              @input="onInputfilterToShohoDays(sph_shoho_days)"
                              inputmode="numeric"
                          /></v-col>                      
                        </v-row>

                        <v-row>                    
                          <v-col cols="1" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)? 'hidden' : 'visible'}">＊</v-col>
                          <v-col cols="7" class="mb-3">
                            <CVueDatePicker
                              placeholder="次回投与(処方)予定日"
                              v-model:date="sph_next_toyo_ymd"
                              class="display_condition_select mr-6 w-100"       
                              :class="nextToyoYmdErrorFlg ? 'datepicker_error' : '' "                                                         
                              :disabled="
                                currentMode === viewMode || sph_next_toyo_ymd_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)
                              "
                              @focusout="onNextToyoYmdFirstFocusFlg"
                              @update:date="validateNextToyoYmd"
                            />
                            <div v-if="nextToyoYmdErrorFlg" class="error_message">
                              {{ errorMessageNextToyoYmd }}
                            </div>
                          </v-col>
                          <v-col cols="4"  class="d-flex align-center pa-0">
                            <v-checkbox
                              v-model="sph_next_toyo_ymd_unknown"
                              label="不明"
                              class="display_condition_select mr-6 w-100"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)"
                              @change="onNextToyoYmdUnknownChange"
                            />
                          </v-col>                      
                        </v-row> 

                        
                            

                        <v-row>                   
                          <v-col cols="1" class="required-mark" style="visibility: hidden;">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="MRへの連絡"
                              v-model="sph_mr_contact"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              maxlength="256"
                              :deleteLineBreakFlag="false"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_MR_RENRAKU)" 
                              @blur="validateMrContact()"                                               
                            />
                            <p v-if="errorMessageMrContact" class="error_message">{{ errorMessageMrContact }}</p>
                          </v-col>                   
                        </v-row>

                        <v-row>                 
                          <v-col cols="1" class="required-mark" style="visibility: hidden">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="備考1"
                              v-model="sph_biko_1"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :deleteLineBreakFlag="false"
                              maxlength="256"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO1)"
                          /></v-col>
                        </v-row>

                        <v-row>                     
                          <v-col cols="1" class="required-mark" style="visibility: hidden">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="備考2"
                              v-model="sph_biko_2"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :deleteLineBreakFlag="false"
                              maxlength="256"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO2)"
                          /></v-col>
                        </v-row>

                        <v-row>                     
                          <v-col cols="1" class="required-mark" style="visibility: hidden">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="備考3"
                              v-model="sph_biko_3"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :deleteLineBreakFlag="false"
                              maxlength="256"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO3)"
                          /></v-col>
                        </v-row>

                        <v-row>                      
                          <v-col cols="1" class="required-mark" style="visibility: hidden">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="備考4"
                              v-model="sph_biko_4"
                              class="display_condition_select mr-6 w-100 override_disabled"
                              :deleteLineBreakFlag="false"
                              maxlength="256"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO4)"
                          /></v-col>
                        </v-row>

                        <v-row>                                       
                          <v-col cols="1" class="required-mark" style="visibility: hidden">＊</v-col>
                          <v-col cols="10">
                            <c-text-field
                              title="備考5"
                              v-model="sph_biko_5"
                              class="display_condition_select mr-6 w-100 mb-3 override_disabled"
                              :deleteLineBreakFlag="false"
                              maxlength="256"
                              :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO5)"
                          /></v-col>
                        </v-row>
                      </v-col>
                    </v-row>                
                  </v-col>
                </v-row>

                <v-row>
                  <!-- <v-col cols="full" /> -->
                  <v-col cols="6" class="d-flex flex-row justify-center"
                    ><c-btn
                      class="text-black nouki_btn_outlined"
                      text="一覧"
                      
                      @click="onClickListBtn()"
                  /></v-col>
                  <v-col
                    v-if="
                      currentMode === registerMode || currentMode === updateMode
                    "
                    cols="6"
                    class="d-flex justify-center"
                    ><c-btn
                      class="nouki_btn"
                      :text="
                        currentMode === registerMode
                          ? '登録'
                          : currentMode === updateMode
                          ? '更新'
                          : ''
                      "
                      prependIcon=""
                      color=""
                      :readonly="currentMode === viewMode"
                      @click="formCheck()"
                  /></v-col>
                  <v-dialog
                    v-model="registerConfirmDialog"
                    class="d-flex align-start"
                  >
                    <v-card class="my-2">
                      <v-container>
                        <v-row v-if="currentMode === registerMode">
                          <v-col class="d-flex justify-center" style="line-height: 1.6; text-align: center;"
                            >入力した内容で登録します。<br />
                            よろしいですか？
                          </v-col>
                        </v-row>
                        <v-row v-if="currentMode === updateMode">
                          <v-col
                            class="d-flex justify-center"
                            style="line-height: 1.6; text-align: center;"
                          >
                            入力した内容で更新します。<br />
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
                              prependIcon=""
                              color=""
                              :dreadonly="
                                currentMode === viewMode ||
                                currentMode === updateMode
                              "
                              @click="onConfirmOk"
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
                        <v-row v-if="currentMode === registerMode">
                          <v-col class="d-flex justify-center" style="line-height: 1.6; text-align: center;">
                            登録が完了しました。
                          </v-col>
                        </v-row>
                        <v-row v-if="currentMode === updateMode">
                          <v-col
                            class="d-flex justify-center"
                            style="line-height: 1.6; text-align: center;"
                          >
                            更新が完了しました。
                          </v-col>
                        </v-row>
                        <v-row class="d-flex justify-center">
                          <v-col cols="auto" class="d-flex justify-end">
                            <c-btn
                              class="nouki_btn"
                              text="OK"
                              @click="onOkClick "
                            />
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>

                  <v-dialog
                    v-model="discardUpdateModeConfirmDialog"
                    class="d-flex align-start"
                  >
                    <v-card class="my-2">
                      <v-container>
                        <v-row>
                          <v-col
                            class="d-flex justify-center dialog-text"
                            style="line-height: 1.6; text-align: center;"
                            >入力内容が保存されていません。<br />
                            内容を破棄して画面を遷移してよろしいですか？
                          </v-col>
                        </v-row>
                        <v-row class="d-flex justify-center">
                          <v-col cols="auto"
                            ><v-btn
                              class="text-black nouki_btn_outlined"
                              variant="outlined"
                              @click="discardUpdateModeConfirmDialog = false,moveListDialog=false"
                              >キャンセル</v-btn
                            ></v-col
                          >
                          <v-col cols="auto" class="d-flex justify-end"
                            ><c-btn
                              class="nouki_btn"
                              text="OK"
                              prependIcon=""
                              color=""
                              :readonly="false"
                              @click="
                                ;(discardUpdateModeConfirmDialog = false),
                                  moveListDialog === true
                                    ? toStatusList()
                                    : onDiscardConfirmOk()
                              "
                          /></v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>

                </v-row>
              </v-form>
            </template>
            <template v-else>
              <v-form ref="form" tabindex="1">
                <v-row >
                  <v-col>
                    
                    <v-row 
                      v-if="
                        currentMode === viewMode || currentMode === updateMode
                      "
                      
                    >
                      <v-spacer />
                      <v-spacer />
                      <v-col
                       
                        tabindex="2"
                        cols="auto"
                        class="pb-0 mb-12"
                        style="text-decoration: underline; font-size: x-large"
                        @click="switchModeViewAndUpdate()"
                        @keydown.enter="
                          (moveListDialog = false), switchModeViewAndUpdate()
                        "
                        >{{
                          currentMode === viewMode
                            ? '閲覧モード'
                            : currentMode === updateMode
                            ? '編集モード'
                            : ''
                        }}</v-col
                      >
                      
                      
                    </v-row>
                    <v-row  >
                      <v-col cols="auto" style="visibility: hidden" >＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center header-item">患者ID：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center pl-2">{{ sph_patient_id }}</v-col>
                      
                      <v-col cols="6" class=" ml-auto">
                        <c-text-field
                          title="MRへの連絡"
                          v-model="sph_mr_contact"
                          class="display_condition_select mr-6 w-100 override_disabled"
                          maxlength="256"
                          :deleteLineBreakFlag="false"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_MR_RENRAKU)"     
                          @blur="validateMrContact()"      
                          :tabindex="currentMode !== viewMode ? 13 : -1"                    
                        />
                        <p v-if="errorMessageMrContact" class="error_message">{{ errorMessageMrContact }}</p>
                      </v-col>      
                    </v-row>

                    <v-row>
                      <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">処方元医療機関名：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_iryokikan_nm }}</v-col>

                      <v-col cols="6" class="ml-auto" >
                          <c-text-field
                            title="備考1"
                            v-model="sph_biko_1"
                            class="display_condition_select mr-6 w-100 override_disabled"
                            :deleteLineBreakFlag="false"
                            maxlength="256"
                            :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO1)"
                            :tabindex="currentMode !== viewMode ? 14 : -1"
                        /></v-col>                                  
                    </v-row>

                    <v-row >
                      <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">診療科名：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_sinryoka_nm }}</v-col>

                      <v-col cols="6"  class="ml-auto" >
                        <c-text-field
                          title="備考2"
                          v-model="sph_biko_2"
                          class="display_condition_select mr-6 w-100 override_disabled"
                          :deleteLineBreakFlag="false"
                          maxlength="256"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO2)"
                          :tabindex="currentMode !== viewMode ? 15 : -1"
                      /></v-col>                     
                    </v-row>

                    <v-row >
                      <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">医師名：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_doctor_nm }}</v-col>          

                      <v-col cols="6"  class="ml-auto">
                        <c-text-field
                          title="備考3"
                          v-model="sph_biko_3"
                          class="display_condition_select mr-6 w-100 override_disabled"
                          :deleteLineBreakFlag="false"
                          maxlength="256"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO3)"
                          :tabindex="currentMode !== viewMode ? 16 : -1"
                      /></v-col>                    
                    </v-row>

                    <v-row>
                      <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">納品先得意先コード：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_nohin_cod }}</v-col>    

                      <v-col cols="6"   class="ml-auto">
                        <c-text-field
                          title="備考4"
                          v-model="sph_biko_4"
                          class="display_condition_select mr-6 w-100 override_disabled"
                          :deleteLineBreakFlag="false"
                          maxlength="256"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO4)"
                          :tabindex="currentMode !== viewMode ? 17 : -1"
                      /></v-col>
                    </v-row>

                    <v-row>
                      <v-col cols="auto" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">納品先施設名：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_nohin_nm }}</v-col>    

                      <v-col cols="6" class="ml-auto">
                        <c-text-field
                          title="備考5"
                          v-model="sph_biko_5"
                          class="display_condition_select mr-6 w-100 override_disabled"
                          :deleteLineBreakFlag="false"
                          maxlength="256"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_BIKO5)"
                          :tabindex="currentMode !== viewMode ? 18 : -1"
                      /></v-col>
                    </v-row>
                    
                    <v-row >
                      <v-col cols="auto" class="mb-3" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">製品名/規格/容量：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_medicine_nm }}</v-col>

                      
                      
                    </v-row>

                    <v-row >
                      <v-col cols="auto"  class="mb-3" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">数量：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ sph_ord_num }}</v-col>

                      
                      
                    </v-row>
                    <v-row >                  
                      <v-col cols="auto" class="mb-3" style="visibility: hidden;">＊</v-col>
                      <v-col cols="3" sm="2" md="2" class="d-flex align-center">納品日：</v-col>
                      <v-col cols="2" sm="3" md="3" class="d-flex align-center">{{ formatDate(sph_nohin_ymd) }}</v-col>
                    </v-row>

                    <v-row >                    
                      <v-col cols="auto" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <CVueDatePicker
                          placeholder="投与日"
                          v-model:date="sph_toyo_ymd"
                          class="display_condition_select w-100 "
                          :class="toyoYmdErrorFlg ? 'datepicker_error' : ''"
                          :disabled="
                            currentMode === viewMode || sph_toyo_ymd_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)
                          "
                          @focusout="onToyoYmdFirstFocusFlg"
                          :tabindex="currentMode !== viewMode ? 3 : -1"
                        />
                        <p v-if="toyoYmdErrorFlg" class="error_message">{{ errorMessageToyo }}</p>
                      </v-col>
                      <v-col cols="2" class="d-flex align-center pa-0">
                        <v-checkbox
                          v-model="sph_toyo_ymd_unknown"
                          label="不明"
                          class="display_condition_select "
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)"
                          @change="onToyoYmdUnknownChange"
                          :tabindex="currentMode !== viewMode ? 4 : -1"
                        />
                      </v-col>
                      <!-- <v-col cols="1" />                       -->
                    </v-row>
                    
                    <v-row >                    
                      <v-col cols="auto" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <CVueDatePicker
                          placeholder="処方日"
                          v-model:date="sph_shoho_date"
                          class="display_condition_select w-100 "
                          :class="shohoYmdErrorFlg ? 'datepicker_error' : '' "
                          :disabled="
                            currentMode === viewMode || sph_shoho_date_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)
                          "
                          @focusout="onShohoYmdFirstFocusFlg"
                          :tabindex="currentMode !== viewMode ? 5 : -1"
                        />
                        <p v-if="shohoYmdErrorFlg"  class="error_message">{{ errorMessageShoho }}</p>
                      </v-col>                      
                      <v-col cols="2" class="d-flex align-center pa-0">
                        <v-checkbox
                          v-model="sph_shoho_date_unknown"
                          label="不明"
                          class="display_condition_select w-100 v-checkbox"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)"
                          @change="onShohoDateUnknownChange"
                          :tabindex="currentMode !== viewMode ? 6 : -1"
                        />
                      </v-col>                                                      
                    </v-row>

                    <v-row >                    
                      <v-col cols="auto" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <c-text-field
                          title="投与（処方）回数"
                          v-model="sph_toyo_kaisu"
                          class="display_condition_select w-100 override_disabled"
                          maxlength="8"
                          :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU) && !sph_toyo_kaisu_unknown ? [requireRuleWithToyoKaisu('投与（処方）回数',sph_toyo_kaisu_unknown),numberRule,positiveIntegerRule] :[]"
                          :disabled="
                            currentMode === viewMode || sph_toyo_kaisu_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)
                          "
                          ref="toyoKaisuFieldRef"
                          @blur="onInputfilterToToyoKaisu(sph_toyo_kaisu), () => { touchedToyoKaisu = true; }"
                          @input="onInputfilterToToyoKaisu(sph_toyo_kaisu)"
                          :tabindex="currentMode !== viewMode ? 7 : -1"
                          inputmode="numeric"
                        />
                        <p v-if="toyoKaisuErrorFlg"  class="error_message">{{ errorMessageToyoKaisu }}</p>
                      </v-col>
                      <v-col cols="2" class="d-flex align-center pa-0">
                        <v-checkbox
                          v-model="sph_toyo_kaisu_unknown"
                          label="不明"
                          class="display_condition_select w-100"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_KAISU)"
                          @change="onToyoKaisuUnknownChange"
                          :tabindex="currentMode !== viewMode ? 8 : -1"
                        />
                      </v-col>                      
                    </v-row>

                    <v-row >                    
                      <v-col cols="auto" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <c-text-field
                          title="投与（処方）量"
                          v-model="sph_toyo_ryo"
                          class="display_condition_select w-100 override_disabled "
                          maxlength="5"
                          :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo) ? [requireRule('投与（処方）量'),numberRule,positiveIntegerRule] :[]"
                          :disabled="
                            currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_Ryo)
                          "
                          @blur="onInputfilterToToyoRyo(sph_toyo_ryo)"
                          @input="onInputfilterToToyoRyo(sph_toyo_ryo)"
                          :tabindex="currentMode !== viewMode ? 9 : -1"
                          inputmode="numeric"
                      /></v-col>                                             
                    </v-row>

                    <v-row >                    
                      <v-col cols="auto" class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <c-text-field
                          title="処方日数"
                          v-model="sph_shoho_days"
                          class="display_condition_select w-100 override_disabled "
                          maxlength="8"
                          :rules="isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days) ? [requireRule('投与（処方）日数'),numberRule,positiveIntegerRule] :[]"
                          :disabled="
                            currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_Days)
                          "
                          @blur="onInputfilterToShohoDays(sph_shoho_days)"
                          @input="onInputfilterToShohoDays(sph_shoho_days)"
                          :tabindex="currentMode !== viewMode ? 10 : -1"
                          inputmode="numeric"
                      /></v-col>                      
                    </v-row>

                    <v-row >                    
                      <v-col cols="auto"  class="required-mark" :style="{color: 'red',visibility: currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)? 'hidden' : 'visible'}">＊</v-col>

                      <v-col cols="5" class="mb-3">
                        <CVueDatePicker
                          placeholder="次回投与(処方)予定日"
                          v-model:date="sph_next_toyo_ymd"
                          class="display_condition_select w-100"
                          :class="nextToyoYmdErrorFlg ? 'datepicker_error' : '' "                                
                          :disabled="
                            currentMode === viewMode || sph_next_toyo_ymd_unknown || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)
                          "
                          @focusout="onNextToyoYmdFirstFocusFlg"
                          @update:date="validateNextToyoYmd"
                          :tabindex="currentMode !== viewMode ? 11 : -1"
                        />
                        
                        <div v-if="errorMessageNextToyoYmd" class="error_message">
                          {{ errorMessageNextToyoYmd }}
                        </div>
                      </v-col>
                      <v-col cols="2" class="d-flex align-center pa-0">
                        <v-checkbox
                          v-model="sph_next_toyo_ymd_unknown"
                          label="不明"
                          class="display_condition_select w-100 v-checkbox"
                          :disabled="currentMode === viewMode || !isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)"
                          @change="onNextToyoYmdUnknownChange"
                          :tabindex="currentMode !== viewMode ? 12 : -1"
                        />
                      </v-col>                      
                    </v-row>                                    
                    
                  </v-col>
                </v-row>
                <v-row>
                  <!-- <v-col cols="full" /> -->
                  <v-col cols="6" class="d-flex flex-row justify-start"
                    ><c-btn
                      class="text-black nouki_btn_outlined"
                      text="一覧"                     
                      @click="onClickListBtn()"
                      tabindex="20"
                  /></v-col>
                  <v-col
                    v-if="
                      currentMode === registerMode || currentMode === updateMode
                    "
                    cols="6"
                    class="d-flex justify-end"
                    ><c-btn
                      class="nouki_btn"
                      :text="
                        currentMode === registerMode
                          ? '登録'
                          : currentMode === updateMode
                          ? '更新'
                          : ''
                      "
                      prependIcon=""
                      color=""
                      :readonly="currentMode === viewMode"
                      @click="formCheck()"
                      tabindex="19"
                  /></v-col>
                  <v-dialog
                    v-model="registerConfirmDialog"
                    class="d-flex align-start"
                  >
                    <v-card class="my-2">
                      <v-container>
                        <v-row v-if="currentMode === registerMode">
                          <v-col class="d-flex justify-center " style="line-height: 1.6; text-align: center;"
                            >入力した内容で登録します。<br />
                            よろしいですか。
                          </v-col>
                        </v-row>
                        <v-row v-if="currentMode === updateMode">
                          <v-col
                            class="d-flex justify-center"
                            style="line-height: 1.6; text-align: center;"
                          >
                            入力した内容で更新します。<br />
                            よろしいですか。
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
                              prependIcon=""
                              color=""
                              :dreadonly="
                                currentMode === viewMode ||
                                currentMode === updateMode
                              "
                              @click="onConfirmOk"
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
                        <v-row v-if="currentMode === registerMode">
                          <v-col class="d-flex justify-center" style="line-height: 1.6;text-align: center;">
                            登録が完了しました。
                          </v-col>
                        </v-row>
                        <v-row v-if="currentMode === updateMode">
                          <v-col
                            class="d-flex justify-center"
                            style="line-height: 1.6; text-align: center;"
                          >
                            更新が完了しました。
                          </v-col>
                        </v-row>
                        <v-row class="d-flex justify-center">
                          <v-col cols="auto" class="d-flex justify-end">
                            <c-btn
                              class="nouki_btn"
                              text="OK"
                              @click="onOkClick "
                            />
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>

                  <v-dialog
                    v-model="discardUpdateModeConfirmDialog"
                    class="d-flex align-start"
                  >
                    <v-card class="my-2">
                      <v-container>
                        <v-row>
                          <v-col
                            class="d-flex justify-center"
                            style="line-height: 1.6; text-align: center; white-space: nowrap;"
                            >入力内容が保存されていません。<br />
                            内容を破棄して画面を遷移してよろしいですか？
                          </v-col>
                        </v-row>
                        <v-row class="d-flex justify-center">
                          <v-col cols="auto"
                            ><v-btn
                              class="text-black nouki_btn_outlined"
                              variant="outlined"
                              @click="discardUpdateModeConfirmDialog = false,moveListDialog=false"
                              >キャンセル</v-btn
                            ></v-col
                          >
                          <v-col cols="auto" class="d-flex justify-end"
                            ><c-btn
                              class="nouki_btn"
                              text="OK"
                              prependIcon=""
                              color=""
                              :readonly="false"
                              @click="
                                ;(discardUpdateModeConfirmDialog = false),
                                  moveListDialog === true
                                    ? toStatusList()
                                    : onDiscardConfirmOk()
                              "
                          /></v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>

                </v-row>
              </v-form>
            </template>
          </v-container>


        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { Ref, ref, onMounted, inject,computed, toValue, watchEffect, onUnmounted} from 'vue'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import { SelectsBase } from '@/types/selects'
import Header from '@/components/view/SPHeader.vue'
import router from '@/router'
import {
  getSPMedicalCaseInitKey,
  updateMedicalCaseKey,
  errorSnackbarKey,
  getProjectNamesKey,
  registMedicalCaseKey,
  getInputControlKey,
} from '@/util/keys'
import { 
  GetRequest as GetRequestInit, 
  GetResponse as GetResponseInit
} from '@/types/getSPMedicalCaseInit'

import {
  GetRequest as GetProjectNamesRequest,
  GetResponse as GetProjectNamesResponse
}from '@/types/getProjectNames'

import { PostRequest, PostResponse } from '@/types/updateSPMedicalCase'

import { 
  PostRequest as RegistRequest, 
  PostResponse as RegistResponse  
} from '@/types/registerMedicalCase'
import { 
  InputControlInfo,
  GetRequest as GetInputControlRequest, 
  GetResponse as GetInputControlResponse,
} from '@/types/getInputControl'

import messageList from '@/util/message.json'
import { registerMode, viewMode, updateMode,ShoreInputKomokuId, confirmRequired} from '@/util/constant'

import { SPSaleAchiveList } from '@/router/names'
import { GetProjectNamesImpl } from '@/api/impl/getProjectNames'
import { GetSPMedicalCaseInitImpl } from '@/api/impl/getSPMedicalCaseInit'
import { UpdateSPMedicalCaseImpl } from '@/api/impl/updateSPMedicalCase'
import { getRequestParameterS, setRequestParameterS } from '@/util/cookies'
import  { useRoute } from 'vue-router'
import { watch } from 'vue'
import { RegistMedicalCaseImpl } from '@/api/impl/registMedicalCase'
import { GetInputControlImpl } from '@/api/impl/getInputControl'
import { useDisplay } from 'vuetify'
import { error } from 'console'
import { match } from 'assert'

// API
/**企画名リスト取得 */
const getProjectNamesApi=inject(getProjectNamesKey) as GetProjectNamesImpl

/** 症例情報取得 */
const apiGetSPMedicalCaseInit = inject(getSPMedicalCaseInitKey) as GetSPMedicalCaseInitImpl

/** 症例情報更新 */
const apiUpdateSPMedicalCase = inject(updateMedicalCaseKey) as UpdateSPMedicalCaseImpl

/** 症例情報新規登録 */
const apiRegistSPMedicalCase = inject(registMedicalCaseKey) as RegistMedicalCaseImpl

/** 入力可否制御取得 */
const getInputControlApi = inject(
  getInputControlKey
) as GetInputControlImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 送信フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

/** 現在のモード　1：未入力　2：閲覧　3：修正 */
const currentMode: Ref<number> = ref(registerMode)

/** 登録・更新確認ダイアログ開閉フラグ */
const registerConfirmDialog: Ref<boolean> = ref(false)

/** 登録・更新完了ダイアログ開閉フラグ */
const registerCompleteDialog: Ref<boolean> = ref(false)

/** 修正→閲覧モード遷移確認ダイアログ開閉フラグ。（修正→一覧画面遷移時も使用） */
const discardUpdateModeConfirmDialog: Ref<boolean> = ref(false)

const discardConfirmDialog:Ref<boolean> = ref(false)

/** 修正→一覧画面遷移フラグ */
const moveListDialog: Ref<boolean> = ref(false)

/**企画名 */
const kikaku_nm:Ref<string> = ref('')

/** 患者ID */
const sph_patient_id: Ref<string> = ref('')

/**処方元医療機関コード */
const sph_iryokikan_cod:Ref<string> =ref('')

/** 処方元医療機関名 */
const sph_iryokikan_nm: Ref<string> = ref('')

/** 診療科名 */
const sph_sinryoka_nm: Ref<string> = ref('')

/** 医師名 */
const sph_doctor_nm: Ref<string> = ref('')

/** 製品名/規格/容量 */
const sph_medicine_nm: Ref<string> = ref('')

/** 注文数 */
const sph_ord_num: Ref<string> = ref('')

/**納品日 */
const sph_nohin_ymd:Ref<string>=ref('')

/**　納品可否情報内部ID */
const sph_nohin_joho_id:Ref<string>=ref('')

/** 投与日 */
const sph_toyo_ymd: Ref<string> = ref('')

/** 投与日不明 */
const sph_toyo_ymd_unknown: Ref<boolean> = ref(false)

/** 処方日 */
const sph_shoho_date: Ref<string> = ref('')

/** 処方日不明 */
const sph_shoho_date_unknown: Ref<boolean> = ref(false)

/** 投与(処方)回数 */
const sph_toyo_kaisu: Ref<string> = ref('')

/** 投与(処方)回数不明 */
const sph_toyo_kaisu_unknown: Ref<boolean> = ref(false)

/** 投与（処方）量 */
const sph_toyo_ryo: Ref<string> = ref('')

/** 処方日数 */
const sph_shoho_days:Ref<string>=ref('')

/** 次回投与(処方)予定日 */
const sph_next_toyo_ymd: Ref<string> = ref('')

/** 次回投与(処方)予定日不明 */
const sph_next_toyo_ymd_unknown: Ref<boolean> = ref(false)

/** 納品先施設名コード*/
const sph_nohin_cod:Ref<string> = ref('')
  
/** 納品先施設名 */
const sph_nohin_nm: Ref<string> = ref('')

/** MRへの連絡 */
const sph_mr_contact: Ref<string> = ref('')

/** 備考1 */
const sph_biko_1: Ref<string> = ref('')

/** 備考2 */
const sph_biko_2: Ref<string> = ref('')

/** 備考3 */
const sph_biko_3: Ref<string> = ref('')

/** 備考4 */
const sph_biko_4: Ref<string> = ref('')

/** 備考5 */
const sph_biko_5: Ref<string> = ref('')

const route=useRoute()

/**投与(処方)回数エラーメッセージ */
const errorMessageToyoKaisu=ref('')
/**投与日エラーメッセージ*/
const errorMessageToyo=ref('')

/**処方日エラーメッセージ*/
const errorMessageShoho=ref('')

/** 次回投与(処方)予定日エラーメッセージ */
const errorMessageNextToyoYmd=ref('')

/**MRへの連絡エラーメッセージ */
const errorMessageMrContact: Ref<string> = ref('')

/**投与(処方)回数エラーフラグ */
const toyoKaisuErrorFlg:Ref<boolean>=ref(false)

/**投与日エラーフラグ */
const toyoYmdErrorFlg:Ref<boolean>=ref(false)

/**処方日エラーフラグ */
const shohoYmdErrorFlg:Ref<boolean>=ref(false)

/**次回投与(処方)予定日エラーフラグ */
const nextToyoYmdErrorFlg:Ref<boolean>=ref(false)

/**投与日初回フォーカスフラグ */
const toyoYmdFirstFocusFlg:Ref<boolean>=ref(false)

/**処方日初回フォーカスフラグ */
const shohoYmdFirstFocusFlg:Ref<boolean>=ref(false)

/**次回投与(処方)予定日フォーカスフラグ */
const nextToyoYmdFirstFocusFlg:Ref<boolean>=ref(false)

/**企画一覧 */
const kikakuList:Ref<Array<SelectsBase>>=ref<Array<SelectsBase>>([])

const { mobile } =useDisplay()

/** 投与回数が入力されたか判断するフラグ*/
const touchedToyoKaisu = ref(false)

/**企画ID */
const kikaku_id: Ref<string> = ref('')

/** 入力制御リスト */
const inputControlList: Ref<Array<InputControlInfo>> = ref<Array<InputControlInfo>>([])

const toyoKaisuFieldRef: Ref<any>=ref(null);

const isSubmitting=ref(false)

/** 症例画面初期表示時 */
onMounted(async (): Promise<void> => {
  // currentMode.value=viewMode
  console.log('form.value onMounted:', form.value)
  await getSPMedicalCaseInit()
  await getInputControl()
  if(currentMode.value !== viewMode){
    //閲覧モード以外の場合、メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示する
    confirmRequired.value = true
  }
})

onUnmounted(() => {
  confirmRequired.value = false 
})

/**入力可否制御取得 */
const getInputControl:() => Promise<void> = async() =>{
  
  //リクエストを設定
  const request: GetInputControlRequest ={
    gamenId:'DSN211',
    kikakuId:kikaku_id.value,
  }

  //入力可否制御取得AP
  const res:GetInputControlResponse=(await getInputControlApi.get(
    request
  )) as GetInputControlResponse

  if(res.nb_err_cod.toString() !== '200'){
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    return
  }

  //入力制御リストを設定
  inputControlList.value=res.inputControlList

}

/**入力可否判定 */
const isInputEnabled=(komokuId: string) => {
  //入力制御リストが空の場合、true(入力可能)を返す
  if(inputControlList.value.length===0){
    return true
  }
  //入力制御リスト内の項目IDと一致する入力可否を返す
  const target =inputControlList.value.find((x) => x.komokuId === komokuId)
  // 取得した入力可否を返す。取得できていない場合はtrueを返す。
  return target ? target.inputEnabled : true
}

/** 必須項目チェック */
const requireRule = (fieldName: string,unknownFlag?: boolean | Ref<boolean>) => {
  return (value: string) => {
    const isUnknown = typeof unknownFlag === 'boolean' ? unknownFlag : unknownFlag?.value ?? false;
    if(isUnknown){
      return true
    }
    return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/**必須項目チェック(投与回数) */
const requireRuleWithToyoKaisu=(fieldName: string, unknownFlag?: boolean | Ref<boolean>)=>{
  return (value: string)=>{
    const isUnknown =typeof unknownFlag === 'boolean' ? unknownFlag : unknownFlag?.value ?? false;
    if(isUnknown) {
      return true;
    }
    if(!touchedToyoKaisu.value && !isSubmitting.value) {
      return true;
    }
    return !!value || messageList.E000001.replace('{0}', fieldName);
  }
}

/** 入力項目．投与(処方)回数　入力フィルター */ 
const onInputfilterToToyoKaisu = (val: string) => {
  // 半角英数字のみを残す
  sph_toyo_kaisu.value = val.replace(/[^0-9]/g, '')
}

/** 入力項目．投与(処方)量　入力フィルター */ 
const onInputfilterToToyoRyo = (val: string) => {
  // 半角英数字のみを残す
  sph_toyo_ryo.value = val.replace(/[^0-9]/g, '')
}

/** 入力項目．処方日数　入力フィルター */ 
const onInputfilterToShohoDays = (val: string) => {
  // 半角英数字のみを残す
  sph_shoho_days.value = val.replace(/[^0-9]/g, '')
}

/**  投与日フォーカスフラグをオンにする*/
const onToyoYmdFirstFocusFlg = () =>{
  toyoYmdFirstFocusFlg.value = true
}

/** 処方日フォーカスフラグをオンにする */
const onShohoYmdFirstFocusFlg = () => {
  shohoYmdFirstFocusFlg.value = true
}

/**次回投与(処方)予定日フォーカスフラグをオンにする */
const onNextToyoYmdFirstFocusFlg = () =>{
  nextToyoYmdFirstFocusFlg.value =true
}

/**投与日入力チェック */
function toyoYmdRule() {
  //エラーフラグとエラーメッセージを初期化
  toyoYmdErrorFlg.value=false
  errorMessageToyo.value=''

  //閲覧モードの場合はチェックしない
  if(currentMode.value === viewMode){
    return
  }
  //入力不可の場合はチェックしない
  if(!isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_TOYO_YMD)){
    return
  }
  //不明チェックボックスがOnの場合はチェックしない
  if(sph_toyo_ymd_unknown.value){
    return
  }

  //初回フォーカス後チェック処理を行う
  if(toyoYmdFirstFocusFlg.value){
    if(sph_toyo_ymd.value === null || sph_toyo_ymd.value === ''){
      toyoYmdErrorFlg.value=true
      errorMessageToyo.value=messageList.E000001.replace('{0}','投与日')
    }
  }
}

/**処方日入力チェック */
function shohoYmdRule() {
  //エラーフラグとエラーメッセージを初期化
  shohoYmdErrorFlg.value=false
  errorMessageShoho.value=''

  //閲覧モードの場合はチェックしない
  if(currentMode.value === viewMode){
    return
  }
  //入力不可の場合はチェックしない
  if(!isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_SHOHO_YMD)){
    return
  }
  //不明チェックボックスがOnの場合はチェックしない
  if(sph_shoho_date_unknown.value){
    return
  }

  //初回フォーカス後チェック処理を行う
  if(shohoYmdFirstFocusFlg.value){
    if(sph_shoho_date.value === null || sph_shoho_date.value === ''){
      shohoYmdErrorFlg.value=true
      errorMessageShoho.value=messageList.E000001.replace('{0}','処方日')
    }
  }

}

// /**次回投与(処方)予定日 */
function nextToyoYmdRule(){
  //エラーフラグとエラーメッセージを初期化
  nextToyoYmdErrorFlg.value=false
  errorMessageNextToyoYmd.value=''

  //閲覧モードの場合はチェックしない
  if(currentMode.value === viewMode){
    return
  }

  //入力不可の場合はチェックしない
  if(!isInputEnabled(ShoreInputKomokuId.KOMOKU_ID_NEXT_SHOHO_YMD)){
    return
  }

  //不明チェックボックスがOnの場合はチェックしない
  if(sph_next_toyo_ymd_unknown.value){
    return
  }

  //初回フォーカス後チェック処理を行う
  if(nextToyoYmdFirstFocusFlg.value){
    console.log('フォーカス後チェックが呼び出されました')
    if(sph_next_toyo_ymd.value === null || sph_next_toyo_ymd.value === ''){
      nextToyoYmdErrorFlg.value=true
      errorMessageNextToyoYmd.value=messageList.E000001.replace('{0}','次回投与(処方)予定日')
      console.log('次回投与予定日エラーメッセージの設定:',errorMessageNextToyoYmd.value)
    }
    validateNextToyoYmd()

  }

}


/**半角数字のみ許可するルール */
const numberRule=(value: string)=>{
  if(!value) return true;
   return /^\d+$/.test(value) || '半角数字で入力してください'
}

/**1以上の整数チェック */
const positiveIntegerRule =(val: string)=>{
  //閲覧モードの場合はチェックしない
  if(currentMode.value=== viewMode){
    return true;
  }
  return !(parseInt(val,10) < 1) || messageList.E000023.replace('{0}','1以上の整数')
}

/** 症例情報取得 */
const getSPMedicalCaseInit: () => Promise<void> = async () => {
  // currentMode.value=viewMode
  //Cookieから値を取得
  const param=getDecodedRequestParamete()
  console.log(param)
  
  const request: GetRequestInit ={
    nohinkahi_joho_id:param.nohinkahi_joho_id
  }

  const res: GetResponseInit =(await apiGetSPMedicalCaseInit.get(
    request
  )) as GetResponseInit

  if(res.nb_err_cod.toString() !== '200'){
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000048.replace('{0}','対象の症例情報'))
    }
    else if(res.nb_err_cod === '404'){
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000042.replace('{0}','症例情報'))
    }
    return
  }
  console.log('レスポンス：',res)
  kikaku_id.value=res.kikaku_id ? res.kikaku_id : ''
  kikaku_nm.value=res.kikaku_mei ? res.kikaku_mei: ''
  sph_patient_id.value=res.knjjh_id ? res.knjjh_id: ''
  sph_iryokikan_cod.value=res.shoho_moto_iryokikan_code ? res.shoho_moto_iryokikan_code: ''
  sph_iryokikan_nm.value=res.shoho_moto_iryokikan_name ? res.shoho_moto_iryokikan_name: ''
  sph_sinryoka_nm.value=res.shinryoka_mei ? res.shinryoka_mei : ''
  sph_doctor_nm.value=res.ishi_mei ? res.ishi_mei : '' 
  sph_medicine_nm.value=res.seihin_mei ? res.seihin_mei : ''
  sph_ord_num.value=res.toyo_vial_count ? res.toyo_vial_count : ''
  sph_nohin_ymd.value=res.nohin_ymd ? res.nohin_ymd : ''
  sph_nohin_joho_id.value=res.nohinkahi_joho_id ? res.nohinkahi_joho_id :''
  sph_toyo_ymd.value=res.toyo_ymd ? res.toyo_ymd : ''
  sph_toyo_ymd_unknown.value=(res.toyo_ymd_flg === "1") 
  sph_shoho_date.value=res.shoho_ymd ? res.shoho_ymd : ''
  sph_shoho_date_unknown.value=(res.shoho_ymd_flg === "1") 
  sph_toyo_kaisu.value=res.toyo_cnt ? res.toyo_cnt : ''
  sph_toyo_kaisu_unknown.value=(res.toyo_cnt_flg === "1") 
  sph_toyo_ryo.value=res.toyo_amt ? res.toyo_amt : ''
  sph_shoho_days.value=res.shoho_days ? res.shoho_days : ''
  sph_next_toyo_ymd.value=res.next_toyo_ymd ? res.next_toyo_ymd : ''
  sph_next_toyo_ymd_unknown.value=(res.next_toyo_ymd_flg ==="1") 
  sph_nohin_cod.value=formatCode(res.tok_ryk_mei_kj_code) ?? ''
  sph_nohin_nm.value=res.tok_ryk_mei_kj ? res.tok_ryk_mei_kj :''
  sph_mr_contact.value=res.mr_rnrk_zku ? res.mr_rnrk_zku : ''
  sph_biko_1.value=res.biko_1 ? res.biko_1: ''
  sph_biko_2.value=res.biko_2 ? res.biko_2: ''
  sph_biko_3.value=res.biko_3 ? res.biko_3: ''
  sph_biko_4.value=res.biko_4 ? res.biko_4: ''
  sph_biko_5.value=res.biko_5 ? res.biko_5: ''
  console.log("sph_next_toyo_ymd_unknown:",sph_next_toyo_ymd_unknown.value)
  console.log("nohi_joho_id:",sph_nohin_joho_id.value)
  if(sph_nohin_joho_id.value =='' || sph_nohin_joho_id.value === null){
    currentMode.value=registerMode
    sph_toyo_ymd.value=''
    sph_toyo_ymd_unknown.value=false
    sph_shoho_date.value=''
    sph_shoho_date_unknown.value=false
    sph_toyo_ryo.value=''
    sph_shoho_days.value=''
    sph_next_toyo_ymd.value=''
    sph_next_toyo_ymd_unknown.value=false
  }else{
    currentMode.value=viewMode
  }

}

/** 閲覧モード・修正モードを切り替える */
const switchModeViewAndUpdate: () => void = () => {
  if (currentMode.value !== viewMode && currentMode.value !== updateMode) {
    return
  }

  // 閲覧モードから修正モードに切り替え
  if (currentMode.value === viewMode) {
    currentMode.value = updateMode
    // 修正モードの場合、メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示する
    confirmRequired.value = true
    validateMrContact()
  }
  // 修正モードから閲覧モードに切り替え（確認ダイアログを開く）
  // 確認ダイアログでOKが押下された場合は、症例情報を再取得する
  else if (currentMode.value === updateMode) {
    discardUpdateModeConfirmDialog.value = true
  }
}

/** 入力情報検証 */
const formCheck: () => Promise<void> = async () => {
  isSubmitting.value=true
  try{
    const { valid }: { valid: boolean } = await form.value?.validate()

    let hasError=false

    //投与日入力チェックを呼び出す
    onToyoYmdFirstFocusFlg()
    toyoYmdRule()
    if(toyoYmdErrorFlg.value){
      hasError=true
      console.log('toyoYmdErrorFlg:',hasError)
    }
    
    //処方日入力チェックを呼び出す
    onShohoYmdFirstFocusFlg()
    shohoYmdRule()
    console.log('shohoYmdErrorFlg:',shohoYmdErrorFlg.value)
    if(shohoYmdErrorFlg.value){
      hasError=true
      console.log('shohoYmdErrorFlg2:', hasError)
    }

    //次回投与(処方)予定日入力チェックを呼び出す
    onNextToyoYmdFirstFocusFlg()
    nextToyoYmdRule()
    if(nextToyoYmdErrorFlg.value){
      hasError=true
    }

    const isMrContactValid=validateMrContact()
    if(!isMrContactValid){
      hasError=true
    }

    const isDate=validateNextToyoYmd()
    if(!isDate){
      hasError=true
    }
    
    console.log('valid:',valid)
    console.log('hasError:',hasError)
    if (valid && !hasError) {
      registerConfirmDialog.value = true
    }else{
      registerConfirmDialog.value=false
    }
  }finally{
     isSubmitting.value = false;
  }
  
}

//投与(処方)回数の監視
watch(sph_toyo_kaisu,() => {
  if(errorMessageToyoKaisu.value){
    toyoKaisuErrorFlg.value=false
    errorMessageToyoKaisu.value=''
  }
})

//投与日の監視
watchEffect(()=>{
  toyoYmdRule()
})

//処方日の監視
watchEffect(() =>{
  shohoYmdRule()
})

//次回投与(処方)予定日の監視
watchEffect(() =>{
  nextToyoYmdRule()
})
//処方日、次回投与予定日の監視
// watch([sph_shoho_date, sph_shoho_date_unknown, sph_next_toyo_ymd, sph_next_toyo_ymd_unknown], () => {
//   validateNextToyoYmd()
// })


//すべてのチェックボックスの状態を監視
const isMrContactRequired = computed(() => {
  return sph_toyo_ymd_unknown.value ||
         sph_shoho_date_unknown.value ||
         sph_toyo_kaisu_unknown.value ||
         sph_next_toyo_ymd_unknown.value 
})

/** 症例情報更新 */
const UpdateMedicalCase: () => Promise<void> = async () => {

  const param=getDecodedRequestParamete()

  const request: PostRequest = {
    nohinkahi_joho_id:param.nohinkahi_joho_id,   
    knjjh_id:sph_patient_id.value,
    kkk_id:kikaku_id.value,
    toyo_ymd :sph_toyo_ymd.value,
    toyo_ymd_flg :sph_toyo_ymd_unknown.value ? "1" : "0",
    shoho_ymd :sph_shoho_date.value,
    shoho_ymd_flg :sph_shoho_date_unknown.value  ? "1" : "0",
    toyo_cnt :sph_toyo_kaisu.value,
    toyo_cnt_flg :sph_toyo_kaisu_unknown.value  ? "1" : "0",
    toyo_amt :sph_toyo_ryo.value,
    shoho_days :sph_shoho_days.value,
    next_toyo_ymd :sph_next_toyo_ymd.value,
    next_toyo_ymd_flg :sph_next_toyo_ymd_unknown.value  ? "1" : "0",
    mr_rnrk_zku :sph_mr_contact.value,
    biko_1:sph_biko_1.value,
    biko_2 :sph_biko_2.value,
    biko_3 :sph_biko_3.value,
    biko_4 :sph_biko_4.value,
    biko_5 :sph_biko_5.value
  }
  console.log('症例情報更新：',request)
  //症例情報修正APIを呼び出す
  const res:PostResponse= (await apiUpdateSPMedicalCase.post(
    request
  ))as PostResponse

  if (res.nb_err_cod.toString() !== '200'){
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000021.replace('{0}', '更新'))
    }else if(res.nb_err_cod === '404'){
      snackbar!.value.show(messageList.E000021.replace('{0}', '更新'))
    }else if(res.nb_err_cod === '4002'){
      toyoKaisuErrorFlg.value=true
      errorMessageToyoKaisu.value=messageList.E000024.replace('{0}','更新')
    }else if(res.nb_err_cod === '4003'){
      errorMessageNextToyoYmd.value= messageList.E000025
    }
    return
  }

  registerCompleteDialog.value=true
}

/**症例情報登録 */
const SPMedicalCaseInput:()=> Promise<void> = async() =>{
  // await getProjectNames()
  const param=getDecodedRequestParamete()
  // const kikaku_name=kikaku_nm.value
  
  // const matchedKikakuName=kikakuList.value.find(
  //   (item) => item.title === kikaku_name
  // )

  // if (!matchedKikakuName) {
  //   // 企画名に対応するIDが見つからなかった場合の処理
  //   snackbar!.value.show('企画IDが見つかりません')
  //   return
  // }

  // const kikakuId =matchedKikakuName.value

  const request: RegistRequest = {
    nohinkahi_joho_id:param.nohinkahi_joho_id,
    knjjh_id:sph_patient_id.value,
    kkk_id:kikaku_id.value,
    toyo_ymd :sph_toyo_ymd.value,
    toyo_ymd_flg :sph_toyo_ymd_unknown.value ? "1" : "0",
    shoho_ymd :sph_shoho_date.value,
    shoho_ymd_flg :sph_shoho_date_unknown.value  ? "1" : "0",
    toyo_cnt :sph_toyo_kaisu.value,
    toyo_cnt_flg :sph_toyo_kaisu_unknown.value  ? "1" : "0",
    toyo_amt :sph_toyo_ryo.value,
    shoho_days :sph_shoho_days.value,
    next_toyo_ymd :sph_next_toyo_ymd.value,
    next_toyo_ymd_flg :sph_next_toyo_ymd_unknown.value  ? "1" : "0",
    mr_rnrk_zku :sph_mr_contact.value,
    biko_1:sph_biko_1.value,
    biko_2 :sph_biko_2.value,
    biko_3 :sph_biko_3.value,
    biko_4 :sph_biko_4.value,
    biko_5 :sph_biko_5.value
  }
  console.log('症例情報登録：',request)
  //症例情報新規登録APIを呼び出す
  const res:RegistResponse= (await apiRegistSPMedicalCase.post(
    request
  ))as RegistResponse

  if (res.nb_err_cod.toString() !== '200'){
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if(res.nb_err_cod === '400'){
      snackbar!.value.show(messageList.E000021.replace('{0}', '登録'))
    }else if(res.nb_err_cod === '404'){
      snackbar!.value.show(messageList.E000021.replace('{0}', '登録'))
    }else if(res.nb_err_cod === '4002'){
      toyoKaisuErrorFlg.value=true
      errorMessageToyoKaisu.value=messageList.E000024.replace('{0}','登録')
    }else if(res.nb_err_cod === '4003'){
      errorMessageNextToyoYmd.value= messageList.E000025
    }
    return
  }
  registerCompleteDialog.value=true
}

// /** 企画名リスト取得 */
// const getProjectNames: () => Promise<void> = async () => {
//   const param: GetProjectNamesRequest = {}

//   // 企画名リスト取得APIを呼び出す
//   const res: GetProjectNamesResponse = (await getProjectNamesApi.get(
//     param
//   )) as GetProjectNamesResponse

//   // エラーの場合
//   if (res.nb_err_cod !== '200') {
//     // ネットワーク関連エラー
//     snackbar!.value.showIfNetworkError(res.nb_err_cod)
//     if (res.nb_err_cod === '404') {
//       // 取得できない場合、スナックバーを表示する
//       snackbar!.value.show(messageList.E000013)
//     }
//     return
//   } else {
//     kikakuList.value = res.lst_kkk_inf.map((x) => {
//       return { title: x.kkk_nm, value: x.kkk_no }
//     })
//   }
// }

// /**企画名から企画IDを取得する */
// const findKikakuIdByName =(name: string): string  =>{
//   const matched =kikakuList.value.find(item => item.title === name)
//   return matched ? matched.value : ''
// }



//Cookieから値を取得して、デコードする関数
function getDecodedRequestParamete(){
  //Cookieから値を取得
  let paramEncoded: string | undefined = getRequestParameterS()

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

//投与日不明チェックボックスの切り替え
const onToyoYmdUnknownChange =(checked: boolean)=>{
  if(checked){
    sph_toyo_ymd.value=''
    errorMessageToyo.value=''
    toyoYmdErrorFlg.value=false
    toyoYmdFirstFocusFlg.value=false
    validateMrContact()
  }

}

//処方日不明チェックボックスの切り替え
const onShohoDateUnknownChange=(checked: boolean)=>{
  if(checked){
    sph_shoho_date.value=''
    errorMessageShoho.value=''
    errorMessageNextToyoYmd.value=''
    shohoYmdErrorFlg.value=false
    shohoYmdFirstFocusFlg.value=false
    validateMrContact()
  }
}

//投与(処方)回数不明チェックボックスの切り替え
const onToyoKaisuUnknownChange = () => {
  if(sph_toyo_kaisu_unknown.value){
    sph_toyo_kaisu.value='';
    touchedToyoKaisu.value=false;
  }else{
    touchedToyoKaisu.value=false;
  }
  toyoKaisuFieldRef.value?.validate?.();
  validateMrContact();
}

//次回投与(処方)予定日不明チェックボックスの切り替え
const onNextToyoYmdUnknownChange=(checked: boolean)=>{
  if(checked){
    sph_next_toyo_ymd.value=''
    errorMessageNextToyoYmd.value=''
    nextToyoYmdErrorFlg.value=false    
    nextToyoYmdFirstFocusFlg.value=false
    validateMrContact()
  }
  validateNextToyoYmd()
}

//投与回数バリデーション関数
// const validateToyoKaisu = () => {
//   if(sph_toyo_kaisu_unknown.value){
//     errorMessageToyoKaisu.value = ''
//     sph_toyo_kaisu.value=''
//     return true
//   }
  
//   if(!sph_toyo_kaisu.value){
//     if(touchedToyoKaisu.value){
//       errorMessageToyoKaisu.value = messageList.E000001.replace('{0}', '投与(処方)回数')
//       return false
//     }else{
//       errorMessageToyoKaisu.value=''
//       return false
//     }
//   }

//   errorMessageToyoKaisu.value=''
//   return true
// }

// const onToyoKaisuBlur = () => {
//   touchedToyoKaisu.value=true
//   validateToyoKaisu()
// }

//MRへの連絡バリデーション関数
const validateMrContact = () => {
  if (isMrContactRequired.value) {
    if (!sph_mr_contact.value || sph_mr_contact.value.trim() === '') {
      errorMessageMrContact.value = '不明理由を入力してください'
      return false
    }
  }
  errorMessageMrContact.value = ''
  return true
}

function parseDateString(dateStr: string): Date | null {
  if (!dateStr) return null

  if (/^\d{8}$/.test(dateStr)) {
    const formatted = `${dateStr.slice(0,4)}-${dateStr.slice(4,6)}-${dateStr.slice(6,8)}`
    const d = new Date(formatted)
    return isNaN(d.getTime()) ? null : d
  }

  if (/^\d{4}\/\d{2}\/\d{2}$/.test(dateStr)) {
    const formatted = dateStr.replace(/\//g, '-')
    const d = new Date(formatted)
    return isNaN(d.getTime()) ? null : d
  }

  const d = new Date(dateStr)
  return isNaN(d.getTime()) ? null : d
}

// バリデーション関数(次回投与予定日が処方日より以前の日付)
const validateNextToyoYmd = () => {
    nextToyoYmdFirstFocusFlg.value = true
  // 処方日と次回投与(処方)予定日の不明チェックが両方ともOFFのときだけ比較
  if (!sph_shoho_date_unknown.value && !sph_next_toyo_ymd_unknown.value) {
    if (sph_shoho_date.value && sph_next_toyo_ymd.value) {
      //日付比較を行うために日付の形式を変換
      const shohoDate = parseDateString(sph_shoho_date.value)
      const nextDate = parseDateString(sph_next_toyo_ymd.value)

      // 日付のパースに失敗していたらエラークリア
      if (!shohoDate || !nextDate) {
        errorMessageNextToyoYmd.value = ''
        return true
      }

      if (nextDate < shohoDate) {
        errorMessageNextToyoYmd.value = messageList.E000025
        nextToyoYmdErrorFlg.value=true
        console.log(errorMessageNextToyoYmd.value)
        return false
      }else{
        errorMessageNextToyoYmd.value=''
        nextToyoYmdErrorFlg.value=false
        return true
      }
    }
  }
  return true
}

//日付の形式を変更する(yyyymmdd→yyyy/m/d)
const formatDate=(yyyymmdd:string) =>{
  if(!yyyymmdd || yyyymmdd.length!==8) return yyyymmdd
  const year=yyyymmdd.slice(0,4)
  const month=yyyymmdd.slice(4,6)
  const day=yyyymmdd.slice(6,8)
  return `${year}/${month}/${day}`
}

//4桁-3桁に変換する関数
function formatCode(input: string): string{
  if(input.length !==7){
    return input
  }
  return input.slice(0,4) + '-' + input.slice(4,7)
}

//破棄確認ダイアログOKボタン押下時の処理
const onDiscardConfirmOk = async () =>{
  discardConfirmDialog.value=false
  // 閲覧モードの場合、メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示しない
  confirmRequired.value = false

  //症例情報を再取得して閲覧モードに戻す
  await getSPMedicalCaseInit()

  //フォームのバリデーション状態をリセット
  form.value?.resetValidation()
  //エラーメッセージをクリア
  errorMessageMrContact.value = ''
  errorMessageToyo.value = ''
  errorMessageShoho.value = ''
  errorMessageNextToyoYmd.value = ''
}

//登録・更新ボタン押下時の処理
const onConfirmOk = async() =>{
  registerConfirmDialog.value=false
  //登録時はSPMedicalCaseInputを呼び出す
  if(currentMode.value === registerMode){
    SPMedicalCaseInput()
  //更新時はUpdateMedicalCaseを呼び出す
  }else if ( currentMode.value === updateMode){
    UpdateMedicalCase()
  }
}

//登録更新完了ダイアログOK押下時
const onOkClick = () =>{
  registerCompleteDialog.value=false;
  console.log('currentMode:',currentMode.value)
  if(currentMode.value=== registerMode){
    toStatusList()
  }else{
    getSPMedicalCaseInit();
  }
}


//一覧ボタン押下時の処理
const onClickListBtn:() => void =() =>{
  //モードが修正モード、登録モードの時は破棄確認ダイアログを表示させる
  if(currentMode.value === updateMode || currentMode.value === registerMode){    
    moveListDialog.value=true
    discardUpdateModeConfirmDialog.value=true
  }
  //閲覧モードの時はtoStatusListを呼び出す
  else{
    toStatusList()
  }
}

//状況一覧画面へ遷移する際の初期化処理
const toStatusList: () => void = () => {
  
  sph_patient_id.value = ''
  sph_iryokikan_nm.value = ''
  sph_sinryoka_nm.value=''
  sph_doctor_nm.value = ''
  sph_medicine_nm.value = ''
  sph_ord_num.value = ''
  sph_nohin_ymd.value=''
  sph_toyo_ymd.value=''
  sph_toyo_ymd_unknown.value=false
  sph_shoho_date.value = ''
  sph_shoho_date_unknown.value = false
  sph_toyo_kaisu.value = ''
  sph_toyo_kaisu_unknown.value = false
  sph_toyo_ryo.value=''
  sph_shoho_days.value=''
  sph_next_toyo_ymd.value = ''
  sph_next_toyo_ymd_unknown.value = false
  sph_nohin_nm.value = ''
  sph_mr_contact.value = ''
  sph_biko_1.value = ''
  sph_biko_2.value = ''
  sph_biko_3.value = ''
  sph_biko_4.value = ''
  sph_biko_5.value = ''

  form.value?.resetValidation()
  router.push({ name: SPSaleAchiveList })
}
</script>
<style>
.v-checkbox * {
  /* テキストボックスの高さ */
  padding: 0px !important;
}

/** 非活性時文字を黒くする。 */
.override_disabled .v-field.v-field--disabled {
  opacity: 1 !important;
  background-color: #f6f6f6 !important;
}

.no-wrap-text {
  white-space: nowrap;
}

.narrow-text-field {
  max-width: 450px;  
  width: 100%;
}

.checkbox-left-shift {
 margin-left: 0 !important;
  padding-left: 0 !important;
}

@media (min-width: 600px) and (max-width: 959px) {
  .narrow-text-field {
    max-width: 320px !important;
    width: 90% !important;
  }
  .checkbox-left-shift {
    margin-left: -10px !important;
  }
}

@media (min-width: 700px) and (max-width: 800px) {
  /* 必須印の列の幅やマージンを調整 */
  .required-mark {
    margin-right: -10px; 
    width: auto;       
  }

  /* 入力欄の左マージンやパディングを調整 */
  .input-field {
    margin-left: 0;  
    padding-left: 0;
  }

  .header-item{
    margin-top: 100px !important; 
  }
}

@media (max-width: 600px) {
  .dialog-text {
    font-size: 0.85rem;
  }
}



</style>
