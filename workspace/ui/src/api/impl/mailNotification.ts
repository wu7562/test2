import { RequestBase, ResponseBase } from "@/types/http"
import { ApiModelBase } from "./apiModel"
import { Http } from "../interface/http"
//import { MailNotificationStub } from "./stub/mailNotification"

/**
 * メール通知設定 API
 */
export class MailNotificationImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * メール通知設定取得 API URL
   */
  override getUrl: string = '/users/mail_notification'

  /**
   * メール通知設定取得 API URL
   */
  override postUrl: string = '/users/mail_notification/update'

  // /**
  //  * Httpインスタンス（スタブ）作成
  //  * @returns Httpインスタンス（スタブ）
  //  */
  // override createStub(): Http<RequestBase, ResponseBase> {
  //   return new MailNotificationStub()
    
  // }
  
  
}
