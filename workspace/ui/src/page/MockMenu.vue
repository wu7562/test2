<template>
  <div class="customer_search_menu">
    <v-container fluid style="font-size: large">
      <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToPatientIdList"
            >患者ID情報新規登録（メーカー）※独自</span
          >
        </v-col>
      </v-row>
      <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToDeliveryRequestInput"
            >納品可否依頼</span
          >
        </v-col>
      </v-row>
      <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToDeliveryRequestList"
            >納品可否判断 ※独自</span
          >
        </v-col>
      </v-row>
            <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToPatientIdInput"
            >患者ID入力</span
          >
        </v-col>
      </v-row>
        <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToMedicalCaseInput"
            >症例入力</span
          >
        </v-col>
      </v-row>
      <v-row>
        <v-col class="d-flex flex-row justify-center">
          <span class="customer_code_item_a" @click="goToSPSaleAchiveList"
            >状況一覧</span
          >
        </v-col>
      </v-row>


    </v-container>
  </div>
</template>

<script setup lang="ts">
import router from '@/router'
import {
  PatientIdList,
  DeliveryRequestInput,
  DeliveryRequestList,
  SPSaleAchiveList,
  SPStatusPatientIdInput,
  SPMedicalCaseInput,
} from '@/router/names'
import {
  setAuth,
  setRequestParameterH,
  setRequestParameterN,
  setRequestParameterS,
} from '@/util/cookies'
import { createStubAuthToken } from '@/api/impl/stub/authToken'
import { registerMode } from '@/util/constant'

const PATIENT_MANUFACTURER_TOKEN = createStubAuthToken('321313213')
const DELIVERY_REQUEST_INPUT_AUTH =
  'eyAiYWxnIjogIkhTMzg0In0.eyJzdWIiOiJhZG1pbkBleGFtcGxlLmNvbSIsICJ1c2VyTmFtZSI6IjEzMjQ1MTUxMjUxMjUiLCJyb2xlIjoiNCIsICJwcm9qZWN0SWQiOiIxMTExMTEsMjIyMjIyIiwgImpvYkNvZGUiOiIxMDEiLCAidXNlcmlkIjoiYWRtaW5AZXhhbXBsZS5jb20iLCAiaWF0IjoiMTcyNzI5NTg2MiIsICJleHAiOiIxNzI3Mjk1ODYyIiwgInRva2VuX3R5cGUiOiJjb2xsYWJvLXVzZXItdG9rZW4tZ2VuZXJhdG9yIn0.BkGCtkk6K2RiWO0nDO5mdSUHJot9Fk7k-Ml-t982XIs'
const DELIVERY_REQUEST_JUDGE_AUTH =
  'eyAiYWxnIjogIkhTMzg0In0.eyJzdWIiOiJhZG1pbkBleGFtcGxlLmNvbSIsICJ1c2VyTmFtZSI6IjEzMjQ1MTUxMjUxMjUiLCJyb2xlIjoiOCIsICJwcm9qZWN0SWQiOiIxMTExMTEsMjIyMjIyIiwgImpvYkNvZGUiOiIxMDEiLCAidXNlcmlkIjoiYWRtaW5AZXhhbXBsZS5jb20iLCAiaWF0IjoiMTcyNzI5NTg2MiIsICJleHAiOiIxNzI3Mjk1ODYyIiwgInRva2VuX3R5cGUiOiJjb2xsYWJvLXVzZXItdG9rZW4tZ2VuZXJhdG9yIn0.njpoT2f1WhuKV9_O7UhTrAhVa8X1giQvgpD6Gmh2LS4'

const encodeBase64Url = (value: string): string => {
  const utf8Bytes = new TextEncoder().encode(value)
  const base64String = btoa(String.fromCharCode(...utf8Bytes))
  return base64String.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')
}

const encodePayload = (payload: Record<string, string | number | boolean>): string =>
  encodeBase64Url(JSON.stringify(payload))

const deliveryRequestInputParameter = encodePayload({
  mode: registerMode,
  nohinkahiJohoId: '',
  nouhinKahiCd: '',
  kikakuNm: '',
})

const patientIdInputPayload = {
  dpy_bno: '105',
  dpy_kno_gb: '123',
  dpy_no: '1234599',
  dpy_lno: '12345',
  dpy_ymd: '20250701',
  dpy_uriage_ymd: '20250701',
}
const patientIdInputParameter = encodePayload(patientIdInputPayload)

const medicalCaseInputPayload = {
  nohinkahi_joho_id: '6',
}
const medicalCaseInputParameter = encodePayload(medicalCaseInputPayload)

const goToPatientIdList = () => {
  setAuth(PATIENT_MANUFACTURER_TOKEN)
  router.push({ name: PatientIdList })
}

const goToDeliveryRequestInput = () => {
  setAuth(DELIVERY_REQUEST_INPUT_AUTH)
  setRequestParameterN(deliveryRequestInputParameter)
  router.push({ name: DeliveryRequestInput })
}

const goToDeliveryRequestList = () => {
  setAuth(DELIVERY_REQUEST_JUDGE_AUTH)
  router.push({ name: DeliveryRequestList })
}

const goToSPSaleAchiveList = () => {
  router.push({ name: SPSaleAchiveList })
}

const goToPatientIdInput = () => {
  setAuth(DELIVERY_REQUEST_INPUT_AUTH)
  setRequestParameterH(patientIdInputParameter)
  router.push({ name: SPStatusPatientIdInput })
}

const goToMedicalCaseInput = () => {
  setAuth(DELIVERY_REQUEST_INPUT_AUTH)
  setRequestParameterS(medicalCaseInputParameter)
  router.push({ name: SPMedicalCaseInput })
}
</script>
