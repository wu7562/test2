<template>
  <!-- ヘッダ部分 -->
  <Header
    :menu-view-fg="true"
    :isMSUser="false"
    :sub-title="
      currentMode === registerMode
        ? '納品可否依頼入力'
        : currentMode === viewMode
          ? '納品可否依頼閲覧'
          : '納品可否依頼修正'
    "
  />
  <!-- 表示内容 -->
  <v-container
    style="font-size: large"
    :key="currentMode"
    :class="currentMode === viewMode ? 'bg-grey-lighten-2' : ''"
  >
    <v-row>
      <v-col>
        <v-card>
          <v-container>
            <v-form ref="form" tabindex="1">
              <v-row>
                <v-col>
                  <!-- 閲覧/修正モードかつ差し戻しの場合のみリンクを表示  -->
                  <v-row
                    v-if="
                      (currentMode === viewMode ||
                        currentMode === updateMode) && nohinKahiHandanKekka === sashimodoshi
                    "
                  >
                    <v-spacer />
                    <v-spacer />
                    <v-col 
                      tabindex="2"
                      cols="auto"
                      class="pb-0 mb-4"
                      style="text-decoration: underline; font-size: x-large"
                      @click="
                        (moveListDialogFlg = false), switchModeViewAndUpdate()
                      "
                      @keydown.enter="
                        (moveListDialogFlg = false), switchModeViewAndUpdate()
                      "
                      >{{
                        currentMode === viewMode ? '閲覧モード' : '編集モード'
                      }}
                    </v-col>
                  </v-row>
                  <v-row v-else>
                    <v-col
                      cols="auto"
                      class="pb-0"
                      style="font-size: x-large"
                    > {{ '　' }}</v-col>
                  </v-row>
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
                              @click="discardConfirmDialogFlg = false, moveListDialogFlg = false"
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
                                  moveListDialogFlg === true
                                    ? toDeliveryRequestList()
                                    : getDeliveryRequestSearch()
                              "
                          /></v-col>
                        </v-row>
                      </v-container>
                    </v-card>
                  </v-dialog>
                  <!-- 入力/表示項目 -->
                  <v-row>
                    <v-col>
                      <v-row>
                        <v-col 
                          v-if="currentMode === registerMode"
                          cols="auto" style="color: red" class="required-mark">＊
                       </v-col>
                        <v-col
                          v-if = "currentMode === viewMode || currentMode === updateMode"
                          cols="auto" style="visibility: hidden" class="required-mark">＊
                        </v-col>
                        <v-col>
                          <c-select
                            title="企画名"
                            class="display_condition_select mr-6 w-100 override_disabled"
                            :items="kikaku_options"
                            v-model="kikaku_id_options_def"
                            :rules="[requireRule('企画名')]" 
                            :disabled="currentMode === viewMode || currentMode === updateMode"
                            id="kikakuRef"
                            @blur="patientIdSearchChange"
                            :tabindex="currentMode !== viewMode ? 3 : -1"
                        /></v-col>
                      </v-row>
                    </v-col>
                    <v-col>
                      <v-row>
                        <v-col 
                          v-if="currentMode === registerMode && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KNJJH_ID)"
                          cols="auto" style="color: red" class="required-mark">＊
                        </v-col>
                        <v-col
                          v-if = "currentMode === viewMode || currentMode === updateMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KNJJH_ID)"
                          cols="auto" style="visibility: hidden" class="required-mark">＊
                        </v-col>
                        <v-col>
                          <c-text-field
                            title="患者ID"
                            v-model="knjjh_id_options_def"
                            class="display_condition_select mr-6 w-100 override_disabled"
                            :class="knjjhIdErrorFlg ? 'datepicker_error' : ''"
                            :maxlength="InputMaxLength.MAX_LENGTH_KNJJH_ID.toString()"
                            :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KNJJH_ID) ? [requireRule('患者ID'), onlyHalfWidthAlphaNumHyphenUnderscoreRule] : []"
                            :disabled="currentMode === viewMode || currentMode === updateMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KNJJH_ID)"
                            @input="onInputfilterKnjjhId(knjjh_id_options_def)"
                            @blur="onInputfilterKnjjhIdPatientIdSearchChange(knjjh_id_options_def)"
                            id="knjjhIdRef"
                            :tabindex="currentMode !== viewMode ? 15 : -1"
                            inputmode="numeric"
                          />
                          <p v-if="knjjhIdErrorFlg" class="error_message">{{ knjjh_id_error_message }}</p>
                        </v-col>
                        <v-col
                          cols="auto"
                          v-if="currentMode === registerMode"
                        >
                          <c-btn
                            class="text-black nouki_btn_outlined"
                            text="検索"
                            :append-inner-icon="mdiMagnify"
                            :disabled="currentMode === viewMode"
                            @click="patientIdSearch()"
                            :tabindex="currentMode !== viewMode ? 16 : -1"
                        /></v-col>
                      </v-row>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="初回判断"
                        v-model="shokai_or_nikaime_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        maxlength="5"
                        :disabled=true
                        :tabindex="currentMode !== viewMode ? 4 : -1"
                    /></v-col>
                        <v-col 
                          v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_COD)"
                          cols="auto" style="color: red" class="required-mark">＊
                        </v-col>
                        <v-col
                          v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_COD)"
                          cols="auto" style="visibility: hidden" class="required-mark">＊
                        </v-col>
                    <v-col>
                      <c-text-field
                        title="納品先得意先コード"
                        v-model="tok_cod_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :class="tokRykMeiKjErrorMessageFlg ? 'datepicker_error' : ''"
                        :maxlength="InputMaxLength.MAX_LENGTH_TOK_COD.toString()"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_COD) ? [requireRule('納品先得意先コード'), onlyHalfWidthAlphaNumRule] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_COD)"
                        @input="onInputfilterTokRykMeiKj(tok_cod_options_def)"
                        @blur="onInputfilterTokRykMeiKjPatientIdSearchChange(tok_cod_options_def)"
                        :tabindex="currentMode !== viewMode ? 17 : -1"
                        inputmode="numeric"
                      />
                      <p v-if="tokRykMeiKjErrorMessageFlg" class="error_message">{{ tok_ryk_mei_kj_error_message }}</p>
                  </v-col>
                  </v-row>
                  <v-row>
                    <v-col>
                      <v-row>
                        <v-col 
                          v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI)"
                          cols="auto" style="color: red" class="required-mark">＊
                        </v-col>
                        <v-col
                          v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI)"
                          cols="auto" style="visibility: hidden" class="required-mark">＊
                        </v-col>
                        <v-col
                          ><c-text-field
                            title="処方元医療機関名"
                            :model-value="shoho_moto_irokikan_mei_options_def"
                            class="display_condition_select mr-6 w-100 override_disabled"
                            :append-inner-icon="mdiMagnify"
                            :maxlength="InputMaxLength.MAX_LENGTH_SHOHO_MOTO_IRYOKIKAN_MEI.toString()"
                            :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI) ? [requireRule('処方元医療機関')] : []"
                            :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI)"
                            @click="medicalDcfSearchDialogFlag = true"
                            :tabindex="currentMode !== viewMode ? 5 : -1"
                          />
                        </v-col>
                        <SearchMedicalDCFDialog
                          v-model:dialogShowProp="medicalDcfSearchDialogFlag"
                          @selectResult="setSearchResult"
                        ></SearchMedicalDCFDialog>
                      </v-row>
                    </v-col>
                    <v-col>
                      <v-row>
                        <v-col 
                          v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHITEN_TANTO_MEI)"
                          cols="auto" style="color: red" class="required-mark">＊
                        </v-col>
                        <v-col
                          v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHITEN_TANTO_MEI)"
                          cols="auto" style="visibility: hidden" class="required-mark">＊
                        </v-col>
                        <v-col>
                          <c-text-field
                            title="スズケン支店名・担当者名"
                            v-model="shiten_tanto_mei_options_def"
                            class="display_condition_select mr-6 w-100 override_disabled"
                            :maxlength="InputMaxLength.MAX_LENGTH_SHITEN_TANTO_MEI.toString()"
                            :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHITEN_TANTO_MEI) ? [requireRule('スズケン支店名・担当者名')] : []"
                            :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHITEN_TANTO_MEI)"
                            :tabindex="currentMode !== viewMode ? 18 : -1"
                        /></v-col>
                      </v-row>
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col
                      ><c-text-field
                        title="処方元医療機関DCFコード"
                        :model-value="shoho_moto_dcf_cod_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :disabled="true"
                        :maxlength="InputMaxLength.MAX_LENGTH_SHOHO_MOTO_DCF_COD.toString()"
                        :tabindex="currentMode !== viewMode ? 6 : -1"
                      />
                    </v-col>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_TEL_NO)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_TEL_NO)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-text-field
                        title="電話番号（-あり）"
                        v-model="tok_tel_no_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_TOK_TEL_NO.toString()"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_TEL_NO) ? [requireRule('電話番号'), onlyHalfWidthNumberHyphenRule] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_TEL_NO)"
                        @input="onInputfilterToTokTelNo(tok_tel_no_options_def)"
                        @blur="onInputfilterToTokTelNo(tok_tel_no_options_def)"
                        :tabindex="currentMode !== viewMode ? 19 : -1"
                        inputmode="numeric"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHINRYOKA_MEI)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHINRYOKA_MEI)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-text-field
                        title="診療科名"
                        v-model="shinryoka_mei_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_SHINRYOKA_MEI.toString()"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHINRYOKA_MEI) ? [requireRule('診療科名')] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SHINRYOKA_MEI)"
                        :tabindex="currentMode !== viewMode ? 7 : -1"
                    /></v-col>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_FAX_NO)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_FAX_NO)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-text-field
                        title="FAX番号（-あり）"
                        v-model="tok_fax_no_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_TOK_FAX_NO.toString()"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_FAX_NO) ? [requireRule('FAX番号'), onlyHalfWidthNumberHyphenRule] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOK_FAX_NO)"
                        @input="onInputfilterToTokFaxNo(tok_fax_no_options_def)"
                        @blur="onInputfilterToTokFaxNo(tok_fax_no_options_def)"
                        :tabindex="currentMode !== viewMode ? 20 : -1"
                        inputmode="numeric"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_ISHI_MEI)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_ISHI_MEI)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-text-field
                        title="医師名"
                        v-model="ishi_mei_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_ISHI_MEI.toString()"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_ISHI_MEI) ? [requireRule('医師名')] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_ISHI_MEI)"
                        :tabindex="currentMode !== viewMode ? 8 : -1"
                    /></v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col
                      ><c-text-field
                        title="エンドユーザー施設名"
                        v-model="endoyuza_shisetsu_mei_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_ENDOYUZA_SHISETSU_MEI)"
                        :maxlength="InputMaxLength.MAX_LENGTH_ENDOYUZA_SHISETSU_MEI.toString()"
                        :tabindex="currentMode !== viewMode ? 21 : -1"
                      />
                    </v-col>
                  </v-row>
                  <v-row>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-select
                        title="製品名/規格/容量"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :items="seihin_mei_kikaku_yoryo_options"
                        v-model="seihin_mei_kikaku_yoryo_options_def"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO) ? [requireRule('製品名/規格/容量')] : []"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO)"
                        maxlength="131"
                        :tabindex="currentMode !== viewMode ? 9 : -1"
                    /></v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="補足"
                        v-model="nohin_kahi_handan_kekka_hosoku_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU)"
                        :tabindex="currentMode !== viewMode ? 22 : -1"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOYO_VIAL_COUNT)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOYO_VIAL_COUNT)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col>
                      <c-text-field
                        title="数量"
                        v-model="toyo_vial_count_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_TOYO_VIAL_COUNT.toString()"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOYO_VIAL_COUNT)"
                        :rules="isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOYO_VIAL_COUNT) ? [requireRule('数量'), positiveIntegerRule, onlyHalfWidthNumberRule] : []"
                        @input="onInputfilterToToyoVialCount(toyo_vial_count_options_def)"
                        @blur="onInputfilterToToyoVialCount(toyo_vial_count_options_def)"
                        :tabindex="currentMode !== viewMode ? 10 : -1"
                        inputmode="numeric"
                    /></v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="備考1"
                        v-model="biko1_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_BIKO1.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_BIKO1)"
                        :tabindex="currentMode !== viewMode ? 23 : -1"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <CVueDatePicker
                        placeholder="受発注日"
                        v-model:date="juhachu_ymd_options_def"
                        class="display_condition_select mr-6 w-100"
                        maxlength="10"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_JUHACHU_YMD)"
                        :tabindex="currentMode !== viewMode ? 11 : -1"
                      />
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="備考2"
                        v-model="biko2_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_BIKO2.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_BIKO2)"
                        :tabindex="currentMode !== viewMode ? 24 : -1"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col 
                      v-if="(currentMode === registerMode || currentMode === updateMode) && isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD)"
                      cols="auto" style="color: red" class="required-mark">＊
                    </v-col>
                    <v-col
                      v-if = "currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD)"
                      cols="auto" style="visibility: hidden" class="required-mark">＊
                    </v-col>
                    <v-col> 
                      <CVueDatePicker
                        placeholder="納品予定日（希望納期）"
                        v-model:date="kibo_shoho_yotei_ymd_options_def"
                        class="display_condition_select mr-6 w-100"
                        :class="kiboShohoYoteiYmdErrorFlg ? 'datepicker_error' : ''"
                        maxlength="10"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD)"
                        @focusout="onKiboShohoYoteiYmdFirstFocusFlg"
                        :tabindex="currentMode !== viewMode ? 12 : -1"
                      />
                      <p v-if="kiboShohoYoteiYmdErrorFlg" class="error_message">{{ kibo_shoho_yotei_ymd_error_message }}</p>
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="備考3"
                        v-model="biko3_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_BIKO3.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_BIKO3)"
                        :tabindex="currentMode !== viewMode ? 25 : -1"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <CVueDatePicker
                        placeholder="投与（処方）予定日"
                        v-model:date="toyo_yotei_ymd_options_def"
                        class="display_condition_select mr-6 w-100"
                        maxlength="10"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_TOYO_YOTEI_YMD)"
                        :tabindex="currentMode !== viewMode ? 13 : -1"
                      />
                    </v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="備考4"
                        v-model="biko4_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_BIKO4.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_BIKO4)"
                        :tabindex="currentMode !== viewMode ? 26 : -1"
                    /></v-col>
                  </v-row>
                  <v-row>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col v-if="currentMode === viewMode || currentMode === updateMode">
                      <c-text-field
                        title="依頼元への連絡"
                        v-model="iraisakiheno_renraku_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_IRAISAKIHENO_RENRAKU.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || currentMode === updateMode"
                        :tabindex="currentMode !== viewMode ? 14 : -1"
                    /></v-col>
                    <v-col v-if="currentMode === registerMode"></v-col>
                    <v-col cols="auto" style="visibility: hidden" class="required-mark">＊</v-col>
                    <v-col>
                      <c-text-field
                        title="備考5"
                        v-model="biko5_options_def"
                        class="display_condition_select mr-6 w-100 override_disabled"
                        :maxlength="InputMaxLength.MAX_LENGTH_BIKO5.toString()"
                        :deleteLineBreakFlag="false"
                        :disabled="currentMode === viewMode || !isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_BIKO5)"
                        :tabindex="currentMode !== viewMode ? 27 : -1"
                    /></v-col>
                  </v-row>
                </v-col>
              </v-row>
              <!-- 一覧、登録/更新/削除 ボタン -->
              <v-row justify="space-between">
                <v-col cols="auto" class="d-flex flex-row justify-end"
                  ><c-btn
                    class="text-black nouki_btn_outlined"
                    text="一覧"
                    :disabled="false"
                    @click="toDeliveryRequestListDialog()"
                    tabindex="31"
                /></v-col>
                <!-- 依頼入力モードの場合、登録ボタンを表示 -->
                <v-col
                  v-if="currentMode === registerMode"
                  cols="auto"
                  class="d-flex justify-end"
                >
                  <c-btn
                    class="nouki_btn"
                    :text="'依頼'"
                    prependIcon=""
                    color=""
                    :disabled="currentMode === viewMode"
                    @click="validateCheck()"
                    tabindex="28"
                  />
                </v-col>
                <!-- 修正モードの場合、更新ボタンを表示 -->
                <v-col
                  v-if="currentMode === updateMode"
                  cols="auto"
                  class="d-flex justify-end"
                >
                  <c-btn
                    class="nouki_btn"
                    :text="'依頼'"
                    prependIcon=""
                    color=""
                    :disabled="currentMode === viewMode"
                    @click="validateCheck()"
                    tabindex="29"
                  />
                </v-col>
                <!-- 削除モードかつ差し戻しの場合、削除ボタンを表示 -->
                <v-col
                  v-if="currentMode === viewMode && nohinKahiHandanKekka === '2'"
                  cols="auto"
                  class="d-flex justify-end"
                >
                  <c-btn 
                    class="nouki_btn" 
                    :text="'削除'" 
                    prependIcon=""
                    color=""
                    @click="actionConfirmDialog = true"
                    tabindex="30"
                  />
                </v-col>
                <!-- 登録/更新/削除 確認ダイアログ -->
                <v-dialog
                  v-model="actionConfirmDialog"
                  class="d-flex align-start"
                >
                  <v-card class="my-2">
                    <v-container>
                      <v-row v-if="currentMode === registerMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          依頼します。よろしいですか？<br />
                          <br />
                          納品先得意先コード：{{ confirm_dialog_tok_cod }}<br />
                          納品先施設名：{{ confirm_dialog_tok_mei }}<br />
                          スズケン支店・担当者名：{{ confirm_dialog_stn_syn_mei }}
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === updateMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          依頼します。よろしいですか？<br />
                          <br />
                          納品先得意先コード：{{ confirm_dialog_tok_cod }}<br />
                          納品先施設名：{{ confirm_dialog_tok_mei }}<br />
                          スズケン支店・担当者名：{{ confirm_dialog_stn_syn_mei }}
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === viewMode">
                        <v-col class="d-flex justify-center text-center" style="line-height: 1.6">
                          本当に削除してもよろしいですか？
                        </v-col>
                      </v-row>
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto"
                          ><v-btn
                            class="text-black nouki_btn_outlined"
                            variant="outlined"
                            @click="actionConfirmDialog = false"
                            >キャンセル</v-btn
                          ></v-col
                        >
                        <v-col cols="auto" class="d-flex justify-end"
                          ><c-btn
                            class="nouki_btn"
                            text="OK"
                            @click="
                              ;(actionConfirmDialog = false), 
                                currentMode === registerMode 
                                ? createDeliveryRequest() 
                                : currentMode === updateMode
                                  ? updateDeliveryRequest()
                                  : currentMode === viewMode
                                    ? deleteDeliveryRequest()
                                      : ''
                            "
                        /></v-col>
                      </v-row>
                    </v-container>
                  </v-card>
                </v-dialog>
                <!-- 登録/更新/削除 完了ダイアログ -->
                <v-dialog
                  v-model="actionCompleteDialog"
                  class="d-flex align-start"
                >
                  <v-card class="my-2">
                    <v-container>
                      <v-row v-if="currentMode === registerMode">
                        <v-col 
                          class="d-flex justify-center text-center"
                          style="line-height: 1.6"
                        >
                          登録が完了しました。
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === updateMode">
                        <v-col
                          class="d-flex justify-center text-center"
                          style="line-height: 1.6"
                        >
                          更新が完了しました。
                        </v-col>
                      </v-row>
                      <v-row v-if="currentMode === viewMode">
                        <v-col
                          class="d-flex justify-center text-center"
                          style="line-height: 1.6"
                        >
                          削除が完了しました。
                        </v-col>
                      </v-row>
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" class="d-flex justify-end">
                          <c-btn
                            class="nouki_btn"
                            text="OK"
                            @click="
                              ;(actionCompleteDialog = false),
                                currentMode === viewMode || currentMode === updateMode
                                  ? toDeliveryRequestList()
                                  : clearInputInfo()
                            "
                          />
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card>
                </v-dialog>
                <!-- 得意先コード入力エラー時ダイアログ -->
                <v-dialog
                  v-model="tocCodInputErrorDialogFlg"
                  class="d-flex align-start"
                >
                  <v-card class="my-2">
                    <v-container>
                      <v-row>
                        <v-col 
                          class="d-flex justify-center text-center"
                          style="line-height: 1.6"
                        >
                          得意先コードが未登録か間違っています。<br />
                          確認して入力しなおしてください。
                        </v-col>
                      </v-row>
                      <v-row class="d-flex justify-center">
                        <v-col cols="auto" class="d-flex justify-end">
                          <c-btn
                            class="nouki_btn"
                            text="OK"
                            @click="tocCodInputErrorDialogFlg = false"
                          />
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
import { Ref, ref, onMounted, inject, computed, watchEffect, watch, onUnmounted } from 'vue'
import { mdiMagnify } from '@mdi/js'
import CBtn from '@/components/control/CBtn.vue'
import CSelect from '@/components/control/CSelect.vue'
import CTextField from '@/components/control/CTextField.vue'
import CVueDatePicker from '@/components/control/CVueDatePicker.vue'
import { SelectsBase } from '@/types/selects'
import SearchMedicalDCFDialog from '@/components/view/SearchMedicalDCFDialog.vue'

