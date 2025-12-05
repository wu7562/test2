import {RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { getCancelReturnInitStub } from './stub/getCancelReturnInit'

/**
 * 初期表示API
 */
export class GetCancelReturnInitImpl extends ApiModelBase<RequestBase,ResponseBase>{

    /**
     *  初期表示API 
     * */
    override getUrl: string=this.prefixUrl() + '/api/return_cancel_inf_init';

    /**
     * Httpインスタンス(スタブ)作成
     * @returns Httpインスタンス(スタブ)
     */
    protected override createStub(): Http<RequestBase, ResponseBase> {
        return new getCancelReturnInitStub()
    }
}