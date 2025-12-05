/**
 * main.ts
 *
 * Bootstraps Vuetify and other plugins then mounts the App`
 */

// Components
import App from './App.vue'

// Composables
import { createApp } from 'vue'

// Plugins
import { registerPlugins } from '@/plugins'

// CSS
import './styles/style.css'

// DI
import {
  loginKey,
  loginMessageKey,
  passwordFirstTimeKey,
  passwordKey,
  getCompanyKey,
  searchCustomerKey,
  customerKey,
  mailNotificationKey,
  dueDateKey,
  getPrescriptionSearchKey,
  prescriptionUpdateKey,
  getMedicalDcfSearchKey,
  getDcfSearchKey,
  getPrefectureKey,
  getPrescriptionListKey,
  getSalesDepartmentKey,
  getBranchesKey,
  getSectionsKey,
  getAssigneesKey,
  getProjectNamesKey,
  getPrescriptionListSearchKey,
  getPrescriptionListCsvKey,
  getPrescriptionStatusListKey,
  getPrescriptionStatusListCsvKey,
  getSystemSettingsKey,
  getPatientListKey,
  getPatientListSearchKey,
  getPatientListCsvKey,
  getPatientSearchKey,
  getMakerKey,
  getMedicineKey,
  getDrugKey,
  getDeliveryRequestListKey,
  getDeliveryCustomerKey,
  getDeliveryRequestInitKey,
  createDeliveryRequestKey,
  updateDeliveryRequestKey,
  deleteDeliveryRequestKey,
  decideDeliveryRequestKey,
  getPatientIdSearchKey,
  getPatientIdSearchChangeKey,
  getSPOrderListCsvKey,
  getSPOrderSearchKey,
  getStatusListInitKey,
  getStatusListSearchKey,
  getStatusListCsvKey,
  getCancelReturnInitKey,
  RegistCancelReturnKey,
  getSPMedicalCaseInitKey,
  updateMedicalCaseKey,
  registMedicalCaseKey,
  spStatusPatientIdInputInitKey,
  ConnectionCandidatesKey,
  spStatusPatientIdInputKey,
  getNohinKahiHandanKey,
  patientUpdateKey,
  patientRegistKey,
  patientDeleteKey,
  getPatientIdDetailKey,
  updatePatientKey,
  getInputControlKey,
  getSexKey,
} from './util/keys'
import { LoginImpl } from './api/impl/login'
import { LoginMessageImpl } from './api/impl/loginMessage'
import { PasswordFirstTimeImpl } from './api/impl/passwordFirstTime'
import { PasswordImpl } from './api/impl/password'
import { SearchCustomerImpl } from './api/impl/searchCustomer'
import { GetCustomerImpl } from './api/impl/customer'
import { MailNotificationImpl } from './api/impl/mailNotification'
import { DueDateImpl } from './api/impl/dueDate'
import { PrescriptionUpdateImpl } from './api/impl/prescriptionUpdate'
import { GetDcfSearchImpl } from './api/impl/getDcfSearch'
import { GetMedicalDcfSearchImpl } from './api/impl/getMedicalDcfSearch'
import { GetPrefectureImpl } from './api/impl/getPrefecture'
import { GetCompanyImpl } from './api/impl/getCompany'
import { GetSalesDepartmentImpl } from './api/impl/getSalesDepartment'
import { GetBranchesImpl } from './api/impl/getBranches'
import { GetSectionsImpl } from './api/impl/getSections'
import { GetAssigneesImpl } from './api/impl/getAssignees'
import { GetProjectNamesImpl } from './api/impl/getProjectNames'
import { GetSystemSettingsImpl } from './api/impl/getSystemSettings'
import { GetPatientListImpl } from './api/impl/getPatientList'
import { GetPatientListSearchImpl } from './api/impl/getPatientListSearch'
import { GetPatientListCsvImpl } from './api/impl/getPatientListCsv'
import { GetPatientSearchImpl } from './api/impl/getPatientSearch'
import { GetMakerImpl } from './api/impl/getMaker'
import { GetMedicineImpl } from './api/impl/getMedicine'
import { GetDrugImpl } from './api/impl/getDrug'
import { GetDeliveryRequestListImpl } from './api/impl/getDeliveryRequestList'
import { GetDeliveryCustomerImpl } from './api/impl/getDeliveryCustomer'
import { GetDeliveryRequestInitImpl } from './api/impl/getDeliveryRequestInit'
import { CreateDeliveryRequestImpl } from './api/impl/createDeliveryRequest'
import { UpdateDeliveryRequestImpl } from './api/impl/updateDeliveryRequest'
import { DeleteDeliveryRequestImpl } from './api/impl/deleteDeliveryRequest'
import { DecideDeliveryRequestImpl } from './api/impl/decideDeliveryRequest'
import { GetPatientIdSearchImpl } from './api/impl/getPatientIdSearch'
import { GetPatientIdSearchChangeImpl } from './api/impl/getPatientIdSearchChange'
import { GetSPOrderListCsvImpl } from './api/impl/getSPOrderListCsv'
import { GetSPOrderSearchImpl } from './api/impl/getSPOrderSearch'
import { GetStatusListInitImpl } from './api/impl/getStatusListInit'
import { GetStatusListSearchImpl } from './api/impl/getStatusListSearch'
import { GetStatusListCsvImpl } from './api/impl/getStatusListCsv'
import { GetSPSaleAchiveSearchImpl } from './api/impl/getSPSaleAchiveSearch'
import { GetSPMedicalCaseInitImpl } from './api/impl/getSPMedicalCaseInit'
import { UpdateSPMedicalCaseImpl } from './api/impl/updateSPMedicalCase'
import { RegistMedicalCaseImpl } from './api/impl/registMedicalCase'
import { GetSPStatusPatientIdInputInitImpl } from './api/impl/getSPStatusPatientIdInputInit'
import { getConnectionCandidateImpl } from './api/impl/getPatientConnectionCandidates'
import { GetSPStatusPatientIdInputImpl } from './api/impl/getSPStatusPatientIdInput'
import { GetCancelReturnInitImpl } from './api/impl/getCancelReturnInit'
import { RegistCancelReturnImpl } from './api/impl/registCancelReturn'
import { GetNohinKahiHandanImpl } from './api/impl/getNohinKahiHandan'
import { PatientUpdateImpl } from './api/impl/patientUpdate'
import { UpdatePatientImpl } from './api/impl/updatePatient'
import { PatientRegistImpl } from './api/impl/registPatient'
import { PatientDeleteImpl } from './api/impl/deletePatient'
import { GetPatientIdDetailImpl } from './api/impl/getPatientIdDetail'
import { GetInputControlImpl } from './api/impl/getInputControl'
import { GetSexImpl } from './api/impl/getSex'