import Header from '@/components/view/SPHeader.vue'
import router from '@/router'

import {
  errorSnackbarKey,
  getProjectNamesKey,
  getDrugKey,
  getDeliveryRequestInitKey,
  getDeliveryCustomerKey,
  createDeliveryRequestKey,
  updateDeliveryRequestKey,
  deleteDeliveryRequestKey,
  getPatientIdSearchKey,
  getPatientIdSearchChangeKey,
  getInputControlKey,
} from '@/util/keys'
import { MedicalInfo } from '@/types/getMedicalDcfSearch'
import {
  KikakuInfo,
  GetRequest as GetProjectNamesRequest,
  GetResponse as GetProjectNamesResponse,
} from '@/types/getProjectNames'
import {
  DrugInfo,
  GetRequest as GetDrugRequest,
  GetResponse as GetDrugResponse,
} from '@/types/getDrug'
import { 
  GetRequest as GetDeliveryRequestInitRequest, 
  GetResponse as GetDeliveryRequestInitResponse,
} from '@/types/getDeliveryRequestInit'
import {
  GetRequest as GetDeliveryCustomerRequest,
  GetResponse as GetDeliveryCustomerResponse,
} from '@/types/getDeliveryCustomer'
import {
  PostRequest as CreateDeliveryRequestRequest,
  PostResponse as CreateDeliveryRequestResponse,
} from '@/types/createDeliveryRequest'
import {
  PostRequest as UpdateDeliveryRequestRequest,
  PostResponse as UpdateDeliveryRequestResponse,
} from '@/types/updateDeliveryRequest'
import {
  PostRequest as DeleteDeliveryRequestRequest,
  PostResponse as DeleteDeliveryRequestResponse,
} from '@/types/deleteDeliveryRequest'
import { 
  GetRequest as GetPatientIdSearchRequest, 
  GetResponse as GetPatientIdSearchResponse,
} from '@/types/getPatientIdSearch'
import { 
  GetRequest as GetPatientIdSearchChangeRequest, 
  GetResponse as GetPatientIdSearchChangeResponse,
} from '@/types/getPatientIdSearchChange'
import { 
  InputControlInfo,
  GetRequest as GetInputControlRequest, 
  GetResponse as GetInputControlResponse,
} from '@/types/getInputControl'

