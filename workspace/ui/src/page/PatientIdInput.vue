<template>
  <!-- ヘッダ部分 -->
  <Header :menu-view-fg="true" :isMSUser="false" :sub-title="currentMode === registerMode
    ? '患者ID情報登録'
    : currentMode === viewMode
      ? '患者ID情報閲覧'
      : '患者ID情報修正'
    " :kikaku-name="kikaku_nm" />

  <!-- 検索結果 -->
  <v-container style="font-size: large" :key="currentMode" :class="currentMode === viewMode ? 'bg-grey-lighten-2' : ''">
    <v-row>
      <v-col>
        <v-card>
          <v-container>
            <v-form ref="form" tabindex="1">
              <v-row>
                <v-col>
                  <v-row v-if="
                    currentMode === viewMode || currentMode === updateMode
                  ">
                    <v-spacer />
                    <v-spacer />
                    <v-col v-if="
                      currentMode === viewMode || currentMode === updateMode
                    " 
                    tabindex="2"
                    cols="auto" class="pb-0 mb-4" style="text-decoration: underline; font-size: x-large" @click="
                        ; (moveListDialog = false), switchModeViewAndUpdate()
                      "
                      @keydown.enter="
                        (moveListDialog = false), switchModeViewAndUpdate()
                      "
                      >{{
                        currentMode === viewMode
                          ? '閲覧モード'
                          : currentMode === updateMode
                            ? '編集モード'
                            : ''
                      }}</v-col>
                  </v-row>
                  <v-dialog v-model="discardUpdateModeConfirmDialog" class="d-flex align-start">
                    <v-card class="my-2">
                      <v-container>
                        <v-row>
                          <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                            入力内容が保存されていません。<br />
                            内容を破棄して本画面を閉じてよろしいですか？<br />
                          </v-col>
                        </v-row>
                        <v-row class="d-flex justify-center">
                          <v-col cols="auto"><v-btn class="text-black nouki_btn_outlined" variant="outlined"
                              @click="onDiscardUpdateModeCancel">キャンセル</v-btn></v-col>
                          <v-col cols="auto" class="d-flex justify-end"><c-btn class="nouki_btn" text="OK"
                              :readonly="false" @click="onOkClick" />
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color:
                        currentMode === registerMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="患者ID" v-model="patientId" class="display_condition_select mr-6 w-100"
                          :rules="isInputEnabled(PatientIdInputKomokuId.KNJJH_ID)
                            ? (!repeatPatientIDCheck ? [requireRule('患者ID'), patientIdRule] : [repeatPatientIDCheckMessage])
                            : []
                            " :disabled="currentMode !== registerMode ||
                              !isInputEnabled(PatientIdInputKomokuId.KNJJH_ID)
                              " maxlength="20" @input=";(repeatPatientIDCheck = false), onInputfilterKnjjhId(patientId)" 
                              :tabindex="currentMode !== viewMode ? 3 : -1"
                          @blur="onInputfilterKnjjhId(patientId)" 
                          inputmode="numeric"      
                              />
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <v-row>
                        <v-col cols="auto" >
                          <v-label class="display_condition_select mr-6 w-100" style="position: relative; top: 8px; font-size: 18px;">
                            接種済ワクチン有無：
                          </v-label>
                        </v-col>
                        <v-col>
                          <div class="override_disabled">
                            <c-radio-group v-model="knj_sesshuzumi_wakuchin_umu"
                              class="display_condition_select mr-6 w-100" :buttons="[
                                { label: '有', value: '1' },
                                { label: '無', value: '0' },
                              ]" :rules="isInputEnabled(
                                PatientIdInputKomokuId.SESSHUZUMI_WAKUCHIN_UMU
                              )
                                ? shouldValidate
                                  ? [requireRule('接種済ワクチン有無')]
                                  : []
                                : []
                                " :disabled="!isInputEnabled(
                                  PatientIdInputKomokuId.SESSHUZUMI_WAKUCHIN_UMU
                                ) || currentMode === viewMode
                                  " :inline="true" 
                                  :tabindex="currentMode !== viewMode ? 16 : -1"/>
                          </div>
                        </v-col>
                      </v-row>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="医療機関名" :model-value="knj_medical_nm"
                          class="display_condition_select mr-6 w-100" :append-inner-icon="mdiMagnify" :rules="isInputEnabled(
                            PatientIdInputKomokuId.KNJJH_IRYOKIKAN_MEI
                          )
                            ? [requireRule('医療機関名')]
                            : []
                            " :disabled="currentMode === viewMode ||
                              !isInputEnabled(
                                PatientIdInputKomokuId.KNJJH_IRYOKIKAN_MEI
                              )
                              " @click="openMedicalDialog" 
                              :tabindex="currentMode !== viewMode ? 4 : -1"    
                              />
                      </div>
                    </v-col>
                    <SearchMedicalDCFDialog v-model:dialogShowProp="medicalDcfSearchDialogFlag"
                      @selectResult="setSearchResult">
                    </SearchMedicalDCFDialog>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="接種済ワクチン" v-model="knj_sesshuzumi_wakuchin_mei"
                          class="display_condition_select mr-6 w-100" maxlength="100" :rules="isInputEnabled(
                            PatientIdInputKomokuId.SESSHUZUMI_WAKUCHIN_MEI
                          )
                            ? [requireRule('接種済ワクチン')]
                            : []
                            " :disabled="currentMode === viewMode ||
                              !isInputEnabled(
                                PatientIdInputKomokuId.SESSHUZUMI_WAKUCHIN_MEI
                              )
                              " 
                              :tabindex="currentMode !== viewMode ? 17 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="医療機関DCFコード" :model-value="knj_medical_dcf"
                          class="display_condition_select mr-6 w-100" maxlength="9" :disabled="true" />
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <v-row>
                        <v-col cols="auto" >
                          <v-label class="display_condition_select mr-6 w-100" style="position: relative; top: 8px; font-size: 18px;">
                            治療歴有無：　　　　
                          </v-label>
                        </v-col>
                        <v-col>
                          <div class="override_disabled">
                            <c-radio-group v-model="knj_therapy_fg"
                              class="display_condition_select mr-6 w-100" :buttons="[
                                { label: '有', value: '1' },
                                { label: '無', value: '0' },
                              ]" :rules="isInputEnabled(
                                PatientIdInputKomokuId.CHIRYOREKI_UMU
                              )
                                ? shouldValidate
                                  ? [requireRule('治療歴有無')]
                                  : []
                                : []
                                " :disabled="currentMode === viewMode ||
                                  !isInputEnabled(
                                    PatientIdInputKomokuId.CHIRYOREKI_UMU
                                  )
                                  " :inline="true" 
                                  :tabindex="currentMode !== viewMode ? 18 : -1"/>
                          </div>
                        </v-col>
                      </v-row>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="診療科名" v-model="knj_sinryoka_nm" class="display_condition_select mr-6 w-100"
                          maxlength="40" :rules="isInputEnabled(PatientIdInputKomokuId.SHINRYOKA_MEI)
                            ? [requireRule('診療科名')]
                            : []
                            " :disabled="currentMode === viewMode ||
                              !isInputEnabled(
                                PatientIdInputKomokuId.SHINRYOKA_MEI
                              )
                              " 
                              :tabindex="currentMode !== viewMode ? 5 : -1"    />
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="治療歴" v-model="knj_therapy" :rules="isInputEnabled(
                          PatientIdInputKomokuId.CHIRYOREKI_MEI
                        )
                          ? [requireRule('治療歴')]
                          : []
                          " class="display_condition_select mr-6 w-100" maxlength="100" :disabled="currentMode === viewMode ||
                            !isInputEnabled(
                              PatientIdInputKomokuId.CHIRYOREKI_MEI
                            )
                            " 
                            :tabindex="currentMode !== viewMode ? 19 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="医師名" v-model="knj_dr" class="display_condition_select mr-6 w-100"
                          maxlength="40" :rules="isInputEnabled(PatientIdInputKomokuId.ISHI_MEI)
                            ? [requireRule('医師名')]
                            : []
                            " :disabled="!isInputEnabled(PatientIdInputKomokuId.ISHI_MEI) ||
                              currentMode === viewMode
                              " 
                              :tabindex="currentMode !== viewMode ? 6 : -1"/>
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="datepicker-wrapper">
                        <label v-if="knj_toyo_st_date" class="datepicker-label">投与(処方)開始予定日
                        </label>
                        <CVueDatePicker v-model:date="knj_toyo_st_date" placeholder="投与(処方)開始予定日"
                          :class="dateErrorFlg[1] ? 'datepicker_error' : ''" class="display_condition_select mr-6 w-100"
                          @focusout="onDateFirstFocus(1)" maxlength="10" :disabled="!isInputEnabled(
                            PatientIdInputKomokuId.TOYO_SHOHO_START_YMD
                          ) || currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 20 : -1"/>
                        <p v-if="dateErrorFlg[1]" class="error_message">
                          {{ dateErrorMessage[1] }}
                        </p>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="院内識別番号"  v-model="knj_medical_no" @input="
                          knj_medical_no = knj_medical_no.replace(
                            /[^A-Za-z0-9]/g,
                            ''
                          )
                          " class="display_condition_select mr-6 w-100" maxlength="20" :disabled="!isInputEnabled(
                            PatientIdInputKomokuId.PT_ID_FOR_HCO
                          ) || currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 7 : -1"
                            inputmode="numeric"
                            />
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="投与(処方)数" v-model="knj_toyo_num" @input="
                          knj_toyo_num = knj_toyo_num.replace(/[^0-9]/g, '');
                          toyoNumberCheck()
                          " class="display_condition_select mr-6 w-100" :rules="isInputEnabled(PatientIdInputKomokuId.TOYO_SHOHO_SU)
                            ? [requireRule('投与(処方)数'),positiveIntegerRule]
                            : []
                            " :disabled="!isInputEnabled(
                              PatientIdInputKomokuId.PT_ID_FOR_HCO
                            ) || currentMode === viewMode
                              " maxlength="8" 
                              :tabindex="currentMode !== viewMode ? 21 : -1"
                              inputmode="numeric"
                              />
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="患者イニシャル" v-model="knj_initial" @input="
                          knj_initial = knj_initial.replace(/[^A-Za-z.]/g, '')
                          " class="display_condition_select mr-6 w-100" maxlength="6" :disabled="currentMode === viewMode ||
                            !isInputEnabled(
                              PatientIdInputKomokuId.KNJJH_INITIAL
                            )
                            " 
                            :tabindex="currentMode !== viewMode ? 8 : -1"
                            inputmode="numeric"
                            />
                      </div>
                    </v-col>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="投与(処方)量" v-model="knj_toyo_amount_days" @input="
                          knj_toyo_amount_days = knj_toyo_amount_days.replace(
                            /[^0-9]/g,
                            ''
                          );
                          toyoAmtCheck()
                          " class="display_condition_select mr-6 w-100" :rules="isInputEnabled(
                            PatientIdInputKomokuId.TOYO_SHOHO_RYO
                          )
                            ? [requireRule('投与(処方)量'),positiveIntegerRule]
                            : []
                            " :disabled="!isInputEnabled(
                              PatientIdInputKomokuId.TOYO_SHOHO_RYO
                            ) || currentMode === viewMode
                              " maxlength="8" 
                              :tabindex="currentMode !== viewMode ? 22 : -1"
                              inputmode="numeric"
                              />
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-select title="性別" class="display_condition_select mr-6 w-100" :items="gender_options"
                          :no-data-text="''" v-model="gender_options_def" :rules="isInputEnabled(PatientIdInputKomokuId.KNJJH_SEX)
                            ? [requireRule('性別')]
                            : []
                            " :disabled="!isInputEnabled(PatientIdInputKomokuId.KNJJH_SEX) ||
                              currentMode === viewMode
                              " 
                              :tabindex="currentMode !== viewMode ? 9 : -1"/>
                      </div>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="備考1" v-model="knj_biko_1" class="display_condition_select mr-6 w-100"
                          :deleteLineBreakFlag="false" maxlength="256" :disabled="currentMode === viewMode ||
                            !isInputEnabled(PatientIdInputKomokuId.BIKO_1)
                            " 
                            :tabindex="currentMode !== viewMode ? 23 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="datepicker-wrapper">
                        <label v-if="knj_knj_birth" class="datepicker-label">生年月日
                        </label>
                        <CVueDatePicker v-model:date="knj_knj_birth" class="display_condition_select mr-6 w-100"
                          :class="dateErrorFlg[0] ? 'datepicker_error' : ''" placeholder="生年月日" maxlength="10"
                          @focusout="onDateFirstFocus(0)" :ref="knj_knj_birth" :disabled="!isInputEnabled(
                            PatientIdInputKomokuId.KNJJH_BIRTHDAY
                          ) || currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 10 : -1"/>
                        <p v-if="dateErrorFlg[0]" class="error_message">
                          {{ dateErrorMessage[0] }}
                        </p>
                      </div>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="備考2" v-model="knj_biko_2" class="display_condition_select mr-6 w-100"
                          :deleteLineBreakFlag="false" maxlength="256" :disabled="!isInputEnabled(PatientIdInputKomokuId.BIKO_2) ||
                            currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 24 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="体重" v-model="knj_knj_weight" @input="onWeightInput"
                          class="display_condition_select mr-6 w-100" maxlength="5" :rules="isInputEnabled(PatientIdInputKomokuId.KNJJH_WEIGHT)
                            ? [requireRule('体重'),weightRule]
                            : []
                            " :disabled="!isInputEnabled(
                              PatientIdInputKomokuId.KNJJH_WEIGHT
                            ) || currentMode === viewMode
                              " 
                              :tabindex="currentMode !== viewMode ? 11 : -1"
                              inputmode="numeric"
                              />
                      </div>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="備考3" v-model="knj_biko_3" class="display_condition_select mr-6 w-100"
                          :deleteLineBreakFlag="false" maxlength="256" :disabled="!isInputEnabled(PatientIdInputKomokuId.BIKO_3) ||
                            currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 25 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <v-row>
                        <v-col cols="auto" >
                          <v-label class="display_condition_select mr-6 w-100" style="position: relative; top: 8px; font-size: 18px;">
                            検査名①有無：
                          </v-label>
                        </v-col>
                        <v-col>
                          <div class="override_disabled">
                            <c-radio-group v-model="knj_inspection_1_fg" :buttons="[
                              { label: '有', value: '1' },
                              { label: '無', value: '0' },
                            ]" :rules="isInputEnabled(PatientIdInputKomokuId.KENSA_1_UMU)
                              ? shouldValidate
                                ? [requireRule('検査名①有無')]
                                : []
                              : []
                              " :disabled="!isInputEnabled(
                                PatientIdInputKomokuId.KENSA_1_UMU
                              ) || currentMode === viewMode
                                " :inline="true" 
                                :tabindex="currentMode !== viewMode ? 12 : -1"/>
                          </div>
                        </v-col>
                      </v-row>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="備考4" v-model="knj_biko_4" class="display_condition_select mr-6 w-100"
                          :deleteLineBreakFlag="false" maxlength="256" :disabled="!isInputEnabled(PatientIdInputKomokuId.BIKO_4) ||
                            currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 26 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="検査名①" v-model="knj_inspection_1"
                          class="display_condition_select mr-6 w-100" :rules="isInputEnabled(PatientIdInputKomokuId.KENSA_1_MEI)
                            ? [requireRule('検査名①')]
                            : []
                            " :disabled="!isInputEnabled(
                              PatientIdInputKomokuId.KENSA_1_MEI
                            ) || currentMode === viewMode
                              " 
                              :tabindex="currentMode !== viewMode ? 13 : -1"
                              maxlength="100"/>
                      </div>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="備考5" v-model="knj_biko_5" class="display_condition_select mr-6 w-100"
                          :deleteLineBreakFlag="false" maxlength="256" :disabled="!isInputEnabled(PatientIdInputKomokuId.BIKO_5) ||
                            currentMode === viewMode
                            " 
                            :tabindex="currentMode !== viewMode ? 27 : -1"/>
                      </div>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <v-row>
                        <v-col cols="auto" >
                          <v-label class="display_condition_select mr-6 w-100" style="position: relative; top: 8px; font-size: 18px">
                            検査名②有無：
                          </v-label>
                        </v-col>
                        <v-col>
                          <div class="override_disabled">
                            <c-radio-group v-model="knj_inspection_2_fg"
                              class="display_condition_select mr-6 w-100" :buttons="[
                                { label: '有', value: '1' },
                                { label: '無', value: '0' },
                              ]" :rules="isInputEnabled(PatientIdInputKomokuId.KENSA_2_UMU)
                                ? shouldValidate
                                  ? [requireRule('検査名②有無')]
                                  : []
                                : []
                                " :disabled="!isInputEnabled(
                                  PatientIdInputKomokuId.KENSA_2_UMU
                                ) || currentMode === viewMode
                                  " :inline="true" 
                                  :tabindex="currentMode !== viewMode ? 14 : -1"/>
                          </div>
                        </v-col>
                      </v-row>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" :style="{
                      color: currentMode !== viewMode ? 'red' : 'transparent',
                    }" class="required-mark">＊</v-col>
                    <v-col>
                      <div class="override_disabled">
                        <c-text-field title="検査名②" v-model="knj_inspection_2"
                          class="display_condition_select mr-6 w-100" :rules="isInputEnabled(PatientIdInputKomokuId.KENSA_2_MEI)
                            ? [requireRule('検査名②')]
                            : []
                            " :disabled="!isInputEnabled(
                              PatientIdInputKomokuId.KENSA_2_MEI
                            ) || currentMode === viewMode
                              " 
                              :tabindex="currentMode !== viewMode ? 15 : -1"
                              maxlength="100"/>
                      </div>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden">＊</v-col>
                    <v-col />
                  </v-row>
                </v-col>
              </v-row>
              <v-row>
                <!-- <v-col cols="full" /> -->
                <v-col cols="auto" class="d-flex flex-row justify-start"><c-btn class="text-black nouki_btn_outlined"
                    text="一覧" @click="backToList()" tabindex="30"/></v-col>
                <v-col cols="auto" class="d-flex flex-grow-1" />
                <v-col v-if="
                  currentMode === registerMode || currentMode === updateMode
                " cols="auto" class="d-flex justify-end"><c-btn class="nouki_btn" :text="currentMode === registerMode
                  ? '登録'
                  : currentMode === updateMode
                    ? '更新'
                    : ''
                  " prependIcon="" color="" :readonly="currentMode === viewMode" @click="formCheck()" tabindex="28"/></v-col>
                <v-col cols="auto" class="d-flex justify-end" v-if="currentMode === viewMode"><c-btn class="nouki_btn"
                    text="削除" prependIcon="" color="" @click="registerConfirmDialog = true" tabindex="29"/></v-col>
                <v-dialog v-model="registerConfirmDialog" class="d-flex align-start">
                  <v-card class="my-2">
                    <v-container>
                      <v-row v-if="currentMode === registerMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          入力した内容で登録します。<br />
                          よろしいですか？<br />
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === updateMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          入力した内容で更新します。<br />
                          よろしいですか。<br />
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === viewMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          本当に削除してもよろしいですか？
                        </v-col>
                      </v-row>
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto"><v-btn class="text-black nouki_btn_outlined" variant="outlined"
                            @click="registerConfirmDialog = false">キャンセル</v-btn></v-col>
                        <v-col cols="auto" class="d-flex justify-end"><c-btn class="nouki_btn" text="OK" prependIcon=""
                            color="" :disabled="false" @click="
                              ; (registerConfirmDialog = false),
                              currentMode === registerMode
                                ? patientRegist()
                                : currentMode === updateMode
                                  ? patientUpdate()
                                  : patientDelete()
                              " /></v-col>
                      </v-row>
                    </v-container>
                  </v-card>
                </v-dialog>
                <v-dialog v-model="registerCompleteDialog" class="d-flex align-start">
                  <v-card class="my-2">
                    <v-container>
                      <v-row v-if="currentMode === registerMode">
                        <v-col class="d-flex justify-center" style="line-height: 1.6">
                          登録が完了しました。
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === updateMode">
                        <v-col class="d-flex justify-center" style="line-height: 1.6">
                          更新が完了しました。
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === viewMode">
                        <v-col class="d-flex justify-center" style="line-height: 1.6">
                          削除が完了しました。
                        </v-col>
                      </v-row>
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" class="d-flex justify-end">
                          <c-btn class="nouki_btn" text="OK" @click="onOkClickForFinish" />
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card>
                </v-dialog>
              </v-row>
            </v-form>
          </v-container>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { Ref, ref, onMounted, inject, nextTick, watchEffect,onUnmounted } from 'vue'
