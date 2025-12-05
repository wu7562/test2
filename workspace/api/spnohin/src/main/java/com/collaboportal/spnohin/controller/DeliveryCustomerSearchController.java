
package com.collaboportal.spnohin.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.model.DeliveryCustomerSearchRequestParameter;
import com.collaboportal.spnohin.service.DeliveryCustomerSearchService;
import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchRequest;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchResponse;
import jakarta.validation.Valid;

import lombok.Getter;

@RestController
@RequestMapping("/api")
public class DeliveryCustomerSearchController {

    private final DeliveryCustomerSearchService service;

    /**
     * コンストラクタインジェクション
     * 複数のBeanが存在する可能性を考慮し、@Qualifierで実装クラスを明示
     */
    public DeliveryCustomerSearchController(@Qualifier("deliveryCustomerSearchServiceImpl") DeliveryCustomerSearchService service) {
        this.service = service;
    }

    /**
     * 納品先得意先取得
     *
     * @param param 納品先得意先検索パラメータ (tok_cod)
     * @return GetDeliveryCustomerResponse レスポンスボディ（フラット構造）
     */
    @GetMapping("/deliveryCustomer_search")
    public GetDeliveryCustomerResponse getDeliveryCustomer(@Valid DeliveryCustomerSearchRequestParameter param) {

        // 1. Parameterオブジェクトからtok_codを取得
        String tokCod = param.getTok_cod();

        // 2. Service用のRequestオブジェクトを新規作成
        DeliveryCustomerSearchRequest serviceRequest = new DeliveryCustomerSearchRequest(tokCod);

        // 3. ServiceからCList<DeliveryCustomerSearchResponse>を取得（handleNotFoundで0件対応済み）
        var customerList = service.getDeliveryCustomer(serviceRequest);

        // 4. 最初の要素を取得し、API仕様通りのフラットなレスポンスに変換して返却
        DeliveryCustomerSearchResponse customer = customerList.get(0);

        return new GetDeliveryCustomerResponse(customer);
    }

    /**
     * バリデーションエラーが発生した時の処理
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // エラーメッセージを取得
        String errorMessage = ex.getBindingResult().getFieldError().getDefaultMessage();

        // Mapにエラー情報を格納して返却
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("nb_err_cod", "400");
        errorResponse.put("err_msg", errorMessage);
        errorResponse.put("err_level", "E");

        return errorResponse;
    }

    /**
     * API仕様に合致するレスポンス専用クラス
     */
    @Getter
    public static class GetDeliveryCustomerResponse extends BaseResponseBody {
        private String tok_ryk_mei_kj; 

        public GetDeliveryCustomerResponse(DeliveryCustomerSearchResponse entity) {
           this.tok_ryk_mei_kj = entity.getTok_ryk_mei_kj();
        }
    }
}