import messageList from '@/util/message.json'
import { registerMode, viewMode, updateMode, mihandan, nohinka, sashimodoshi, DeliveryRequestKomokuId, confirmRequired} from '@/util/constant'

import { DeliveryRequestList } from '@/router/names'

import { GetProjectNamesImpl } from '@/api/impl/getProjectNames'
import { GetDrugImpl}  from '@/api/impl/getDrug'
import { GetDeliveryRequestInitImpl } from '@/api/impl/getDeliveryRequestInit'
import { GetDeliveryCustomerImpl } from '@/api/impl/getDeliveryCustomer'
import { CreateDeliveryRequestImpl } from '@/api/impl/createDeliveryRequest'
import { UpdateDeliveryRequestImpl } from '@/api/impl/updateDeliveryRequest'
import { DeleteDeliveryRequestImpl } from '@/api/impl/deleteDeliveryRequest'
import { GetPatientIdSearchImpl } from '@/api/impl/getPatientIdSearch'
import { GetPatientIdSearchChangeImpl } from '@/api/impl/getPatientIdSearchChange'
import { GetInputControlImpl } from '@/api/impl/getInputControl'
import { getRequestParameterN, getAuth } from '@/util/cookies'

// API
/** 企画名一覧取得 */
const getProjectNamesApi = inject(
  getProjectNamesKey
) as GetProjectNamesImpl
/** 薬剤名・規格/容量取得 */
const getDrugApi = inject(
  getDrugKey
) as GetDrugImpl
/** 納品可否初期表示 */
const getDeliveryRequestInitApi = inject(
  getDeliveryRequestInitKey
) as GetDeliveryRequestInitImpl
/** 納品先得意先取得 */
const getDeliveryCustomerApi = inject(
  getDeliveryCustomerKey
) as GetDeliveryCustomerImpl
/** 納品可否依頼入力 */
const createDeliveryRequestApi = inject(
  createDeliveryRequestKey
) as CreateDeliveryRequestImpl
/** 納品可否依頼内容修正 */
const updateDeliveryRequestApi = inject(
  updateDeliveryRequestKey
) as UpdateDeliveryRequestImpl
/** 納品可否削除 */
const deleteDeliveryRequestApi = inject(
  deleteDeliveryRequestKey
) as DeleteDeliveryRequestImpl
/** 納品可否明細(納品可否依頼入力)検索 */
const getPatientIdSearchApi = inject(
  getPatientIdSearchKey
) as GetPatientIdSearchImpl
/** 納品可否明細(納品可否依頼入力)前回納品表示 */
const getPatientIdSearchChangeApi = inject(
  getPatientIdSearchChangeKey
) as GetPatientIdSearchChangeImpl
/** 入力可否制御取得 */
const getInputControlApi = inject(
  getInputControlKey
) as GetInputControlImpl

/** スナックバー定義 */
const snackbar = inject(errorSnackbarKey)

/** 送信フォーム */
const form: Ref<HTMLFormElement | undefined> = ref()

/** 現在のモード　1：入力　2：閲覧　3：修正 */
const currentMode: Ref<number> = ref(registerMode)

/** 納品可否判断情報内部ID */
const nohinkahiJohoId: Ref<string> = ref('')

/** 初回or2回目区分　1：初回、2：2回目以降 */
const shokaiOrNikaimeKbn: Ref<string> = ref('1')

/** 納品可否判断結果　0：未判断　1：納品可　2：差し戻し 3：削除済み */
const nohinKahiHandanKekka: Ref<string> = ref(mihandan)

/** 認証_企画IDリスト */
const authProjectIds: Ref<string[]> = ref([])


// フラグ
/** 登録・更新・削除確認ダイアログ開閉フラグ */
const actionConfirmDialog: Ref<boolean> = ref(false)
/** 登録・更新・削除完了ダイアログ開閉フラグ */
const actionCompleteDialog: Ref<boolean> = ref(false)
/** 破棄確認ダイアログ開閉フラグ */
const discardConfirmDialogFlg: Ref<boolean> = ref(false)
/** 得意先コード入力エラー時ダイアログ開閉フラグ */
const tocCodInputErrorDialogFlg: Ref<boolean> = ref(false)
/** 納品可否依頼一覧画面遷移フラグ */
const moveListDialogFlg: Ref<boolean> = ref(false)
/** 処方元検索ダイアログ開閉フラグ */
const medicalDcfSearchDialogFlag: Ref<boolean> = ref(false)
/** 納品予定日(希望納期) フォーカスフラグ */
const kiboShohoYoteiYmdFirstFocusFlg: Ref<boolean> = ref(false)
/** 患者ID エラーフラグ */
const knjjhIdErrorFlg: Ref<boolean> = ref(false)
/** 納品予定日(希望納期) エラーフラグ */
const kiboShohoYoteiYmdErrorFlg: Ref<boolean> = ref(false)
/** 納品先得意先コード エラーメッセージ */
const tokRykMeiKjErrorMessageFlg: Ref<boolean> = ref(false)