const app = createApp(App)

// DI注入
app.provide(getSexKey, new GetSexImpl())
app.provide(loginKey, new LoginImpl())
app.provide(loginMessageKey, new LoginMessageImpl())
app.provide(passwordFirstTimeKey, new PasswordFirstTimeImpl())
app.provide(passwordKey, new PasswordImpl())
app.provide(customerKey, new GetCustomerImpl())
app.provide(searchCustomerKey, new SearchCustomerImpl())
app.provide(mailNotificationKey, new MailNotificationImpl())
app.provide(dueDateKey, new DueDateImpl())
app.provide(prescriptionUpdateKey, new PrescriptionUpdateImpl())
app.provide(getDcfSearchKey, new GetDcfSearchImpl())
app.provide(getMedicalDcfSearchKey, new GetMedicalDcfSearchImpl())
app.provide(getPrefectureKey, new GetPrefectureImpl())
app.provide(getCompanyKey, new GetCompanyImpl())
app.provide(getSalesDepartmentKey, new GetSalesDepartmentImpl())
app.provide(getBranchesKey, new GetBranchesImpl())
app.provide(getSectionsKey, new GetSectionsImpl())
app.provide(getAssigneesKey, new GetAssigneesImpl())
app.provide(getProjectNamesKey, new GetProjectNamesImpl())
app.provide(getSystemSettingsKey, new GetSystemSettingsImpl())
app.provide(getPatientListKey, new GetPatientListImpl())
app.provide(getPatientListSearchKey, new GetPatientListSearchImpl())
app.provide(getPatientListCsvKey, new GetPatientListCsvImpl())
app.provide(getPatientSearchKey, new GetPatientSearchImpl())
app.provide(getMakerKey, new GetMakerImpl())
app.provide(getMedicineKey, new GetMedicineImpl())
app.provide(getDrugKey, new GetDrugImpl())
app.provide(getDeliveryRequestListKey, new GetDeliveryRequestListImpl())
app.provide(getDeliveryCustomerKey, new GetDeliveryCustomerImpl())
app.provide(getDeliveryRequestInitKey, new GetDeliveryRequestInitImpl())
app.provide(createDeliveryRequestKey, new CreateDeliveryRequestImpl())
app.provide(updateDeliveryRequestKey, new UpdateDeliveryRequestImpl())
app.provide(deleteDeliveryRequestKey, new DeleteDeliveryRequestImpl())
app.provide(decideDeliveryRequestKey, new DecideDeliveryRequestImpl())
app.provide(getPatientIdSearchKey, new GetPatientIdSearchImpl())
app.provide(getPatientIdSearchChangeKey, new GetPatientIdSearchChangeImpl())
app.provide(getSPOrderListCsvKey, new GetSPOrderListCsvImpl())
app.provide(getSPOrderSearchKey, new GetSPOrderSearchImpl())
app.provide(getStatusListInitKey, new GetStatusListInitImpl())
app.provide(getStatusListSearchKey, new GetStatusListSearchImpl())
app.provide(getStatusListCsvKey, new GetStatusListCsvImpl())
app.provide(getCancelReturnInitKey, new GetCancelReturnInitImpl())
app.provide(RegistCancelReturnKey, new RegistCancelReturnImpl())
app.provide(getSPMedicalCaseInitKey, new GetSPMedicalCaseInitImpl())
app.provide(updateMedicalCaseKey, new UpdateSPMedicalCaseImpl())
app.provide(registMedicalCaseKey, new RegistMedicalCaseImpl())
app.provide(spStatusPatientIdInputInitKey,new GetSPStatusPatientIdInputInitImpl())
app.provide(ConnectionCandidatesKey,new getConnectionCandidateImpl())
app.provide(spStatusPatientIdInputKey,new GetSPStatusPatientIdInputImpl())
app.provide(getNohinKahiHandanKey, new GetNohinKahiHandanImpl())
app.provide(patientUpdateKey, new PatientUpdateImpl())
app.provide(updatePatientKey, new UpdatePatientImpl())
app.provide(patientRegistKey, new PatientRegistImpl())
app.provide(patientDeleteKey, new PatientDeleteImpl())
app.provide(getPatientIdDetailKey, new GetPatientIdDetailImpl())
app.provide(getInputControlKey, new GetInputControlImpl())
registerPlugins(app)

app.mount('#app')