import { mdiMagnify } from '@mdi/js'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import CRadioGroup from '@/components/control/CRadioGroup.vue'
import { SelectsBase } from '@/types/selects'
import SearchMedicalDCFDialog from '@/components/view/SearchMedicalDCFDialog.vue'

import Header from '@/components/view/SPHeader.vue'
import router from '@/router'
import { jwtDecode } from 'jwt-decode'

import {
  errorSnackbarKey,
  patientRegistKey,
  patientDeleteKey,
  getProjectNamesKey,
  updatePatientKey,
  getPatientIdDetailKey,
  getInputControlKey,
  getSexKey
} from '@/util/keys'
import { GetRequest, GetResponse } from '@/types/getPatientIdDetail'
import {
  InputControlInfo,
  GetRequest as GetInputControlRequest,
  GetResponse as GetInputControlResponse,
} from '@/types/getInputControl'
import {
  GetRequest as GetProjectNameRequest,
  GetResponse as GetProjectNameResponse,
} from '@/types/getProjectNames'
import {
  PostRequest as UpdateRequest,
  PostResponse as UpdateResponse,
} from '@/types/updatePatient'
import {
  PostRequest as RegistRequest,
  PostResponse as RegistResponse,
} from '@/types/registPatient'
import {
  PostRequest as DeleteRequest,
  PostResponse as DeleteResponse,
} from '@/types/deletePatient'
import { MedicalInfo } from '@/types/getMedicalDcfSearch'

