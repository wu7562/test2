import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { UpdatePatientStub } from './stub/updatePatient'

/**
 * 患者ID情報更新 API
 */
export class UpdatePatientImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 患者ID情報更新 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/patientID_update'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new UpdatePatientStub()
  }
}