// 入力/表示項目
/** 企画ID */
const kikaku_id_options_def: Ref<string> = ref('')
/** 患者ID */
const knjjh_id_options_def: Ref<string> = ref('')
/** 初回判断 */
const shokai_or_nikaime_def: Ref<string> = ref('初回')
/** 処方元医療機関名 */
const shoho_moto_irokikan_mei_options_def: Ref<string> = ref('')
/** 処方元医療機関DCFコード */
const shoho_moto_dcf_cod_options_def: Ref<string> = ref('')
/** 診療科名 */
const shinryoka_mei_options_def: Ref<string> = ref('')
/** 医師名 */
const ishi_mei_options_def: Ref<string> = ref('')
/** 内部商品コード */
const nb_syhcd_new_options_def: Ref<string> = ref('')
/** JANコード */
const jan_cd_options_def: Ref<string> = ref('')
/** 製品名 */
const seihin_mei_options_def: Ref<string> = ref('')
/** 規格/容量 */
const kikaku_yoryo_options_def: Ref<string> = ref('')
/** 製品名/規格/容量 */
const seihin_mei_kikaku_yoryo_options_def: Ref<string> = ref('')
/** 注文数 */
const toyo_vial_count_options_def: Ref<string> = ref('')
/** 受発注日 */
const juhachu_ymd_options_def: Ref<string> = ref('')
/** 納品予定日(希望納期) */
const kibo_shoho_yotei_ymd_options_def: Ref<string> = ref('')
/** 投与(処方)予定日 */
const toyo_yotei_ymd_options_def: Ref<string> = ref('')
/** 依頼先への連絡 */
const iraisakiheno_renraku_options_def: Ref<string> = ref('')
/** 納品先得意先コード */
const tok_cod_options_def: Ref<string> = ref('')
/** スズケン支店・担当者名 */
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

// エラーメッセージ
/** 患者ID エラーメッセージ */
const knjjh_id_error_message: Ref<string> = ref('')
/** 納品予定日(希望納期) エラーメッセージ */
const kibo_shoho_yotei_ymd_error_message: Ref<string> = ref('')
/** 納品先得意先コード エラーメッセージ */
const tok_ryk_mei_kj_error_message: Ref<string> = ref('')

// 登録・更新 確認ダイアログ用
/** 確認ダイアログ用：得意先コード */
const confirm_dialog_tok_cod: Ref<string> = ref('')
/** 確認ダイアログ用：得意先名 */
const confirm_dialog_tok_mei: Ref<string> = ref('')
/** 確認ダイアログ用：支店・社員名 */ 
const confirm_dialog_stn_syn_mei: Ref<string> = ref('')

/** 入力制御リスト */
const inputControlList: Ref<Array<InputControlInfo>> = ref<Array<InputControlInfo>>([])

// プルダウンリスト
/** リスト選択肢 選択なし */
const emptySelect: SelectsBase = {
  title: '',
  value: '',
}
/** 企画名リスト */
const kikaku_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([
  emptySelect,
])
/** 製品名/規格/容量リスト */
const seihin_mei_kikaku_yoryo_options: Ref<Array<SelectsBase>> = ref<Array<SelectsBase>>([
  emptySelect,
])

/** 入力項目最大文字数 */
enum InputMaxLength {
  /** 患者ID */
  MAX_LENGTH_KNJJH_ID = 20,
  /** 処方元医療機関名 */
  MAX_LENGTH_SHOHO_MOTO_IRYOKIKAN_MEI = 100,
  /** 処方元医療機関DCFコード */
  MAX_LENGTH_SHOHO_MOTO_DCF_COD = 9,
  /** 診療科名 */
  MAX_LENGTH_SHINRYOKA_MEI = 40,
  /** 医師名 */
  MAX_LENGTH_ISHI_MEI = 40,
  /** 数量 */
  MAX_LENGTH_TOYO_VIAL_COUNT = 9,
  /** 依頼元への連絡 */
  MAX_LENGTH_IRAISAKIHENO_RENRAKU = 256,
  /** 納品先得意先コード */
  MAX_LENGTH_TOK_COD = 7,
  /** スズケン支店・担当者名 */
  MAX_LENGTH_SHITEN_TANTO_MEI = 100,
  /** 電話番号 */
  MAX_LENGTH_TOK_TEL_NO = 15,
  /** FAX番号 */
  MAX_LENGTH_TOK_FAX_NO = 15,
  /** エンドユーザー施設名 */
  MAX_LENGTH_ENDOYUZA_SHISETSU_MEI = 100,
  /** 補足 */
  MAX_LENGTH_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU = 100,
  /** 備考1 */
  MAX_LENGTH_BIKO1 = 256,
  /** 備考2 */
  MAX_LENGTH_BIKO2 = 256,
  /** 備考3 */
  MAX_LENGTH_BIKO3 = 256,
  /** 備考4 */
  MAX_LENGTH_BIKO4 = 256,
  /** 備考5 */
  MAX_LENGTH_BIKO5 = 256
}

/** 初期表示時 */
onMounted(async (): Promise<void> => {
  // cookieから企画IDリストを取得
  const jwtPayload = getAuth().split('.')[1]
  const jwtPayloadJson = decodeBase64Url(jwtPayload)
  const jwtList = JSON.parse(jwtPayloadJson)
  authProjectIds.value = jwtList.projectId ? String(jwtList.projectId).split(',') : []

  // cookieからリクエストパラメータNを取得
  const requestPrameterN  = getRequestParameterN() ? JSON.parse(decodeBase64Url(getRequestParameterN())) : ''
  // モード値を取得
  currentMode.value = requestPrameterN ? Number(requestPrameterN.mode) : registerMode

  // 入力可否制御取得APIを呼び出す
  await getInputControl()

  // 閲覧モードで開いた場合、納品可否明細情報を初期表示
  if (currentMode.value === viewMode) {
    // 納品可否判断情報内部IDを取得
    nohinkahiJohoId.value = requestPrameterN.nohinkahiJohoId
    // 納品可否初期表示APIを呼び出す
    await getDeliveryRequestSearch()
  } else {
    // 閲覧モード以外で開いた場合、メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示する
    confirmRequired.value = true
  }

  // 企画名一覧取得、プルダウンリスト作成
  await getProjectNames()
  // 企画IDが空でない場合、製品名/規格/容量取得、プルダウンリスト作成
  if (kikaku_id_options_def.value !== '') {
      await getDrug()
  }
})

onUnmounted(() => {
  confirmRequired.value = false 
})