import {
  GetRequest as GetSexRequest,
  GetResponse as GetSexResponse
} from '@/types/getSex'
import messageList from '@/util/message.json'
import {
  registerMode,
  viewMode,
  updateMode,
  PatientIdInputKomokuId,
  confirmRequired
} from '@/util/constant'

import { PatientIdList } from '@/router/names'

import { GetPatientIdDetailImpl } from '@/api/impl/getPatientIdDetail'
import { UpdatePatientImpl } from '@/api/impl/updatePatient'
import { PatientRegistImpl } from '@/api/impl/registPatient'
import { PatientDeleteImpl } from '@/api/impl/deletePatient'
import { GetProjectNamesImpl } from '@/api/impl/getProjectNames'
import { GetInputControlImpl } from '@/api/impl/getInputControl'
import { GetSexImpl } from '@/api/impl/getSex'
import {
  getRequestParameterR,
  getRequestParameterS,
  getAuth,
} from '@/util/cookies'
import type { AuthPayload } from '@/api/impl/stub/authToken'
import { PatientIdInput } from '@/router/paths'
import { watch } from 'vue'
import { da } from 'vuetify/locale'

// API
/** 患者情報取得 */
const apiGetPatientSearch = inject(
  getPatientIdDetailKey
) as GetPatientIdDetailImpl
/** 入力可否制御取得 */
const getInputControlApi = inject(getInputControlKey) as GetInputControlImpl

