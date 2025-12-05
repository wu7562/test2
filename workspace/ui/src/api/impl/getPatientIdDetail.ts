import { ErrorCode, RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientIdDetailStub } from './stub/getPatientIdDetail'

/**
 * 一覧検索 API
 */
export class GetPatientIdDetailImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 患者ID情報詳細表示 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/patientID_init'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientIdDetailStub()
  }
  /**
  * 404エラー時にエラーページに遷移するよう上書き
  */
  protected override isGoErrorPageFor404(code: ErrorCode): boolean {
    // このAPI（明細画面）では、404の時もエラー画面に遷移する
    return code === '404'
  }
}
