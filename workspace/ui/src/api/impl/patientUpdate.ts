import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { PatientUpdateStub } from './stub/patientUpdate'

/**
 * 患者ID情報更新 API
 */
export class PatientUpdateImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 患者ID情報更新 API URL
   */
  override postUrl: string = this.prefixUrl() + '/patient_update'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new PatientUpdateStub()
  }
}