const apiGetProjectNames = inject(getProjectNamesKey) as GetProjectNamesImpl

/** 患者情報更新 */
const apiPatientUpdate = inject(updatePatientKey) as UpdatePatientImpl

/** 患者情報登録 */
const apiPatientRegist = inject(patientRegistKey) as PatientRegistImpl

/** 患者情報削除 */
const apiPatientDelete = inject(patientDeleteKey) as PatientDeleteImpl

const apiGetSex = inject(getSexKey) as GetSexImpl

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

const switchModeViewAndUpdateFlag: Ref<boolean> = ref(false)

/** 修正→閲覧モード遷移確認ダイアログ開閉フラグ。（修正→一覧画面遷移時も使用） */
const discardUpdateModeConfirmDialog: Ref<boolean> = ref(false)

/** 修正→一覧画面遷移フラグ */
const moveListDialog: Ref<boolean> = ref(false)

/** 処方元検索ダイアログ開閉フラグ */
const medicalDcfSearchDialogFlag: Ref<boolean> = ref(false)

/** 患者ID */
const patientId: Ref<string> = ref('')

/** 企画ID */
const kikakuId: Ref<string> = ref('')

/** 医療機関DCF */
const knj_medical_dcf: Ref<string> = ref('')

/** 医療機関名 */
const knj_medical_nm: Ref<string> = ref('')

/** 院内識別番号 */
const knj_medical_no: Ref<string> = ref('')

/** 患者イニシャル */
const knj_initial: Ref<string> = ref('')

/** 医師DCF */
const knj_doc_dcf: Ref<string> = ref('')

/** 医師名 */
const knj_dr: Ref<string> = ref('')

/** 患者識別番号 */
const knj_knj_no: Ref<string> = ref('')

/** 患者体重 */
const knj_knj_weight: Ref<string> = ref('')

/** 患者生年月日 */
const knj_knj_birth: Ref<string> = ref('')

/** 診療科名 */
const knj_sinryoka_nm: Ref<string> = ref('')

/** 検査名①*/
const knj_inspection_1: Ref<string> = ref('')

/** 検査名①有無 */
const knj_inspection_1_fg: Ref<string> = ref('')

/** 検査名②*/
const knj_inspection_2: Ref<string> = ref('')

/** 検査名②有無 */
const knj_inspection_2_fg: Ref<string> = ref('')

/** 治療歴*/
const knj_therapy: Ref<string> = ref('')

/** 治療歴有無 */
const knj_therapy_fg: Ref<string> = ref('')

/** 投与(処方)開始予定日 */
const knj_toyo_st_date: Ref<string> = ref('')

/** 投与(処方)数 */
const knj_toyo_num: Ref<string> = ref('')

