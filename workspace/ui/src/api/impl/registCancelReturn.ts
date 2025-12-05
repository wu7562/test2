import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { RegistCancelReturnStub } from './stub/registCancelReturn'

/**
 * 受注取消・返品登録 API
 */
export class RegistCancelReturnImpl extends ApiModelBase<RequestBase,ResponseBase>{
    /**
     * 受注取消・返品登録 API URL
     */
    override postUrl: string=this.prefixUrl()+ '/api/order_cancel_return'

    /**
     * Httpインスタンス(スタブ)作成
     * @returns Httpインスタンス(スタブ)
     */
    override createStub(): Http<RequestBase, ResponseBase> {
        return new RegistCancelReturnStub()
    }
}