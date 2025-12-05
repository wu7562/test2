package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.CancelReturnOrderRequestParameter;
import com.collaboportal.spnohin.repository.CancelReturnOrderMapper;

@Transactional
@Service
public class CancelReturnOrderServiceImpl implements CancelReturnOrderService {

    private final CancelReturnOrderMapper cancelReturnOrderMapper;

    public CancelReturnOrderServiceImpl(CancelReturnOrderMapper cancelReturnOrderMapper) {
        this.cancelReturnOrderMapper = cancelReturnOrderMapper;
    }

    /**
	 * 受注取消・返品メソッド
	 * 
	 * @param param 受注取消・返品パラメータ
	 */
    @Override
    public void cancelReturnOrder(CancelReturnOrderRequestParameter param) {

        /** 入力.操作区分が1(受注取消)の場合、以下の処理を実行 */
        if (param.getSousa_kbn() == 1){
            
            /** 入力.納品可否判断結果内部IDと入力.伝票No.がどちらも存在しない場合4001エラー  */
            if ((param.getNohinkahi_joho_id() == null) && (param.getDpy_no() == null)) {
                throw new CommonException(InternalErrorCode.CANCEL_QUANTITY_IMPOSSIBLE_ERROR);
            }


            /** SP品販売実績が患者ID未入力の場合4001エラー 入力.伝票No.が存在する場合に実施 */
            if (param.getDpy_no() != null) {

                int cancel_checkID_cnt = cancelReturnOrderMapper.cancel_checkID(param);

                if (cancel_checkID_cnt == 1) {
                    throw new CommonException(InternalErrorCode.CANCEL_QUANTITY_IMPOSSIBLE_ERROR);
                }
            }

            /** 入力.受注全取消フラグが0の時のみ実施 */
            if (param.getTorikeshi_flg() == 0) { 

                /** 対象の納品可否判断情報の注文数を取得、入力.受注取消数量が納品可否判断情報の注文数を超えている場合4002エラー */
                int cancel_checkCount_cnt = cancelReturnOrderMapper.cancel_checkCount(param.getNohinkahi_joho_id());

                if (cancel_checkCount_cnt < Integer.parseInt(param.getTorikeshi_su())) {
                    throw new CommonException(InternalErrorCode.CANCEL_QUANTITY_EXCEEDED_ERROR);
                }

                /** 入力.受注取消数量が1以上の整数でない、すなわち0の場合4003エラー */
                if (Integer.parseInt(param.getTorikeshi_su()) == 0) {
                    throw new CommonException(InternalErrorCode.CANCEL_QUANTITY_INVALID_ERROR);
                }

                /** 入力.受注取消数量が納品可否判断情報の注文数と同じ場合、入力.受注全取消フラグを1に設定 */
                if (cancel_checkCount_cnt == Integer.parseInt(param.getTorikeshi_su())) {
                    param.setTorikeshi_flg(1);
                }
            }

            /** 入力.納品可否判断情報を更新（受注取消） */
            int cancelOrder_cnt = cancelReturnOrderMapper.cancelOrder(param);

            /** cancelOrder_cnt == 0、すなわち更新処理が失敗した場合にシステムエラーを投げる */
            if (cancelOrder_cnt == 0) {
                throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
            }
        }

        /** 操作区分が2(返品)の場合、以下の処理を実行 */
        if (param.getSousa_kbn() == 2) {

            /** 入力.納品可否判断結果内部IDと入力.伝票No.がどちらも存在しない場合4004エラー  */
            if ((param.getNohinkahi_joho_id() == null) && (param.getDpy_no() == null)) {
                throw new CommonException(InternalErrorCode.RETURN_QUANTITY_IMPOSSIBLE_ERROR);
            }

            /** 販売実績が紐づいていないデータの場合4004エラー 入力.納品可否判断情報内部IDが存在する場合に実施 */
            if (param.getNohinkahi_joho_id() != null) {

                int return_checkKekka_cnt = cancelReturnOrderMapper.return_checkKekka(param.getNohinkahi_joho_id());

                if (return_checkKekka_cnt == 1) {
                    throw new CommonException(InternalErrorCode.RETURN_QUANTITY_IMPOSSIBLE_ERROR);
                }
            }

            /** 入力全返品フラグが0のときのみ実施 */
            if (param.getHenpin_flg() == 0) {

                /** 対象のSP品販売実績の販売数を取得、入力.返品数量がSP品販売実績の販売数を超えている場合4005エラー */
                int return_checkNum_cnt = cancelReturnOrderMapper.return_checkNum(param);

                if (return_checkNum_cnt < Integer.parseInt(param.getHenpin_suryo())) {
                    throw new CommonException(InternalErrorCode.RETURN_QUANTITY_EXCEEDED_ERROR);
                }

                /** 入力.返品数量が1以上の整数でない、すなわち0の場合4006エラー */
                if (Integer.parseInt(param.getHenpin_suryo()) == 0) {
                    throw new CommonException(InternalErrorCode.RETURN_QUANTITY_INVALID_ERROR);
                }

                /** 入力.返品数量がSP品販売実績の販売数と同じ場合、入力.全返品フラグを1に設定 */
                if (return_checkNum_cnt == Integer.parseInt(param.getHenpin_suryo())) {
                    param.setHenpin_flg(1);
                }
            }

            /** 入力.納品可否判断情報を更新（返品） */
            int returnOrder_cnt = cancelReturnOrderMapper.returnOrder(param);

            /** returnOrder_cnt == 0、すなわち更新処理が失敗した場合にシステムエラーを投げる */
            if (returnOrder_cnt == 0) {
                throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
            }
        }
    }
}