/** 投与(処方)量/回or日 */
const knj_toyo_amount_days: Ref<string> = ref('')

/** 接種済みワクチン */
const knj_sesshuzumi_wakuchin_mei: Ref<string> = ref('')

/** 接種済みワクチン有無 */
const knj_sesshuzumi_wakuchin_umu: Ref<string> = ref('')

/** 備考1 */
const knj_biko_1: Ref<string> = ref('')

/** 備考2 */
const knj_biko_2: Ref<string> = ref('')

/** 備考3 */
const knj_biko_3: Ref<string> = ref('')

/** 備考4 */
const knj_biko_4: Ref<string> = ref('')

/** 備考5 */
const knj_biko_5: Ref<string> = ref('')

/** 性別リスト */
const gender_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])

/** 選択された性別 */
const gender_options_def: Ref<string> = ref<string>('')

const kikaku_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([])

// /** EPLフラグ */
// const isEpl: Ref<boolean> = ref(false)
/** 企画名 */
const kikaku_nm = ref('')
/** 入力制御リスト */
const inputControlList: Ref<Array<InputControlInfo>> = ref<
  Array<InputControlInfo>
>([])

// const loading = ref(false)
const shouldValidate: Ref<boolean> = ref(false)
/** 初期表示時 */
onMounted(async (): Promise<void> => {
  // 企画名を取得
  // const { kikaku_nm: decodedKikakuNm } = decodeRequestParameter()
  // kikaku_nm.value = decodedKikakuNm
  //'213131'はEPL企画
  //  kikakuId.value=getProjectIds()[0] || '';

  //   // const { kikaku_id: decodedKikakuId } = decodeRequestParameter()
  //   // kikakuId.value = decodedKikakuId
  //   isEpl.value = kikakuId.value === '213131'
  //   kikaku_nm.value = isEpl.value ? 'EPL企画' : 'MS企画'
  currentMode.value = Number(getRequestParameterS())
  // 入力可否制御取得APIを呼び出す
  await getInputControl()
  await getSexList()
  await getProjectNameList()
  if (kikaku_options.value.length > 0 && getProjectIds().length > 0) {
    const kikakuItem = kikaku_options.value.find(
      (entry) => entry.value === getProjectIds()[0]
    )
    kikaku_nm.value = String(kikakuItem?.title).slice(0, 80)
  }
  else {
    snackbar!.value.show(messageList.E000039)
    kikaku_nm.value = ''
  }
  if (currentMode.value !== registerMode) {
    await getPatientSearch()
  }
  if(currentMode.value !== viewMode){
    confirmRequired.value = true
  }
})
onUnmounted(() => {
  confirmRequired.value = false 
})
// JWTからプロジェクトIDを取得
function getProjectIds(): string[] {
  const token = getAuth()
  if (!token) return []
  const decoded = (jwtDecode as any)(token) as AuthPayload
  console.log('decoded.projectId= ', String(decoded.projectId).split(','))
  return decoded.projectId ? String(decoded.projectId).split(',') : []
}
const onOkClick = async () => {
  console.log('OK clicked')
  discardUpdateModeConfirmDialog.value = false
  if (moveListDialog.value) {
    console.log('toPatientList')
    await toPatientList()
  } else {
    console.log('getPatientSearch')
    await getPatientSearch()
    confirmRequired.value = false
    if (kikaku_nm.value === '') {
      snackbar!.value.show(messageList.E000039)
    }
  }
  switchModeViewAndUpdateFlag.value = false
  console.log('Completed')
}
const onOkClickForFinish = async () => {
  registerCompleteDialog.value = false
  await toPatientList()
}

