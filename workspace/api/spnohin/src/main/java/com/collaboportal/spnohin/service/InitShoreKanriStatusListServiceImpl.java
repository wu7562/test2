package com.collaboportal.spnohin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.entity.InitShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.InitShoreKanriStatusListRequestParameter;
import com.collaboportal.spnohin.repository.InitShoreKanriStatusListMapper;

import java.util.List;

@Service
public class InitShoreKanriStatusListServiceImpl implements InitShoreKanriStatusListService {

    /** 状況一覧画面初期表示マッパー */
    private final InitShoreKanriStatusListMapper initShoreKanriStatusListMapper;

    @Autowired
    private Environment environment;

    /** 本部フラグの0の場合の定数 */
    private static final String CONST_IS_HEAD_QUARTERS_FLG = "0";

    /** 本部フラグの1の場合の定数 */
    private static final String CONST_HEAD_QUARTERS_FLG = "1";

    /** コンストラクタ */
    public InitShoreKanriStatusListServiceImpl(InitShoreKanriStatusListMapper initShoreKanriStatusListMapper) {
        this.initShoreKanriStatusListMapper = initShoreKanriStatusListMapper;
    }

    /**
     * 状況一覧画面初期表示
     *
     * @param param 状況一覧画面初期表示パラメータ
     * @return 状況一覧画面初期表示情報
     */
    @Override
    public InitShoreKanriStatusListResult initShoreKanriStatusList(InitShoreKanriStatusListRequestParameter param) {

        // JWTから取得した役割コード・本部フラグ・ユーザIDを設定する
        String jobCode = param.getJob_cod();
        String headquartersFlag = param.getHead_quarters_Flag();
        String userId = param.getUser_id();

        // ========== 1. 制御情報の取得処理 ==========
        String positionCode = "util.collaboportal.positioncode.";

        // apprication-common.propertiesから役割コードに紐づく制御情報を取得
        String roleCode = environment.getProperty(positionCode + jobCode);

        if (CONST_HEAD_QUARTERS_FLG.equals(headquartersFlag)) {
            // 本部フラグが1(本部)の場合、headquarters の制御情報に上書き
            roleCode = environment.getProperty(positionCode + "headquarters");
        } else if (roleCode == null) {
            // 役割コードで取得できなければ other の制御情報を使用
            roleCode = environment.getProperty(positionCode + "other");
        }

        // 制御情報を分割して変更可否情報とデフォルト表示情報を取得
        String[] isChangeable = roleCode.split("\\|")[0].split(",");
        String[] isDefaultview = roleCode.split("\\|")[1].split(",");

        // ========== 2. resultに値を設定処理 ==========
        InitShoreKanriStatusListResult result = new InitShoreKanriStatusListResult();
 
        if (CONST_IS_HEAD_QUARTERS_FLG.equals(headquartersFlag)) {
            // 本部フラグが0の場合、クエリを呼び出し、会社情報、営業部情報等を設定
            List<InitShoreKanriStatusListResult> resultList =
                initShoreKanriStatusListMapper.initShoreKanriStatusList(userId).handleNotFound(); 
            result = resultList.get(0);
        } 

        // 変更可否情報を設定
        result.getLst_ksh_inf().setHnk_flg(isChangeable[0]);
        result.getLst_bu_inf().setHnk_flg(isChangeable[1]);
        result.getLst_stn_inf().setHnk_flg(isChangeable[2]);
        result.getLst_ka_inf().setHnk_flg(isChangeable[3]);

        // デフォルト表示情報を設定
        result.getLst_ksh_inf().setDef_flg(isDefaultview[0]);
        result.getLst_bu_inf().setDef_flg(isDefaultview[1]);
        result.getLst_stn_inf().setDef_flg(isDefaultview[2]);
        result.getLst_ka_inf().setDef_flg(isDefaultview[3]);

        return result;
    }
}