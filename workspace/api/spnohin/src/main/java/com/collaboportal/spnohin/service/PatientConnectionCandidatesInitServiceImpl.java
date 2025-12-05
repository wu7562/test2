package com.collaboportal.spnohin.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientConnectionCandidatesInit;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitRequestParameter;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitResponseBody;
import com.collaboportal.spnohin.repository.PatientConnectionCandidatesInitMapper;

@Primary
@Service
public class PatientConnectionCandidatesInitServiceImpl implements PatientConnectionCandidatesInitService {

    Logger logger = LoggerFactory.getLogger(getClass());

    private final PatientConnectionCandidatesInitMapper mapper;

    public PatientConnectionCandidatesInitServiceImpl(PatientConnectionCandidatesInitMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public PatientConnectionCandidatesInitResponseBody patientConnectionCandidatesInit(
            PatientConnectionCandidatesInitRequestParameter param) {

        // 入力チェックと販売実績情報の取得
        CList<PatientConnectionCandidatesInit> tokCodAndNbSyhCdList = checkInputAndGetSalesRecord(param);
        if (tokCodAndNbSyhCdList.isEmpty()) {
            // 取得できない場合は空のレスポンスを返す
            return new PatientConnectionCandidatesInitResponseBody(new CList<>());
        }
        PatientConnectionCandidatesInit firstResult = tokCodAndNbSyhCdList.get(0);
        String tokCod = firstResult.getTok_cod();
        String nbSyhcd = firstResult.getNb_syhcd();

        // 未結合の患者情報を検索
        CList<PatientConnectionCandidatesInit> unconnectedList = mapper.searchUnconnectedPatients(param.getKnjjh_id(),
                tokCod, nbSyhcd);

        CList<PatientConnectionCandidatesInit> resultList;
        if (!unconnectedList.isEmpty()) {
            // 未結合のデータが存在する場合
            resultList = unconnectedList;
        } else {
            // 未結合のデータが存在しない場合、結合済みのデータを検索
            resultList = mapper.searchCompletedConnections(param.getKnjjh_id(), tokCod, nbSyhcd);
        }

        resultList.handleNotFound();

        return new PatientConnectionCandidatesInitResponseBody(resultList);
    }

    /**
     * 入力チェックと販売実績情報の取得
     * 
     * @param param 患者ID登録パラメータ
     * @return 販売実績情報
     */
    private CList<PatientConnectionCandidatesInit> checkInputAndGetSalesRecord(
            PatientConnectionCandidatesInitRequestParameter param) {
        // 患者IDが「納品可」の中に存在するかチェック
        checkPatientId(param.getKnjjh_id());

        // 販売実績情報から得意先コードと内部商品コードを取得
        CList<PatientConnectionCandidatesInit> tokCodAndNbSyhCdList = mapper.searchTokCodNbSyhCd(param);
        if (tokCodAndNbSyhCdList.isEmpty()) {
            // 業務上ありえない事態のため、システムエラーとして例外をスローする
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }

        // 患者ID＋得意先コードが「納品可」に存在するかチェック
        String tokCod = tokCodAndNbSyhCdList.get(0).getTok_cod();
        checkPatientIdTokCod(param.getKnjjh_id(), tokCod);

        return tokCodAndNbSyhCdList;
    }

    /**
     * 患者IDが「納品可」に存在するかチェック
     * 
     * @param knjjh_id 患者ID
     */
    private void checkPatientId(String knjjh_id) {
        int checkPatientId = mapper.checkPatientId(knjjh_id);

        if (checkPatientId == 0) {
            throw new CommonException(InternalErrorCode.PATIENT_ID_NOT_FOUND_FOR_DELIVERY_ERROR);
        }
    }

    /**
     * 患者ID＋得意先コードが「納品可」に存在するかチェック
     * 
     * @param knjjh_id 患者ID
     * @param tok_cod  得意先コード
     */
    private void checkPatientIdTokCod(String knjjh_id, String tok_cod) {
        int checkPatientIdTokCod = mapper.checkPatientIdTokCod(knjjh_id, tok_cod);

        if (checkPatientIdTokCod == 0) {
            throw new CommonException(InternalErrorCode.PATIENT_ID_TOK_COD_NOT_FOUND_ERROR);
        }
    }
}