/** 必須項目チェック */
const requireRule = (fieldName: string) => {
  return (value: string) => {
    return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/**体重入力チェック */
const weightRule =(value: string) =>{
  const num =parseFloat(value)
  if(num < 0.1) return '体重は0.1以上で入力してください'
}

/**投与(処方)数入力チェック */
const toyoNumberCheck = () => {
  console.log('投与処方数入力チェックが呼び出されました')
  let value = knj_toyo_num.value

  //先頭の0制御(0.は許可、それ以外の先頭の0は削除)
  if(value.length > 1 && value.startsWith('0') && value[1] !== '.'){
    value=value.replace(/^0+/,'')
    if(value === '') value ='0'
  }

  knj_toyo_num.value = value
}

/** 投与(処方)量入力チェック */
const toyoAmtCheck = () => {
  console.log('投与処方量入力チェックが呼び出されました')
  let value = knj_toyo_amount_days.value

  //先頭の0制御(0.は許可、それ以外の先頭の0は削除)
  if(value.length > 1 && value.startsWith('0') && value[1] !== '.'){
    value=value.replace(/^0+/,'')
    if(value === '') value ='0'
  }

  knj_toyo_amount_days.value = value
}

/**1以上の整数チェック */
const positiveIntegerRule =(val: string)=>{
  //閲覧モードの場合はチェックしない
  if(currentMode.value=== viewMode){
    return true;
  }
  return !(parseInt(val,10) < 1) || messageList.E000023.replace('{0}','1以上の整数')
}
// // 半角英数字のみ許可
// const halfWidthAlphaNumRule = (fieldName: string) =>{
//   return(value: string) =>{
//     return /^[a-zA-Z0-9]*$/.test(value) || messageList.E000015.replace('{0}', fieldName)
//   }
// }
// // 半角数字のみ許可
// const halfWidthNumRule = (fieldName: string) =>{
//   return(value: string) =>{
//     return /^[0-9]*$/.test(value) || messageList.E000016.replace('{0}', fieldName)
//   }
// }
/** 患者情報取得 */
const getPatientSearch: () => Promise<void> = async () => {
  const { knjjh_id } = decodeRequestParameter()
  const request: GetRequest = {
    knjjh_id
  }
  const res: GetResponse = (await apiGetPatientSearch.get(
    request
  )) as GetResponse
  console.log('res.knjjh_id= ', res.knjjh_id)
  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000047.replace('{0}','患者ID情報'))
    }
    if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000048.replace('{0}','患者ID情報'))
      throw new Error()
    }
    return
  }
  console.log(' currentMode1(getPatientSearch)=', currentMode.value)
  if (currentMode.value === viewMode && switchModeViewAndUpdateFlag.value) {
    currentMode.value = updateMode
  } else if (
    currentMode.value === updateMode &&
    switchModeViewAndUpdateFlag.value
  ) {
    currentMode.value = viewMode
  }
  console.log(
    ' switchModeViewAndUpdateFlag(getPatientSearch)=',
    switchModeViewAndUpdateFlag.value
  )
  console.log(' currentMode2(getPatientSearch)=', currentMode.value)
  // else
  // {
  //   if( switchModeViewAndUpdateFlag)
  //   currentMode.value = Number(getRequestParameterS())
  // }

  //取得データを設定する
  patientId.value = res.knjjh_id?res.knjjh_id:''
  knj_medical_dcf.value = res.knjjh_iryokikan_dcf?res.knjjh_iryokikan_dcf:''
  knj_medical_nm.value = res.knjjh_iryokikan_mei?res.knjjh_iryokikan_mei:''
  knj_medical_no.value = res.pt_id_for_hco?res.pt_id_for_hco:''
  knj_initial.value = res.knjjh_initial?res.knjjh_initial:''
  knj_dr.value = res.ishi_mei?res.ishi_mei:''
  knj_knj_no.value = res.pt_id_for_hco?res.pt_id_for_hco:''
  gender_options_def.value = res.knjjh_sex?res.knjjh_sex:''
  knj_knj_weight.value = res.knjjh_weight?res.knjjh_weight:''
  knj_knj_birth.value = res.knjjh_birthday?res.knjjh_birthday:''
  knj_sinryoka_nm.value = res.shinryoka_mei?res.shinryoka_mei:''

  knj_inspection_1.value = res.kensa_1_mei?res.kensa_1_mei:''
  knj_inspection_2.value = res.kensa_2_mei?res.kensa_2_mei:''
  knj_inspection_1_fg.value = res.kensa_1_umu?res.kensa_1_umu:''
  knj_inspection_2_fg.value = res.kensa_2_umu?res.kensa_2_umu:''

  knj_therapy.value = res.chiryoreki_mei?res.chiryoreki_mei:''
  knj_therapy_fg.value = res.chiryoreki_umu?res.chiryoreki_umu:''

  knj_sesshuzumi_wakuchin_mei.value = res.sesshuzumi_wakuchin_mei?res.sesshuzumi_wakuchin_mei:''
  knj_sesshuzumi_wakuchin_umu.value = res.sesshuzumi_wakuchin_umu?res.sesshuzumi_wakuchin_umu:''
  knj_toyo_st_date.value = res.toyo_shoho_start_ymd?res.toyo_shoho_start_ymd:''
  knj_toyo_num.value = res.toyo_shoho_su?res.toyo_shoho_su:''
  knj_toyo_amount_days.value = res.toyo_shoho_ryo?res.toyo_shoho_ryo:''
  knj_biko_1.value = res.biko_1?res.biko_1:''
  knj_biko_2.value = res.biko_2?res.biko_2:''
  knj_biko_3.value = res.biko_3?res.biko_3:''
  knj_biko_4.value = res.biko_4?res.biko_4:''
  knj_biko_5.value = res.biko_5?res.biko_5:''
}
/** 閲覧モード・修正モードを切り替える */
const switchModeViewAndUpdate: () => Promise<void> = async () => {
  switchModeViewAndUpdateFlag.value = false
  if (currentMode.value !== viewMode && currentMode.value !== updateMode) {
    return
  }

  // 閲覧モードから修正モードに切り替え
  if (currentMode.value === viewMode) {
    currentMode.value = updateMode
    confirmRequired.value = true
  }
  // 修正モードから閲覧モードに切り替え（確認ダイアログを開く）
  // 確認ダイアログでOKが押下された場合は、処方元情報を再取得する
  else if (currentMode.value === updateMode) {
    discardUpdateModeConfirmDialog.value = true
    switchModeViewAndUpdateFlag.value = true
  }
  // await getPatientSearch()
}

/** 入力情報検証 */
const formCheck: () => Promise<void> = async () => {
  shouldValidate.value = true
  const { valid } = await form.value?.validate()
  onDateFirstFocus(0)
  onDateFirstFocus(1)
  birthdayRule()
  toyoRule()
  if (valid && !dateErrorFlg.value[0] && !dateErrorFlg.value[1]) {
    registerConfirmDialog.value = true
  }
}

/** 患者情報更新 */
const patientUpdate: () => Promise<void> = async () => {
  const param: UpdateRequest = {
    knjjh_id: patientId.value,
    knjjh_iryokikan_dcf: knj_medical_dcf.value,
    knjjh_iryokikan_mei: knj_medical_nm.value,
    pt_id_for_hco: knj_medical_no.value,
    knjjh_initial: knj_initial.value,
    ishi_mei: knj_dr.value,
    knjjh_sex: gender_options_def.value,
    knjjh_weight: knj_knj_weight.value,
    knjjh_birthday: knj_knj_birth.value,
    sesshuzumi_wakuchin_mei: knj_sesshuzumi_wakuchin_mei.value,
    sesshuzumi_wakuchin_umu: knj_sesshuzumi_wakuchin_umu.value,
    kensa_1_mei: knj_inspection_1.value,
    kensa_2_mei: knj_inspection_2.value,
    kensa_1_umu: knj_inspection_1_fg.value,
    kensa_2_umu: knj_inspection_2_fg.value,
    chiryoreki_mei: knj_therapy.value,
    chiryoreki_umu: knj_therapy_fg.value,
    toyo_shoho_start_ymd: knj_toyo_st_date.value,
    toyo_shoho_su: knj_toyo_num.value,
    toyo_shoho_ryo: knj_toyo_amount_days.value,
    shinryoka_mei: knj_sinryoka_nm.value,
    biko_1: knj_biko_1.value,
    biko_2: knj_biko_2.value,
    biko_3: knj_biko_3.value,
    biko_4: knj_biko_4.value,
    biko_5: knj_biko_5.value,
  }
  console.log('knj_medical_nm 1=', knj_medical_nm.value)
  //処方元情報更新APIを呼び出す
  console.log('apiPatientUpdate from inject =', apiPatientUpdate)
  const res: UpdateResponse = (await apiPatientUpdate.post(
    param
  )) as UpdateResponse
  console.log('>>>> apiPatientUpdate is', apiPatientUpdate)
  //エラーの場合
  if (res.nb_err_cod !== '200') {
        // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    console.log('res.nb_err_cod', res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000021.replace('{0}','更新'))
      return
    }
    else if (res.nb_err_cod === '404') {
      snackbar!.value.show(messageList.E000021.replace('{0}','更新'))
      return
    }
    else if(res.nb_err_cod === '4043'){
      snackbar!.value.show(messageList.E000049.replace('{0}','更新'))
    }
    return
  } else {
    //正常終了
    registerCompleteDialog.value = true
    switchModeViewAndUpdateFlag.value = false
    return
    // }
  }
}