// 入力フィルター
/** 入力項目．患者ID　入力フィルター */ 
const onInputfilterKnjjhId = (val: string) => {
  // 半角英数字記号カナのみを残す
  knjjh_id_options_def.value = val.replace(/[^0-9A-Za-z\uFF61-\uFF9F#_-]/g, '')
}
/** 入力項目．納品先得意先コード　入力フィルター */ 
const onInputfilterTokRykMeiKj = (val: string) => {
  // 半角英数字のみを残す
  tok_cod_options_def.value = val.replace(/[^\x20-\x7E]/g, '')
}
/** 入力項目．電話番号　入力フィルター */ 
const onInputfilterToTokTelNo = (val: string) => {
  // 半角数字ハイフンのみを残す
  tok_tel_no_options_def.value = val.replace(/[^0-9-]/g, '')
}
/**  入力項目．FAX番号　入力フィルター */ 
const onInputfilterToTokFaxNo = (val: string) => {
  // 半角数字ハイフンのみを残す
  tok_fax_no_options_def.value = val.replace(/[^0-9-]/g, '')
}
/** 入力項目．注文数　入力フィルター */ 
const onInputfilterToToyoVialCount = (val: string) => {
  // 半角英数字のみを残す
  toyo_vial_count_options_def.value = val.replace(/[^0-9]/g, '')
}

// 項目チェック
/** 必須項目チェック */
const requireRule = (fieldName: string) => {
  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  return (value: string) => {
      return !!value || messageList.E000001.replace('{0}', fieldName)
  }
  
}
/** 1以上の整数チェック */
const positiveIntegerRule = (val: string) => {
   // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  return !(parseInt(val, 10) < 1) || messageList.E000023.replace('{0}', '1以上の整数')
}
/** 半角数字のみチェック */
const onlyHalfWidthNumberRule = (value: string) => {
  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  if (!value) return true
  return /^[0-9]+$/.test(value) || messageList.E000023.replace('{0}', '半角数字のみ')
}
/** 半角数字ハイフンのみチェック */
const onlyHalfWidthNumberHyphenRule = (value: string) => {
  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  if (!value) return true
  return /^[0-9-]+$/.test(value) || messageList.E000023.replace('{0}', '半角数字とハイフンのみ')
}
/** 半角のみチェック */
const onlyHalfWidthAlphaNumRule = (value: string) => {
  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  if (!value) return true
  return /^[\x20-\x7E]+$/.test(value) || messageList.E000023.replace('{0}', '半角のみ')
}
/** 半角英数字_-のみチェック */
const onlyHalfWidthAlphaNumHyphenUnderscoreRule = (value: string) => {
  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return true
  }
  if (!value) return true
  return /^[0-9A-Za-z\uFF61-\uFF9F#_-]+$/.test(value) || messageList.E000023.replace('{0}', '半角英数字_(アンダースコア)-(ハイフン)#(シャープ)のみ')
}
/** 納品予定日(希望納期)入力チェック */
function kiboShohoYoteiYmdRule() {
  // エラーフラグとエラーメッセージを初期化
  kiboShohoYoteiYmdErrorFlg.value = false
  kibo_shoho_yotei_ymd_error_message.value =''

  // 閲覧モードの場合はチェックしない
  if (currentMode.value === viewMode) {
    return
  }
  // 入力不可の場合はチェックしない
  if (!isInputEnabled(DeliveryRequestKomokuId.KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD)) {
    return
  }
  // 初回フォーカス後チェック処理を行う
  if (kiboShohoYoteiYmdFirstFocusFlg.value) {
    if (kibo_shoho_yotei_ymd_options_def.value === null || kibo_shoho_yotei_ymd_options_def.value === ''){
      kiboShohoYoteiYmdErrorFlg.value = true
      kibo_shoho_yotei_ymd_error_message.value = messageList.E000001.replace('{0}', '納品予定日(希望納期)')
    }
  }
}

/** 納品予定日(希望納期)フォーカスフラグをオンにする */
const onKiboShohoYoteiYmdFirstFocusFlg = () => {
  kiboShohoYoteiYmdFirstFocusFlg.value = true
}

/** 入力項目バリデーションチェック */
const validateCheck: () => Promise<void> = async () => {
  // バリデーションチェック
  const { valid }: { valid: boolean } = await form.value?.validate()

  // 納品予定日（希望納期） バリデーションチェック
  // 初回フォーカス済みに設定
  onKiboShohoYoteiYmdFirstFocusFlg()
  // チェック実施
  kiboShohoYoteiYmdRule()

  if (valid && !kiboShohoYoteiYmdErrorFlg.value) {
    // チェックOKの場合、得意先名を取得する
    await getTokMei()
  }
}

/** 閲覧モード・修正モードを切り替える */
const switchModeViewAndUpdate: () => void = () => {
  // 納品可否判断結果が「差し戻し」の場合のみ閲覧モード・修正モードを切り替える
  if (nohinKahiHandanKekka.value === '2') {
    if (currentMode.value !== viewMode && currentMode.value !== updateMode) {
      return
    }
    if (currentMode.value === viewMode) {
      // 納品予定日(希望納期)を初回フォーカス済みに設定
      onKiboShohoYoteiYmdFirstFocusFlg()
      // 閲覧モードから修正モードに切り替え
      currentMode.value = updateMode
      // メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示する
      confirmRequired.value = true
    }
    else if (currentMode.value === updateMode) {
      // 修正モードから閲覧モードに切り替え（確認ダイアログを開く）
      // 確認ダイアログでOKが押下された場合は、処方元情報を再取得する
      discardConfirmDialogFlg.value = true
    }
  }
}

/** 納品可否依頼一覧画面へ戻る(確認ダイアログあり) */
const toDeliveryRequestListDialog: () => void = () => {
  if (currentMode.value === viewMode) {
    // 閲覧モードの場合、納品可否依頼一覧画面に遷移
    toDeliveryRequestList()
  } else {
    // 依頼入力または修正モードの場合、破棄確認ダイアログを表示
    moveListDialogFlg.value = true
    discardConfirmDialogFlg.value = true
  }
}

/** 納品可否依頼一覧画面へ戻る */
const toDeliveryRequestList: () => void = () => {
  clearInputInfo()
  router.push({ name: DeliveryRequestList })
}

/** 
 * 入力内容を初期化する
 */
const clearInputInfo: () => void = () => {
  // バリデーションチェックをリセット
  form.value?.reset()
  // 納品予定日(希望納期)フォーカスフラグをオフ
  kiboShohoYoteiYmdFirstFocusFlg.value = false

  // 全項目空文字に設定
  kikaku_id_options_def.value = ''
  knjjh_id_options_def.value = ''
  shokai_or_nikaime_def.value = ''
  shokaiOrNikaimeKbn.value = ''
  shoho_moto_irokikan_mei_options_def.value = ''
  shoho_moto_dcf_cod_options_def.value = ''
  shinryoka_mei_options_def.value = ''
  ishi_mei_options_def.value = ''
  nb_syhcd_new_options_def.value = ''
  jan_cd_options_def.value = ''
  seihin_mei_options_def.value = ''
  kikaku_yoryo_options_def.value = ''
  seihin_mei_kikaku_yoryo_options_def.value = ''
  toyo_vial_count_options_def.value = ''
  juhachu_ymd_options_def.value = ''
  kibo_shoho_yotei_ymd_options_def.value = ''
  toyo_yotei_ymd_options_def.value = ''
  iraisakiheno_renraku_options_def.value = ''
  tok_cod_options_def.value = ''
  shiten_tanto_mei_options_def.value = ''
  tok_tel_no_options_def.value = ''
  tok_fax_no_options_def.value = ''
  endoyuza_shisetsu_mei_options_def.value = ''
  nohin_kahi_handan_kekka_hosoku_options_def.value = ''
  biko1_options_def.value = ''
  biko2_options_def.value = ''
  biko3_options_def.value = ''
  biko4_options_def.value = ''
  biko5_options_def.value = ''
}

/**
 * 企画名一覧取得
 */
const getProjectNames: () => Promise<void> = async () => {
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
  kikaku_options.value = [emptySelect].concat(
      res.lst_kkk_inf.filter((x) => authProjectIds.value.includes(x.kkk_no)).map((x) => {
        return { title: x.kkk_nm.slice(0, 80), value: x.kkk_no }  
      })
    )
}

/**
 * 製品名/規格/容量取得
 */
const getDrug: () => Promise<void> = async () => {
  // 企画IDの値が空の場合
  if (kikaku_id_options_def.value === null || kikaku_id_options_def.value === '') {
    seihin_mei_kikaku_yoryo_options.value =  [emptySelect].concat()
    seihin_mei_kikaku_yoryo_options_def.value = ''
    return
  }

  // リクエストを設定
  const request: GetDrugRequest = {
    pre_kikaku_id: kikaku_id_options_def.value
  }

  // 薬剤名・規格/容量取得APIを呼び出す。
  const res: GetDrugResponse = (await getDrugApi.get(
    request
  )) as GetDrugResponse

  if (res.nb_err_cod !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合
      // 検索結果が取得できない場合、プルダウンの中身を空にして、スナックバーを表示する
      seihin_mei_kikaku_yoryo_options.value =  [emptySelect].concat()
      seihin_mei_kikaku_yoryo_options_def.value = ''
      snackbar!.value.show(messageList.E000017)
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合
      // 検索結果が取得できない場合、プルダウンの中身を空にして、スナックバーを表示する
      seihin_mei_kikaku_yoryo_options.value =  [emptySelect].concat()
      seihin_mei_kikaku_yoryo_options_def.value = ''
      snackbar!.value.show(messageList.E000017)
    }
    return
  }

  // 取得結果をプルダウンリストに設定
  seihin_mei_kikaku_yoryo_options.value = [emptySelect].concat(
      res.lst_yaku_inf.map((x) => {
        const yakuInfJson = creatDrugValue(x.syh_nm, x.syh_cap, x.naibu_syh_cod, x.jan_cod)
        return { title: `${x.syh_nm}/${x.syh_cap}`.slice(0, 131), value: yakuInfJson}
      })
    )

  // 製品名/規格/容量の値が空でない場合、設定したプルダウンリスト内に保持している値と一致する選択肢が存在するか確認。
  const valMatchFlag: Ref<boolean> = ref(false)
  if (seihin_mei_kikaku_yoryo_options_def.value !== '') {
    for(const item of seihin_mei_kikaku_yoryo_options.value) {
      if (item.value === seihin_mei_kikaku_yoryo_options_def.value) {
        valMatchFlag.value = true
      }
    }
    // 一致する選択肢が存在しない場合、値を空にする
    if(!valMatchFlag.value)  {
      seihin_mei_kikaku_yoryo_options_def.value = ''
    }
  }
}

/** 
 * 納品可否初期表示
 */
const getDeliveryRequestSearch: () => Promise<void> = async () => {
  // 閲覧モードに設定 (修正モードから切り替え時の考慮)
  currentMode.value = viewMode
  // メニューでの画面遷移をした際に「入力内容の破棄確認メッセージ」を表示しない
  confirmRequired.value = false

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
    } else if (res.nb_err_cod === '404') {
      // 検索結果が取得できない場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000048.replace('{0}', '納品可否明細情報'))
    }
    return
  }

  //取得データを設定する
  // 企画IDを設定
  kikaku_id_options_def.value = res.kikaku_id ? res.kikaku_id : ''
  // 患者IDを設定
  knjjh_id_options_def.value = res.knjjh_id ? res.knjjh_id.slice(0, InputMaxLength.MAX_LENGTH_KNJJH_ID) : ''
  // 処方元医療機関名を設定
  shoho_moto_irokikan_mei_options_def.value = res.shoho_moto_iryokikan_name ? res.shoho_moto_iryokikan_name.slice(0, InputMaxLength.MAX_LENGTH_SHOHO_MOTO_IRYOKIKAN_MEI) : ''
  // 処方元医療機関DCFコードを設定
  shoho_moto_dcf_cod_options_def.value = res.shoho_moto_dcf_cod ? res.shoho_moto_dcf_cod.slice(0, InputMaxLength.MAX_LENGTH_SHOHO_MOTO_DCF_COD) : ''
  // 診療科名を設定
  shinryoka_mei_options_def.value = res.shinryoka_mei ? res.shinryoka_mei.slice(0, InputMaxLength.MAX_LENGTH_SHINRYOKA_MEI) : ''
  // 医師名を設定
  ishi_mei_options_def.value = res.ishi_mei ? res.ishi_mei.slice(0, InputMaxLength.MAX_LENGTH_ISHI_MEI) : ''
  // 製品名/規格/容量を設定
  seihin_mei_kikaku_yoryo_options_def.value = creatDrugValue(res.seihin_mei, res.kikaku_yoryo, res.nb_syhcd_new, res.jan_cod)
  // 注文数を設定
  toyo_vial_count_options_def.value = res.toyo_vial_count ? res.toyo_vial_count.slice(0, InputMaxLength.MAX_LENGTH_TOYO_VIAL_COUNT) : ''
  // 受発注日を設定
  juhachu_ymd_options_def.value = res.juhachu_ymd ? res.juhachu_ymd.slice(0, 10).replace(/\//g, '') : ''
  // 納品予定日(希望納期)を設定
  kibo_shoho_yotei_ymd_options_def.value = res.kibo_shoho_yotei_ymd ? res.kibo_shoho_yotei_ymd.slice(0, 10).replace(/\//g, '') : ''
  // 投与(処方)予定日を設定
  toyo_yotei_ymd_options_def.value = res.toyo_yotei_ymd ? res.toyo_yotei_ymd.slice(0, 10).replace(/\//g, '') : ''
  // 依頼先への連絡を設定
  iraisakiheno_renraku_options_def.value = res.iraisakiheno_renraku ? res.iraisakiheno_renraku.slice(0, InputMaxLength.MAX_LENGTH_IRAISAKIHENO_RENRAKU) : ''
  // 納品先得意先コードを設定
  tok_cod_options_def.value = res.tok_cod ? res.tok_cod.slice(0, InputMaxLength.MAX_LENGTH_TOK_COD) : ''
  // スズケン支店・担当者名を設定
  shiten_tanto_mei_options_def.value = res.shiten_tanto_mei ? res.shiten_tanto_mei.slice(0, InputMaxLength.MAX_LENGTH_SHITEN_TANTO_MEI) : ''
  // 電話番号を設定
  tok_tel_no_options_def.value = res.tok_tel_no ? res.tok_tel_no.slice(0, InputMaxLength.MAX_LENGTH_TOK_TEL_NO) : ''
  // FAX番号を設定
  tok_fax_no_options_def.value = res.tok_fax_no ? res.tok_fax_no.slice(0, InputMaxLength.MAX_LENGTH_TOK_FAX_NO) : ''
  // エンドユーザー施設名を設定
  endoyuza_shisetsu_mei_options_def.value = res.endoyuza_shisetsu_mei ? res.endoyuza_shisetsu_mei.slice(0, InputMaxLength.MAX_LENGTH_ENDOYUZA_SHISETSU_MEI) : ''
  // 可否判断における補足を設定
  nohin_kahi_handan_kekka_hosoku_options_def.value = res.nohin_kahi_handan_kekka_hosoku ? res.nohin_kahi_handan_kekka_hosoku.slice(0, InputMaxLength.MAX_LENGTH_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU) : ''
  // 備考1を設定
  biko1_options_def.value = res.biko1 ? res.biko1.slice(0, InputMaxLength.MAX_LENGTH_BIKO1) : ''
  // 備考2を設定
  biko2_options_def.value = res.biko2 ? res.biko2.slice(0, InputMaxLength.MAX_LENGTH_BIKO2) : ''
  // 備考3を設定
  biko3_options_def.value = res.biko3 ? res.biko3.slice(0, InputMaxLength.MAX_LENGTH_BIKO3) : ''
  // 備考4を設定
  biko4_options_def.value = res.biko4 ? res.biko4.slice(0, InputMaxLength.MAX_LENGTH_BIKO4) : ''
  // 備考5を設定
  biko5_options_def.value = res.biko5 ? res.biko5.slice(0, InputMaxLength.MAX_LENGTH_BIKO5) : ''
  // 納品可否判断結果
  nohinKahiHandanKekka.value = res.nouhin_kahi_cd ? res.nouhin_kahi_cd : ''

  // 納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す
  await patientIdSearchChange()

  // 入力不可の項目は値をクリア
  changeInputEnabledClear()
}

/**
 * 納品先得意先取得
 */
const getTokMei: () => Promise<void> = async () => {
  // リクエストを作成
  const request: GetDeliveryCustomerRequest = {
    tok_cod: tok_cod_options_def.value,
  }

  // 納品先得意先取得APIを呼び出す。
  const res: GetDeliveryCustomerResponse = (await getDeliveryCustomerApi.get(
    request
  )) as GetDeliveryCustomerResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400' || res.nb_err_cod === '404') {
      // 得意先名が取得できない場合、得意先コード入力エラー時ダイアログを表示する。
      tocCodInputErrorDialogFlg.value = true
    }
    return
  }

  // 取得データを設定する
  // 確認ダイアログ用：得意先コードを設定
  confirm_dialog_tok_cod.value = tok_cod_options_def.value
  // 確認ダイアログ用：得意先名を設定
  confirm_dialog_tok_mei.value = res.tok_ryk_mei_kj
  // 確認ダイアログ用：支店名・社員名を設定
  confirm_dialog_stn_syn_mei.value = shiten_tanto_mei_options_def.value

  // 確認ダイアログを表示
  actionConfirmDialog.value = true
}

