import { RequestBase, ResponseBase } from "@/types/http"
import { Http } from "../interface/http"
import { ApiModelBase } from "./apiModel"
import { DueDateStub } from "./stub/dueDate"

/**
 * 予定日取得 API
 */
export class DueDateImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 予定日取得 API URL
   */
  override getUrl: string = '/due_date'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new DueDateStub()
  }
}