/** 患者情報削除 */
const patientDelete: () => Promise<void> = async () => {
  const param: DeleteRequest = {
    knjjh_id: patientId.value,
  }
  //患者ID情報情報削除APIを呼び出す
  console.log('apiPatientDelete from inject =', apiPatientDelete)
  const res: DeleteResponse = (await apiPatientDelete.post(
    param
  )) as DeleteResponse
  console.log('>>>> apiPatientDelete is', apiPatientDelete)
  //エラーの場合
  if (res.nb_err_cod !== '200') {
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    console.log('res.nb_err_cod', res.nb_err_cod)
    return
  } else {
    //正常終了
    //最新の患者ID情報を再取得
    //await getPatientSearch()
    registerCompleteDialog.value = true
    switchModeViewAndUpdateFlag.value = false
    console.log('currentMode= ', currentMode.value)
    return
    // }
  }
}
const repeatPatientIDCheck: Ref<boolean> = ref(false)
const repeatPatientIDCheckMessage: Ref<string> = ref('')
/** 患者情報新規登録 */
const patientRegist: () => Promise<void> = async () => {
  const param: RegistRequest = {
    knjjh_id: patientId.value,
    knjjh_iryokikan_dcf: knj_medical_dcf.value,
    knjjh_iryokikan_mei: knj_medical_nm.value,
    pt_id_for_hco: knj_medical_no.value,
    knjjh_initial: knj_initial.value,
    ishi_mei: knj_dr.value,
    knjjh_sex: gender_options_def.value,
    knjjh_weight: knj_knj_weight.value,
    knjjh_birthday: knj_knj_birth.value,
    sesshuzumi_wakuchin_mei: knj_sesshuzumi_wakuchin_mei.value,
    sesshuzumi_wakuchin_umu: knj_sesshuzumi_wakuchin_umu.value,
    kensa_1_mei: knj_inspection_1.value,
    kensa_2_mei: knj_inspection_2.value,
    kensa_1_umu: knj_inspection_1_fg.value,
    kensa_2_umu: knj_inspection_2_fg.value,
    chiryoreki_mei: knj_therapy.value,
    chiryoreki_umu: knj_therapy_fg.value,
    toyo_shoho_start_ymd: knj_toyo_st_date.value,
    toyo_shoho_su: knj_toyo_num.value,
    toyo_shoho_ryo: knj_toyo_amount_days.value,
    shinryoka_mei: knj_sinryoka_nm.value,
    biko_1: knj_biko_1.value,
    biko_2: knj_biko_2.value,
    biko_3: knj_biko_3.value,
    biko_4: knj_biko_4.value,
    biko_5: knj_biko_5.value,
  }
  console.log('knj_medical_nm 2=', knj_medical_nm.value)
  //処方元情報新規登録APIを呼び出す
  console.log('apiPatientRegist from inject =', apiPatientRegist)
  const res: RegistResponse = (await apiPatientRegist.post(
    param
  )) as RegistResponse
  console.log('>>>> apiPatientUpdate is', apiPatientUpdate)
  repeatPatientIDCheck.value = false
  //エラーの場合
  if (res.nb_err_cod !== '200') {
    //ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    console.log('res.nb_err_cod', res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000021.replace('{0}','登録'))
      return
    }
    else if (res.nb_err_cod === '404') {
      snackbar!.value.show(messageList.E000021.replace('{0}','登録'))
      return
    }
    else if (res.nb_err_cod === '409') {
      //更新できない場合、スナックバーを表示する
      // snackbar!.value.show(res.err_msg)
      repeatPatientIDCheck.value = true
      repeatPatientIDCheckMessage.value = messageList.E000038
      console.log('res.err_msg', repeatPatientIDCheckMessage.value)
      return
    }
    else if(res.nb_err_cod === '4043'){
      snackbar!.value.show(messageList.E000049.replace('{0}','登録'))
    }
    return
  }
  else {
    registerCompleteDialog.value = true
    return
    // }
  }
}
/** 一覧ボタン押下時 */
const backToList: () => void = () => {
  // 閲覧モードの場合は一覧画面に遷移する
  if (currentMode.value === viewMode) {
      router
        .push({ name: PatientIdList })
        .then(() => console.log('(backToList)navigated!'))
        .catch((err) => console.error('router.push error:', err))
    } else {
      //登録、修正モードの場合は破棄確認ダイアログを表示
      moveListDialog.value = true
      discardUpdateModeConfirmDialog.value = true
  }
}

const toPatientList: () => Promise<void> = async () => {
  try {
    await router.push({ name: PatientIdList })
    console.log('(toPatientList) navigated!')
  } catch (err) {
    console.error('router.push error:', err)
  }
}
const getSexList: () => Promise<void> = async () => {
  const param: GetSexRequest = {}
  const res: GetSexResponse = (await apiGetSex.get(
    param
  )) as GetSexResponse

  if (res.nb_err_cod.toString() !== '200') {
    gender_options.value = []
    if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000035)
      return
    }
    else if (res.nb_err_cod === '400') {
      snackbar!.value.show(messageList.E000032)
      return
    }
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    return

  }
  else {
    gender_options.value = res.lst_sex_inf.map((x) => {
      return { title: x.kanja_sex, value: x.sex_cod }
    })
  }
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

/** 医療機関検索ダイアログで選択された情報を格納 */
// const setSearchResult: (searchResult: MedicalInfo) => void = (
//   searchResult: MedicalInfo
// ) => {
//   knj_medical_dcf.value = searchResult.pre_dcf_cod
//   knj_medical_nm.value = searchResult.pre_ful_nm
//   console.log("medicalDcfSearchDialogFlag",medicalDcfSearchDialogFlag.value)
// }
/** 医療機関検索ダイアログで選択された情報を格納 */
//
const setSearchResult = (searchResult: MedicalInfo) => {
  knj_medical_dcf.value = searchResult.pre_dcf_cod
  knj_medical_nm.value = searchResult.pre_nm
}
const openMedicalDialog = () => {
  if (!medicalDcfSearchDialogFlag.value) {
    medicalDcfSearchDialogFlag.value = true
  }
}

// const setSearchResult = (searchResult: MedicalInfo) => {
//   loading.value = false

//   // 子画面から渡された結果を画面に反映
//   knj_medical_dcf.value = searchResult.pre_dcf_cod
//   knj_medical_nm.value = searchResult.pre_ful_nm
// }