/**
 * 納品可否依頼入力
 */
const createDeliveryRequest: () => Promise<void> = async () => {
  // リクエストを設定
  const request: CreateDeliveryRequestRequest = {
    kikaku_id: kikaku_id_options_def.value,
    knjjh_id: knjjh_id_options_def.value,
    shoho_moto_iryokikan_mei: shoho_moto_irokikan_mei_options_def.value,
    shoho_moto_dcf_cod: shoho_moto_dcf_cod_options_def.value,
    shinryoka_mei: shinryoka_mei_options_def.value,
    ishi_mei: ishi_mei_options_def.value,
    nb_syhcd_new: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).naibu_syh_cod,
    jan_cod: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).jan_cod,
    seihin_mei: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).syh_nm,
    kikaku_yoryo: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).syh_cap,
    toyo_vial_count: toyo_vial_count_options_def.value,
    juhachu_ymd: juhachu_ymd_options_def.value === null ? '' : juhachu_ymd_options_def.value,
    kibo_shoho_yotei_ymd: kibo_shoho_yotei_ymd_options_def.value === null ? '' : kibo_shoho_yotei_ymd_options_def.value,
    toyo_yotei_ymd: toyo_yotei_ymd_options_def.value === null ? '' : toyo_yotei_ymd_options_def.value,
    tok_cod: tok_cod_options_def.value,
    shiten_tanto_mei: shiten_tanto_mei_options_def.value,
    tok_tel_no: tok_tel_no_options_def.value,
    tok_fax_no: tok_fax_no_options_def.value,
    endoyuza_shisetsu_mei: endoyuza_shisetsu_mei_options_def.value,
    nohin_kahi_handan_kekka_hosoku: nohin_kahi_handan_kekka_hosoku_options_def.value,
    biko1: biko1_options_def.value,
    biko2: biko2_options_def.value,
    biko3: biko3_options_def.value,
    biko4: biko4_options_def.value,
    biko5: biko5_options_def.value,
    shokai_or_nikaime_kbn: shokaiOrNikaimeKbn.value,
  }

  // 納品可否依頼入力APIを呼び出す。
  const res: CreateDeliveryRequestResponse = (await createDeliveryRequestApi.post(
    request
  )) as CreateDeliveryRequestResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '依頼'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '依頼'))
    } else if (res.nb_err_cod === '4041') {
      // エラーコード4041の場合、患者IDの下部にエラーメッセージを表示する
      knjjhIdErrorFlg.value = true
      knjjh_id_error_message.value = messageList.E000019.replace('{0}', '患者ID').replace('{1}', '該当のメーカー・製品')
    } else if (res.nb_err_cod === '4042') {
      tokRykMeiKjErrorMessageFlg.value = true
      tok_ryk_mei_kj_error_message.value = messageList.E000019.replace('{0}', '納品先得意先コード').replace('{1}', 'スズケン得意先マスタ')
    } else if (res.nb_err_cod === '4043'){
      snackbar!.value.show(messageList.E000049.replace('{0}','依頼'))
    }
    return
  }

  // 完了ダイアログを表示
  actionCompleteDialog.value = true
}

/**
 * 納品可否依頼内容修正
 */
const updateDeliveryRequest: () => Promise<void> = async () => {
  // リクエストを設定
  const request: UpdateDeliveryRequestRequest = {
    nohinkahi_joho_id: nohinkahiJohoId.value,
    shoho_moto_iryokikan_mei: shoho_moto_irokikan_mei_options_def.value,
    shoho_moto_dcf_cod: shoho_moto_dcf_cod_options_def.value,
    shinryoka_mei: shinryoka_mei_options_def.value,
    ishi_mei: ishi_mei_options_def.value,
    nb_syhcd_new: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).naibu_syh_cod,
    jan_cod: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).jan_cod,
    seihin_mei: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).syh_nm,
    kikaku_yoryo: seihin_mei_kikaku_yoryo_options_def.value === '' ? '' : JSON.parse(seihin_mei_kikaku_yoryo_options_def.value).syh_cap,
    toyo_vial_count: toyo_vial_count_options_def.value,
    juhachu_ymd: juhachu_ymd_options_def.value === null ? '' : juhachu_ymd_options_def.value,
    kibo_shoho_yotei_ymd: kibo_shoho_yotei_ymd_options_def.value === null ? '' : kibo_shoho_yotei_ymd_options_def.value,
    toyo_yotei_ymd: toyo_yotei_ymd_options_def.value === null ? '' : toyo_yotei_ymd_options_def.value,
    tok_cod: tok_cod_options_def.value,
    shiten_tanto_mei: shiten_tanto_mei_options_def.value,
    tok_tel_no: tok_tel_no_options_def.value,
    tok_fax_no: tok_fax_no_options_def.value,
    endoyuza_shisetsu_mei: endoyuza_shisetsu_mei_options_def.value,
    nohin_kahi_handan_kekka_hosoku: nohin_kahi_handan_kekka_hosoku_options_def.value,
    biko1: biko1_options_def.value,
    biko2: biko2_options_def.value,
    biko3: biko3_options_def.value,
    biko4: biko4_options_def.value,
    biko5: biko5_options_def.value,
    shokai_or_nikaime_kbn: shokaiOrNikaimeKbn.value,
  }

  // 納品可否依頼内容修正APIを呼び出す。
  const res: UpdateDeliveryRequestResponse = (await updateDeliveryRequestApi.post(
    request
  )) as UpdateDeliveryRequestResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '依頼'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '依頼'))
    } else if (res.nb_err_cod === '4041') {
      // エラーコード4041の場合、患者IDの下部にエラーメッセージを表示する
      knjjhIdErrorFlg.value = true
      knjjh_id_error_message.value = messageList.E000019.replace('{0}', '患者ID').replace('{1}', '該当のメーカー・製品')
    } else if (res.nb_err_cod === '4042') {
      tokRykMeiKjErrorMessageFlg.value = true
      tok_ryk_mei_kj_error_message.value = messageList.E000019.replace('{0}', '納品先得意先コード').replace('{1}', 'スズケン得意先マスタ')
    }
      return
  }

  // 完了ダイアログを表示
  actionCompleteDialog.value = true
}

/**
 * 納品可否削除
 */
const deleteDeliveryRequest: () => Promise<void> = async () => {
  // リクエストを設定
  const request: DeleteDeliveryRequestRequest = {
    nohinkahi_joho_id: nohinkahiJohoId.value
  }

  // 納品可否削除APIを呼び出す。
  const res: DeleteDeliveryRequestResponse = (await deleteDeliveryRequestApi.post(
    request
  )) as DeleteDeliveryRequestResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '削除'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000021.replace('{0}', '削除'))
    } 
    return
  }

  // 完了ダイアログを表示
  actionCompleteDialog.value = true
}

/** 
 * 納品可否明細(納品可否依頼入力)検索
 */
const patientIdSearch: () => Promise<void> = async () => {
  // バリデーションチェック
  const items = form.value?.items || []
  if (kikaku_id_options_def.value === null || kikaku_id_options_def.value === '' || knjjh_id_options_def.value === null || knjjh_id_options_def.value === '') {
    const kikakuRefTarget = items.find((item: any) => item.id === "kikakuRef")
    const knjjhIdRefTarget = items.find((item: any) => item.id === "knjjhIdRef")
    await kikakuRefTarget.validate()
    await knjjhIdRefTarget.validate()
    return
  }

  // リクエストを設定
  const request: GetPatientIdSearchRequest = {
    kanja_id: knjjh_id_options_def.value,
    kikaku_id: kikaku_id_options_def.value,
  }

  // 納品可否明細(納品可否依頼入力)検索APIを呼び出す。
  const res: GetPatientIdSearchResponse = (await getPatientIdSearchApi.get(
    request
  )) as GetPatientIdSearchResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000047.replace('{0}', '患者ID情報'))
    } else if (res.nb_err_cod === '404') {
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000047.replace('{0}', '患者ID情報'))
    } 
    return
  }

  //取得データを設定する
  // 処方元医療機関名を設定
  shoho_moto_irokikan_mei_options_def.value = shoho_moto_irokikan_mei_options_def.value === '' ? (res.nohin_inf[0].nohin_iryo_nm ? res.nohin_inf[0].nohin_iryo_nm.slice(0, InputMaxLength.MAX_LENGTH_SHOHO_MOTO_IRYOKIKAN_MEI) : '') : shoho_moto_irokikan_mei_options_def.value
  // 処方元医療機関DCFコードを設定
  shoho_moto_dcf_cod_options_def.value = shoho_moto_dcf_cod_options_def.value === '' ? (res.nohin_inf[0].nohin_iryo_cod ? res.nohin_inf[0].nohin_iryo_cod.slice(0, InputMaxLength.MAX_LENGTH_SHOHO_MOTO_DCF_COD) : '') : shoho_moto_dcf_cod_options_def.value
  // 診療科名を設定
  shinryoka_mei_options_def.value = shinryoka_mei_options_def.value === '' ? (res.nohin_inf[0].nohin_shinryo_nm ? res.nohin_inf[0].nohin_shinryo_nm.slice(0, InputMaxLength.MAX_LENGTH_SHINRYOKA_MEI) : '') : shinryoka_mei_options_def.value
  // 医師名を設定
  ishi_mei_options_def.value = ishi_mei_options_def.value === '' ? (res.nohin_inf[0].nohin_ishi_nm ? res.nohin_inf[0].nohin_ishi_nm.slice(0, InputMaxLength.MAX_LENGTH_ISHI_MEI) : '') : ishi_mei_options_def.value
  // 製品名/規格/容量を設定
  seihin_mei_kikaku_yoryo_options_def.value = seihin_mei_kikaku_yoryo_options_def.value === '' ? creatDrugValue(res.nohin_inf[0].nohin_yaku_nm, res.nohin_inf[0].nohin_kkk_ryo, res.nohin_inf[0].nb_sycd_new, res.nohin_inf[0].jan_cod) : seihin_mei_kikaku_yoryo_options_def.value
  // 納品先得意先コードを設定
  tok_cod_options_def.value = tok_cod_options_def.value === '' ? (res.nohin_inf[0].nohin_tokui_cod ? res.nohin_inf[0].nohin_tokui_cod.slice(0, InputMaxLength.MAX_LENGTH_TOK_COD) : '') : tok_cod_options_def.value
  // スズケン支店・担当者名を設定
  shiten_tanto_mei_options_def.value = shiten_tanto_mei_options_def.value === '' ? (res.nohin_inf[0].nohin_shiten_tanto ? res.nohin_inf[0].nohin_shiten_tanto.slice(0, InputMaxLength.MAX_LENGTH_SHITEN_TANTO_MEI) : '') : shiten_tanto_mei_options_def.value
  // 電話番号を設定
  tok_tel_no_options_def.value = tok_tel_no_options_def.value === '' ? (res.nohin_inf[0].nohin_tokui_tel ? res.nohin_inf[0].nohin_tokui_tel.slice(0, InputMaxLength.MAX_LENGTH_TOK_TEL_NO) : '') : tok_tel_no_options_def.value
  // FAX番号を設定
  tok_fax_no_options_def.value = tok_fax_no_options_def.value === '' ? (res.nohin_inf[0].nohin_tokui_fax ? res.nohin_inf[0].nohin_tokui_fax.slice(0, InputMaxLength.MAX_LENGTH_TOK_FAX_NO) :'') : tok_fax_no_options_def.value
  // エンドユーザー施設名を設定
  endoyuza_shisetsu_mei_options_def.value = endoyuza_shisetsu_mei_options_def.value === '' ? (res.nohin_inf[0].nohin_end_nm ? res.nohin_inf[0].nohin_end_nm.slice(0, InputMaxLength.MAX_LENGTH_ENDOYUZA_SHISETSU_MEI) : '') : endoyuza_shisetsu_mei_options_def.value
  // 備考1を設定
  biko1_options_def.value = biko1_options_def.value === '' ? (res.nohin_inf[0].nohin_biko1 ? res.nohin_inf[0].nohin_biko1.slice(0, InputMaxLength.MAX_LENGTH_BIKO1) : '') : biko1_options_def.value
  // 備考2を設定
  biko2_options_def.value = biko2_options_def.value === '' ? (res.nohin_inf[0].nohin_biko2 ? res.nohin_inf[0].nohin_biko2.slice(0, InputMaxLength.MAX_LENGTH_BIKO2) : '') : biko2_options_def.value
  // 備考3を設定
  biko3_options_def.value = biko3_options_def.value === '' ? (res.nohin_inf[0].nohin_biko3 ? res.nohin_inf[0].nohin_biko3.slice(0, InputMaxLength.MAX_LENGTH_BIKO3) : '') : biko3_options_def.value
  // 備考4を設定
  biko4_options_def.value = biko4_options_def.value === '' ? (res.nohin_inf[0].nohin_biko4 ? res.nohin_inf[0].nohin_biko4.slice(0, InputMaxLength.MAX_LENGTH_BIKO4) : '') : biko4_options_def.value
  // 備考5を設定
  biko5_options_def.value = biko5_options_def.value === '' ? (res.nohin_inf[0].nohin_biko5 ? res.nohin_inf[0].nohin_biko5.slice(0, InputMaxLength.MAX_LENGTH_BIKO5) : '') : biko5_options_def.value

  // 納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す
  await patientIdSearchChange()

  // 入力不可の項目は値をクリア
  changeInputEnabledClear()
}