/** 体重入力制御 */
const onWeightInput = () => {
  let value = knj_knj_weight.value

  // 数字と小数点のみ
  value = value.replace(/[^0-9.]/g, '')

  // 複数小数点防止
  if ((value.match(/\./g) || []).length > 1) {
    const firstDotIndex = value.indexOf('.')
    value =
      value.substring(0, firstDotIndex + 1) +
      value.substring(firstDotIndex + 1).replace(/\./g, '')
  }

  //先頭に小数点があれば、先頭に0を付ける
  if(value.startsWith('.')){
    value='0' + value
  }

  //先頭の0制御(0.は許可、それ以外の先頭の0は削除)
  if(value.length > 1 && value.startsWith('0') && value[1] !== '.'){
    value=value.replace(/^0+/,'')
    if(value === '') value ='0'
  }
  // 4,1桁制限
  const hasDecimal = value.includes('.')
  if (hasDecimal) {
    const [integer, decimal] = value.split('.')
    value = integer.substring(0, 3) + '.' + (decimal || '').substring(0, 1)
  } else {
    value = value.substring(0, 3)
  }

  knj_knj_weight.value = value
}
const allowedPattern = /^[A-Za-z0-9ｦ-ﾟ_\-#]*$/

const patientIdRule = (v: string) => {
  if (!v) return true
  if (!allowedPattern.test(v)) {
    return '登録できない文字が使用されています。'
  }
  return true
}

// 入力フィルター
/** 入力項目．患者ID　入力フィルター */ 
const onInputfilterKnjjhId = (val: string) => {
  // 半角英数字記号カナのみを残す
  patientId.value = val.replace(/[^A-Za-z0-9ｦ-ﾟ_\-#]/g, '')
}

/** リクエストパラメータをデコードして取得 */
function decodeRequestParameter() {
  const base64Url = getRequestParameterR()

  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
  const jsonStr = decodeURIComponent(
    atob(base64)
      .split('')
      .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
      .join('')
  )
  return JSON.parse(jsonStr) as { knjjh_id: string; kikaku_id: string }
}
/** 修正→閲覧モード遷移確認ダイアログ キャンセルボタン処理 */
const onDiscardUpdateModeCancel = () => {
  discardUpdateModeConfirmDialog.value = false
  setTimeout(() => {
    switchModeViewAndUpdateFlag.value = false
  }, 100)
}
/**
 * 入力可否制御取得
 */
const getInputControl: () => Promise<void> = async () => {
  // リクエストを設定
  const request: GetInputControlRequest = {
    gamenId: 'DSN002',
    kikakuId: getProjectIds()[0],
  }

  // 入力可否制御取得APIを呼び出す。
  const res: GetInputControlResponse = (await getInputControlApi.get(
    request
  )) as GetInputControlResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    return
  }

  // 入力制御リストを設定
  inputControlList.value = res.inputControlList
}

/**
 * 入力可否判定
 */
const isInputEnabled = (komokuId: string) => {
  // 入力制御リストが空の場合、true(入力可能)を返す
  if (inputControlList.value.length === 0) {
    return true
  }
  // 入力制御リスト内の項目IDと一致する入力可否を返す
  const target = inputControlList.value.find((x) => x.komokuId === komokuId)
  // 取得した入力可否を返す。取得できていない場合はtrueを返す。
  return target ? target.inputEnabled : true
}
// 各入力項目の状態管理
const dateErrorFlg = ref<boolean[]>([false, false])
const dateErrorMessage = ref<string[]>(['', ''])
const dateFirstFocusFlg = ref<boolean[]>([false, false])

function birthdayRule() {
  // エラーフラグとエラーメッセージを初期化
  dateErrorFlg.value[0] = false
  dateErrorMessage.value[0] = ''

  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return
  }
  // 入力不可の場合はチェックしない
  if (!isInputEnabled(PatientIdInputKomokuId.KNJJH_BIRTHDAY)) {
    return
  }
  // 初回フォーカス後チェック処理を行う
  if (dateFirstFocusFlg.value[0]) {
    if (knj_knj_birth.value === null || knj_knj_birth.value === '') {
      dateErrorFlg.value[0] = true
      dateErrorMessage.value[0] = messageList.E000001.replace('{0}', '生年月日')
    }
  }
}
function toyoRule() {
  // エラーフラグとエラーメッセージを初期化
  dateErrorFlg.value[1] = false
  dateErrorMessage.value[1] = ''

  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return
  }
  // 入力不可の場合はチェックしない
  if (!isInputEnabled(PatientIdInputKomokuId.TOYO_SHOHO_START_YMD)) {
    return
  }
  // 初回フォーカス後チェック処理を行う
  if (dateFirstFocusFlg.value[1]) {
    if (knj_toyo_st_date.value === null || knj_toyo_st_date.value === '') {
      dateErrorFlg.value[1] = true
      dateErrorMessage.value[1] = messageList.E000001.replace(
        '{0}',
        '投与(処方)開始予定日'
      )
    }
  }
}

// ---- 初回フォーカス時 ----
function onDateFirstFocus(index: number) {
  dateFirstFocusFlg.value[index] = true
}

// ---- 値変化時に監視 ----
watchEffect(() => {
  birthdayRule()
})
watchEffect(() => {
  toyoRule()
})
const isComposing = ref(false)

const onInput = (e: InputEvent) => {
  if (!isComposing.value) {
    const target = e.target as HTMLInputElement
    knj_dr.value = target.value
      //  .replace(/[\u0020-\u007E]/g, '')
      .replace(/[^\u3000-\u9FFFA-Za-z ]/g, '')
      .replace(/[\r\n]/g, '')
  }
}

const onCompositionEnd = (e: CompositionEvent) => {
  isComposing.value = false
  const target = e.target as HTMLInputElement
  knj_dr.value = target.value
    // .replace(/[\u0020-\u007E]/g, '')
    .replace(/[^\u3000-\u9FFFA-Za-z ]/g, '')
    .replace(/[\r\n]/g, '')
}
watch(repeatPatientIDCheck, async (val) => {
  if (val) {
    await nextTick()
    form.value?.validate()
  }
})
</script>
<style>
.override_disabled .v-field.v-field--disabled {
  opacity: 1 !important;
  background-color: #f6f6f6 !important;
  color: black !important;
}
</style>
<style scoped>
.override_disabled :deep(.v-selection-control.v-selection-control--disabled) {
  opacity: 1 !important;
  color: black !important;
}

.override_disabled :deep(.v-radio.v-radio--disabled) {
  opacity: 1 !important;
  color: black !important;
}

/* radio label */
.override_disabled :deep(.v-label.v-label--disabled) {
  color: black !important;
}
</style>
<style>
.datepicker-wrapper {
  position: relative;
  display: inline-block;
  width: 100%;
}

.datepicker-label {
  position: absolute;
  top: -8px;
  /* 上に配置 */
  left: 14px;
  background: white !important;
  /* 背景を白にして枠線と重ならないように */
  padding: 0 4px;
  font-size: 12px;
  color: #666;
  z-index: 1;
  pointer-events: none;
  /* クリックを透過させる */
}
</style>