/** 
 * 納品可否明細(納品可否依頼入力)前回納品表示 
 */
const patientIdSearchChange: () => Promise<void> = async () => {
  // バリエーションチェック
  if (kikaku_id_options_def.value === null || kikaku_id_options_def.value === ''  
    || knjjh_id_options_def.value === null || knjjh_id_options_def.value ===''
    || shoho_moto_dcf_cod_options_def.value === null || shoho_moto_dcf_cod_options_def.value ===''
    || tok_cod_options_def.value === null || tok_cod_options_def.value === '') {
      // 企画ID、患者ID、処方元医療機関DCFコード、納品先得意先コードが空の場合、処理を行わない。
      // 初回判断を未設定
      shokai_or_nikaime_def.value = '初回'
      // 初回or2回目区分を未設定
      shokaiOrNikaimeKbn.value = '1'
      return
    }
  
  // リクエストを設定
  const request: GetPatientIdSearchChangeRequest = {
    kanja_id: knjjh_id_options_def.value,
    kikaku_id: kikaku_id_options_def.value,
    tokui_cod: tok_cod_options_def.value,
    syoho_cod: shoho_moto_dcf_cod_options_def.value,
  }
  
  // 納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す。
  const res: GetPatientIdSearchChangeResponse = (await getPatientIdSearchChangeApi.get(
    request
  )) as GetPatientIdSearchChangeResponse

  if (res.nb_err_cod.toString() !== '200') {
    // ネットワーク関連エラー
    snackbar!.value.showIfNetworkError(res.nb_err_cod)
    if (res.nb_err_cod === '400') {
      // 初回判断を未設定
      shokai_or_nikaime_def.value = '初回'
      // 初回or2回目区分を未設定
      shokaiOrNikaimeKbn.value = '1'
      // エラーコード400の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000041)
    } else if (res.nb_err_cod === '404') {
      // 初回判断を未設定
      shokai_or_nikaime_def.value = '初回'
      // 初回or2回目区分を未設定
      shokaiOrNikaimeKbn.value = '1'
      // エラーコード404の場合、スナックバーを表示する
      snackbar!.value.show(messageList.E000041)
    } 
    return
  }

  //取得データを設定する
  // 初回判断を設定
  shokai_or_nikaime_def.value = res.status
  // 初回or2回目区分を設定　患者IDがnullならば「1：初回」、それ以外ならば「2：2回目以降」
  shokaiOrNikaimeKbn.value = res.kanja_id === null ? '1' : '2'
}

/** 
 * 入力可否制御取得 
 */
const getInputControl: () => Promise<void> = async () => {
  if (kikaku_id_options_def.value === null || kikaku_id_options_def.value === '') {
    //企画IDがnullまたは空の場合、入力制御リストを空に設定する
    inputControlList.value = []
    return
  }
  // リクエストを設定
  const request: GetInputControlRequest = {
    gamenId: 'DSN102',
    kikakuId: kikaku_id_options_def.value,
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

/**
 * 入力可否変更時値クリア
 */
const changeInputEnabledClear = () => {
  // バリデーションチェックのエラーメッセージを非表示にする
  form.value?.resetValidation()
  // 納品予定日(希望納期) の初回フォーカスをリセットする
  kiboShohoYoteiYmdFirstFocusFlg.value = false
  if (inputControlList.value.length === 0) {
    return
  }
  inputControlList.value.forEach((item, index) => {
    // 入力可否がfalse(入力不可)の場合、対象の項目の値をクリアする
    if (!item.inputEnabled) {
      switch(item.komokuId) {
        case DeliveryRequestKomokuId.KOMOKU_ID_KNJJH_ID:
          knjjh_id_options_def.value = ''
          // 患者IDが空の場合は初回判断も空にする
          shokai_or_nikaime_def.value = ''
          // 患者IDエラーメッセージ非表示
          knjjhIdErrorFlg.value = false
          knjjh_id_error_message.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_IRYOKIKAN_MEI:
          shoho_moto_irokikan_mei_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_SHOHO_MOTO_DCF_COD:
          shoho_moto_dcf_cod_options_def.value = ''
          // 処方元医療機関DCFコードが空の場合は初回判断も空にする
          shokai_or_nikaime_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_SHINRYOKA_MEI:
          shinryoka_mei_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_ISHI_MEI:
          ishi_mei_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_SEIHIN_MEI_KIKAKU_YORYO:
          seihin_mei_kikaku_yoryo_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_TOYO_VIAL_COUNT:
          toyo_vial_count_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_JUHACHU_YMD:
          juhachu_ymd_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_KIBO_SHOHO_YOTEI_YMD:
          kibo_shoho_yotei_ymd_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_TOYO_YOTEI_YMD:
          toyo_yotei_ymd_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_TOK_COD:
          tok_cod_options_def.value = ''
          // 納品先得意先コードが空の場合は初回判断も空にする
          shokai_or_nikaime_def.value = ''
          // 納品先得意先コードエラーメッセージ非表示
          tokRykMeiKjErrorMessageFlg.value = false
          tok_ryk_mei_kj_error_message.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_SHITEN_TANTO_MEI:
          shiten_tanto_mei_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_TOK_TEL_NO:
          tok_tel_no_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_TOK_FAX_NO:
          tok_fax_no_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_ENDOYUZA_SHISETSU_MEI:
          endoyuza_shisetsu_mei_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU:
          nohin_kahi_handan_kekka_hosoku_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_BIKO1:
          biko1_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_BIKO2:
          biko2_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_BIKO3:
          biko3_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_BIKO4:
          biko4_options_def.value = ''
          break
        case DeliveryRequestKomokuId.KOMOKU_ID_BIKO5:
          biko5_options_def.value = ''
          break
        default:
          break
      }
    }
  })
}

/** 入力項目．納品先得意先コード　入力フィルター  納品可否明細(納品可否依頼入力)前回納品表示  */ 
const onInputfilterTokRykMeiKjPatientIdSearchChange: (val: string) => Promise<void> = async (val: string) => {
  // 入力フィルター
  onInputfilterTokRykMeiKj(val)
  // 納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す
  await patientIdSearchChange()
}

/** 入力項目．患者ID　入力フィルター  納品可否明細(納品可否依頼入力)前回納品表示  */ 
const onInputfilterKnjjhIdPatientIdSearchChange: (val: string) => Promise<void> = async (val: string) => {
  // 入力フィルター
  onInputfilterKnjjhId(val)
  // 納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す
  await patientIdSearchChange()
}

/** 
 * 医療機関検索ダイアログで選択された情報を格納
 */
const setSearchResult: (searchResult: MedicalInfo) => void = (
  searchResult: MedicalInfo
) => {
  shoho_moto_dcf_cod_options_def.value = searchResult.pre_dcf_cod
  shoho_moto_irokikan_mei_options_def.value = searchResult.pre_nm
}

/**
 * 製品名/規格/容量value作成
 */
const creatDrugValue = (syhNm: string, syhCap: string, naibuSyhCod: string, janCod:string) => {
  if (syhNm === null || syhCap === null || naibuSyhCod === null || janCod === null 
    || syhNm === '' || syhCap === '' || naibuSyhCod === '' || janCod === '') {
      // どの項目かが空の場合は空で返す
      return ''
  }else {
    // すべて値が入っている場合はjson形式で返す
    const drugInfo: DrugInfo = {
      syh_nm: syhNm,
      syh_cap: syhCap,
      naibu_syh_cod: naibuSyhCod,
      jan_cod: janCod,
    }
    return JSON.stringify(drugInfo)
  }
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

// 項目監視
/** 納品予定日(希望納期)を監視 */
watchEffect(() => {
  kiboShohoYoteiYmdRule()
})
/** 企画IDを監視 */ 
watch(kikaku_id_options_def, (newVal) => {
  // 変更時、製品名/規格/容量プルダウン再設定
  getDrug()
  // 入力可否制御を再取得
  getInputControl()
})
/** 患者IDを監視 */
watch(knjjh_id_options_def, (newVal) => {
  // 変更時、エラーメッセージ非表示
  knjjhIdErrorFlg.value = false
  knjjh_id_error_message.value = ''
})
/** 処方元医療機関検索ダイアログ開閉フラグを監視 */
watch(medicalDcfSearchDialogFlag, (newVal) => {
  if (!newVal) {
    // 処方元医療機関検索ダイアログが閉じる時、納品可否明細(納品可否依頼入力)前回納品表示APIを呼び出す
    patientIdSearchChange()
  }
})
/** 納品先得意先コードを監視 */
watch(tok_cod_options_def, (newVal) => {
  // 変更時、エラーメッセージ非表示
  tokRykMeiKjErrorMessageFlg.value = false
  tok_ryk_mei_kj_error_message.value = ''
})
/** 入力制御リストを監視 */
watch(inputControlList, (newVal) => {
  // 入力可否変更時値クリア
  changeInputEnabledClear()
})
</script>
<style>
/** 非活性時文字を黒くする。 */
.override_disabled .v-field.v-field--disabled {
  opacity: 1 !important;
  background-color: #f6f6f6 !important;
}
</style>