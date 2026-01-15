package bankware.cloud.rbs.deposit.financialtransaction.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import bankware.cloud.bxmc.ext.classinfo.annotation.CbbClassInfo;
import bankware.cloud.bxmc.ext.classinfo.annotation.CbbSrvcInfo;
import bankware.cloud.bxmc.ext.context.CbbApplicationContext;
import bankware.cloud.bxmc.ext.context.ServiceContext;
import bankware.cloud.bxmc.ext.exception.BizApplicationException;
import bankware.cloud.rbs.actor.customer.interfaces.Cust;
import bankware.cloud.rbs.actor.customer.interfaces.CustMngr;
import bankware.cloud.rbs.actor.notice.interfaces.Notice;
import bankware.cloud.rbs.actor.notice.interfaces.NoticeToActorIO;
import bankware.cloud.rbs.actor.notice.interfaces.NoticeXtnAtrbtIO;
import bankware.cloud.rbs.applicationcommon.approval.interfaces.AprvlCnd;
import bankware.cloud.rbs.applicationcommon.approval.interfaces.AprvlCndCnfrmtnIn;
import bankware.cloud.rbs.arrangement.arrangement.interfaces.ArrReal;
import bankware.cloud.rbs.arrangement.arrangement.interfaces.ArrMngr;
import bankware.cloud.rbs.arrangement.arrangementcontrol.interfaces.ArrSrvcCntr;
import bankware.cloud.rbs.arrangement.arrangementcontrol.interfaces.ArrVldtnRequiredValEnum;
import bankware.cloud.rbs.deposit.conditionchange.service.DpstDormantSvc;
import bankware.cloud.rbs.deposit.conditionchange.service.DpstDormantSvcIn;
import bankware.cloud.rbs.deposit.financialtransaction.service.DpstWhdrwlSvcIn;
import bankware.cloud.rbs.deposit.financialtransaction.service.DpstWhdrwlSvcOut;
import bankware.cloud.rbs.settlement.arrangementbalance.interfaces.ArrBal;
import bankware.cloud.rbs.settlement.arrangementbalance.interfaces.ArrBalMngr;
import bankware.cloud.rbs.settlement.arrangementtransaction.interfaces.ArrTx;
import bankware.cloud.rbs.settlement.arrangementtransaction.interfaces.ArrTxMngr;
import bankware.cloud.rbs.settlement.arrangementtransaction.interfaces.ArrTxStdFrmtIn;
import bankware.cloud.rbs.settlement.arrangementtransaction.interfaces.ArrTxXtnCntntIn;
import bankware.cloud.rbs.settlement.arrangementtransaction.interfaces.EntryIn;
import bankware.cloud.rbs.settlement.custom.arrangementtransaction.interfaces.ArrChkTxMngr;
import bankware.cloud.rbs.settlement.custom.arrangementtransaction.interfaces.ArrChkTxMngrIn;
import bankware.cloud.rbs.user.department.interfaces.DeptCm;
import bankware.cloud.rbs.user.department.interfaces.DeptCmMngr;
import bankware.cloud.cbb.common.constant.AmtTpEnum;
import bankware.cloud.cbb.common.constant.ArrStsEnum;
import bankware.cloud.cbb.common.constant.ArrStsChngRsnEnum;
import bankware.cloud.cbb.common.constant.ArrTxXtnInfoEnum;
import bankware.cloud.cbb.common.constant.CashTrnsfrEnum;
import bankware.cloud.cbb.common.constant.ChannelEnum;
import bankware.cloud.cbb.common.constant.CustTxDscdDpstEnum;
import bankware.cloud.cbb.common.constant.DpstWhdrwlEnum;
import bankware.cloud.cbb.common.constant.NoticeTrgtTpEnum;
import bankware.cloud.cbb.common.constant.NoticeImdcyEnum;
import bankware.cloud.cbb.common.constant.ActorNoticeXtnAtrbNmEnum;
import bankware.cloud.cbb.common.constant.CCM01;
import bxm.common.annotaion.BxmCategory;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <div class='ko'>
 * @description
 * <pre>
 * 요구불 계좌 입금 서비스
 * </pre>
 * @function DP1110 {@link #demandDepositDepositService(DemandDepositDepositInput)} : 요구불 계좌 입금
 * </div>
 * @since 3.0.0
 */
@Service("DemandDepositDepositService")
@BxmCategory(logicalName="Demand Deposit Deposit Service", description = "요구불 계좌 입금 서비스")
@CbbClassInfo(classType={"SERVICE"})
public class DemandDepositDepositService0106 {

  final Logger logger = LoggerFactory.getLogger(this.getClass());

  // BaseAPI Dependencies
  private ArrMngr arrMngr;
  private ArrTxMngr arrTxMngr;
  private ArrBalMngr arrBalMngr;
  private ArrSrvcCntr arrSrvcCntr;
  private CustMngr custMngr;
  private DeptCmMngr deptCmMngr;
  private AprvlCnd aprvlCnd;
  private DpstDormantSvc dpstDormantSvc;
  private DpstWhdrwlSvc dpstWhdrwlSvc;
  private ArrChkTxMngr arrChkTxMngr;
  private Notice notice;

  /**
   * @description
   * <pre>
   * 요구불 계좌 입금 서비스 실행
   * </pre>
   * @flow
   * <pre>
   * 1. 계약 조회
   * 2. 시스템 검증
   * 3. 책임자 승인
   * 4. 휴면계좌 활성화
   * 5. 대체 입금을 위한 출금 처리
   * 6. 입금 거래 생성
   * 7. 수표자금화 등록
   * 8. SMS 입금완료 메시지 작성
   * 9. 출력 조립
   * </pre>
   * @param in (required) : Service input parameters
   * @return out : Service result information
   * @throws BizApplicationException
   * @since 3.0.0
   */
  @BxmCategory(logicalName="demandDepositDepositService", description = "요구불 계좌 입금 서비스")
  @CbbSrvcInfo(srvcCd="DP1110", srvcNm="요구불 계좌 입금", srvcAbrvtnNm="DP1110")
  public DemandDepositDepositOutput demandDepositDepositService(DemandDepositDepositInput in) throws BizApplicationException {

    /**
     * 1. 계약 조회
     */
    ArrReal arr = _getArr(in.getAcctNbr());

    /**
     * 2. 시스템 검증
     */
    _validateSystem(in, arr);

    /**
     * 3. 책임자 승인 여부 확인
     */
    _checkApproval(in, arr);

    /**
     * 4. 휴면계좌 활성화
     */
    _activateDormantAccount(in, arr);

    /**
     * 5. 대체 입금을 위한 출금 처리
     */
    _processTransferWithdrawal(in, arr);

    /**
     * 6. 입금 거래 생성
     */
    ArrTx tx = _createDepositEntry(in, arr);

    /**
     * 7. 수표자금화 등록
     */
    _registerCheckCash(in, arr, tx);

    /**
     * 8. SMS 입금완료 메시지 작성
     */
    _sendSMS(in, arr, tx);

    /**
     * 9. 출력 조립
     */
    return _makeServiceOutput(in.getCrncyCd(), tx);
  }

  /**
   * System validation
   */
  private void _validateSystem(DemandDepositDepositInput in, ArrReal arr) throws BizApplicationException {
    /*
     * @SPEC-START 3.1.1 거래금액 검증
     * ──────────────────────────────────────────
     * 조건: 거래금액 > 0
     * 처리: 거래금액이 0보다 큰 양수인지 확인
     * 예외: 거래금액이 0 또는 음수일 경우 예외 발생
     * @SPEC-END
     */
    if (in.getTxAmt() == null || in.getTxAmt().compareTo(BigDecimal.ZERO) <= 0) {
      throw new BizApplicationException("AAPSTE0001", new Object[] {"거래금액"});
    }

    /*
     * @SPEC-START 3.1.2 복합 입금 금액 검증
     * ──────────────────────────────────────────
     * 조건: 현금입금금액 + 수표입금금액 + 대체입금금액 = 거래금액
     * 처리: 복합 입금 시 각 항목들의 합이 거래금액과 일치하는지 확인
     * 예외: 합이 일치하지 않을 경우 예외 발생
     * @SPEC-END
     */
    BigDecimal cashAmt = in.getCashAmt() != null ? in.getCashAmt() : BigDecimal.ZERO;
    BigDecimal chkAmt = in.getChkAmt() != null ? in.getChkAmt() : BigDecimal.ZERO;
    BigDecimal trnsfrAmt = in.getTrnsfrAmt() != null ? in.getTrnsfrAmt() : BigDecimal.ZERO;
    BigDecimal totalAmt = cashAmt.add(chkAmt).add(trnsfrAmt);

    if (totalAmt.compareTo(in.getTxAmt()) != 0) {
      throw new BizApplicationException("AAPSTE0002", new Object[] {in.getTxAmt(), totalAmt});
    }

    /*
     * @SPEC-START 3.1.3 조건부 필수값 검증
     * ──────────────────────────────────────────
     * 조건: 대체입금금액이 있는 경우 출금계좌번호 필수
     * 처리: 대체입금금액이 있을 경우 출금계좌번호가 필수인지 확인
     * 예외: 출금계좌번호가 없을 경우 예외 발생
     *
     * 조건: 수표입금금액이 있는 경우 수표번호, 수표발행은행코드 필수
     * 처리: 수표입금금액이 있을 경우 수표번호와 수표발행은행코드가 필수인지 확인
     * 예외: 수표번호 또는 수표발행은행코드가 없을 경우 예외 발생
     * @SPEC-END
     */
    if (trnsfrAmt.compareTo(BigDecimal.ZERO) > 0 && StringUtils.isEmpty(in.getWhdrwlAcctNbr())) {
      throw new BizApplicationException("AAPSTE0003", new Object[] {"출금계좌번호"});
    }

    if (chkAmt.compareTo(BigDecimal.ZERO) > 0) {
      if (StringUtils.isEmpty(in.getChkNbr())) {
        throw new BizApplicationException("AAPSTE0003", new Object[] {"수표번호"});
      }
      if (StringUtils.isEmpty(in.getChkIssueBnkCd())) {
        throw new BizApplicationException("AAPSTE0003", new Object[] {"수표발행은행코드"});
      }
    }

    /*
     * @SPEC-START 3.1.4 계좌번호의 계약 존재 검증
     * ──────────────────────────────────────────
     * 조건: 계좌번호로 계약 정보 조회
     * 처리: 계좌번호로 계약 정보를 조회하여 존재 여부 확인
     * 예외: 계약 정보가 없을 경우 예외 발생
     * @SPEC-END
     */
    // 이미 _getArr 메소드에서 검증됨

    /*
     * @SPEC-START 3.1.5 상품유형 검증
     * ──────────────────────────────────────────
     * 조건: 요구불 상품의 경우에만 입금이 가능함
     * 처리: 계약 정보의 상품유형이 요구불인지 확인
     * 예외: 요구불이 아닐 경우 예외 발생
     * @SPEC-END
     */
    String pdTpCd = arr.getPdTpCd();
    if (!"DEMAND_DEPOSIT".equals(pdTpCd)) {
      throw new BizApplicationException("AAPARE0010", new Object[] {pdTpCd});
    }

    /*
     * @SPEC-START 3.1.6 통화코드 일치 검증
     * ──────────────────────────────────────────
     * 조건: 입력 통화코드와 계약 통화코드 일치 확인
     * 처리: 계약 정보의 통화코드와 입력 통화코드가 일치하는지 확인
     * 예외: 통화코드가 일치하지 않을 경우 예외 발생
     * @SPEC-END
     */
    if (!StringUtils.equals(in.getCrncyCd(), arr.getCrncyCd())) {
      throw new BizApplicationException("AAPARE0011", new Object[] {in.getCrncyCd(), arr.getCrncyCd()});
    }

  }

  /**
   * Approval check
   */
  private void _checkApproval(DemandDepositDepositInput in, ArrReal arr) throws BizApplicationException {
    /*
     * @SPEC-START 3.2.1 책임자 승인 여부 확인
     * ──────────────────────────────────────────
     * 조건: 영업점단말(TELLER_WINDOW) 채널인 경우 책임자 승인 필요
     * 처리: 채널이 TELLER_WINDOW일 경우 책임자 승인 여부 확인
     * 예외: 책임자 승인 없이 진행될 경우 예외 발생
     * @SPEC-END
     */
    String channelDscd = ServiceContext.getChannelDscd();

    if (ChannelEnum.TELLER_WINDOW.getValue().equals(channelDscd)) {
      AprvlCndCnfrmtnIn aprvlCndCnfrmtnIn = new AprvlCndCnfrmtnIn();

      // 승인 대상 업무 정보 설정
      StringBuilder sb = new StringBuilder();
      sb.append(in.getAcctNbr()).append(";").append(in.getTxAmt().toString());
      aprvlCndCnfrmtnIn.setAprvlTrgtBizIdCntnt(sb.toString());

      // 금액 정보 설정
      aprvlCndCnfrmtnIn.setAmtTpCd(AmtTpEnum.PRNCPL.getValue());
      aprvlCndCnfrmtnIn.setAmt(in.getTxAmt());

      // 승인 확인
      _getAprvlCnd().confirmSupervisorApproval(aprvlCndCnfrmtnIn, in);
    }
  }

  /**
   * Dormant account activation
   */
  private void _activateDormantAccount(DemandDepositDepositInput in, ArrReal arr) throws BizApplicationException {
    /*
     * @SPEC-START 3.3.1 휴면계좌 활성화
     * ──────────────────────────────────────────
     * 조건: 계좌상태 = "SUSPENDED" AND 상태변경사유 = "SUSPENDED_DORMANCY"
     * 처리: 휴면계좌 활성화 서비스 호출
     * 예외: 활성화 실패 시 거래 중단
     * @SPEC-END
     */
    String arrSts = arr.getArrSts().getValue();
    String arrStsChngRsnCd = arr.getArrStsChngRsnCd();

    boolean isDormant = ArrStsEnum.SUSPENDED.getValue().equals(arrSts)
        && ArrStsChngRsnEnum.SUSPENDED_DORMANCY.getValue().equals(arrStsChngRsnCd);

    if (isDormant) {
      DpstDormantSvcIn dpstDormantSvcIn = new DpstDormantSvcIn();
      dpstDormantSvcIn.setAcctNbr(arr.getAcctNbr());

      _getDpstDormantSvc().reviveDormantArr(dpstDormantSvcIn);
    }
  }

  /**
   * Transfer withdrawal for replacement deposit
   */
  private void _processTransferWithdrawal(DemandDepositDepositInput in, ArrReal arr) throws BizApplicationException {
    /*
     * @SPEC-START 3.3.2 대체 입금을 위한 출금 처리
     * ──────────────────────────────────────────
     * 조건: 대체입금금액이 있는 경우
     * 처리: 요구불 출금 서비스 호출하여 출금계좌에서 먼저 출금 처리
     * 예외: 출금 실패 시 거래 중단
     * @SPEC-END
     */
    BigDecimal trnsfrAmt = in.getTrnsfrAmt() != null ? in.getTrnsfrAmt() : BigDecimal.ZERO;

    if (trnsfrAmt.compareTo(BigDecimal.ZERO) > 0 && !StringUtils.isEmpty(in.getWhdrwlAcctNbr())) {
      DpstWhdrwlSvcIn dpstWhdrwlIn = new DpstWhdrwlSvcIn();
      dpstWhdrwlIn.setAcctNbr(in.getWhdrwlAcctNbr());
      dpstWhdrwlIn.setPswd(in.getWhdrwlAcctPswd());
      dpstWhdrwlIn.setCrncyCd(in.getCrncyCd());
      dpstWhdrwlIn.setTxAmt(trnsfrAmt);
      dpstWhdrwlIn.setTrnsfrAmt(trnsfrAmt);
      dpstWhdrwlIn.setTxRmkCntnt(in.getTxRmkCntnt());
      dpstWhdrwlIn.setCustTxDscd(CustTxDscdDpstEnum.WITHDRAWAL_TRANSFER.getValue());
      dpstWhdrwlIn.setDpstAcctNbr(in.getAcctNbr());

      DpstWhdrwlSvcOut whdrwlOut = _getDpstWhdrwlSvc().withdrawDeposit(dpstWhdrwlIn);

      // 출금 결과 로깅
      logger.info("Transfer withdrawal completed - AcctNbr: {}, TxAmt: {}, TxSeqNbr: {}",
          whdrwlOut.getAcctNbr(), whdrwlOut.getTxAmt(), whdrwlOut.getTxSeqNbr());
    }
  }

  /**
   * Create deposit transaction entry
   */
  private ArrTx _createDepositEntry(DemandDepositDepositInput in, ArrReal arr) throws BizApplicationException {
    /*
     * @SPEC-START 3.3.3 입금 거래 생성
     * ──────────────────────────────────────────
     * 조건: 입금 엔트리 구성
     * 처리: 현금입금금액, 대체입금금액, 당행수표입금금액, 타점권수표입금금액을 기반으로 입금 엔트리 구성
     * 예외: 엔트리 구성 실패 시 예외 발생
     *
     * 조건: 거래확장정보 설정
     * 처리: 입력된 적요내용, 타점권수표입금금액, 출금계좌번호 등을 거래확장정보에 설정
     * 예외: 확장정보 설정 실패 시 예외 발생
     * @SPEC-END
     */
    // 1. 거래일련번호 채번
    int txSeqNbr = _getArrTxMngr().getTxSeqNbr(arr.getArrId());

int txSeqNbr = _getArrTxMngr().getTxSeqNbr(arr.getArrId());


    

    

    // 2. 거래 기본정보 구성
    ArrTxStdFrmtIn arrTxStdFrmtIn = new ArrTxStdFrmtIn();
    arrTxStdFrmtIn.setCrncyCd(in.getCrncyCd());
    arrTxStdFrmtIn.setTxAmt(in.getTxAmt());
    arrTxStdFrmtIn.setTxSeqNbr(txSeqNbr);
    arrTxStdFrmtIn.setRckngDt(in.getRckngDt());
    arrTxStdFrmtIn.setTxRmkCntnt(in.getTxRmkCntnt());

    // 3. Entry 정보 조립
    List<EntryIn> txEntrys = new ArrayList<>();
    EntryIn entryIn = new EntryIn();
    entryIn.setAmtTpCd(AmtTpEnum.PRNCPL.getValue());
    entryIn.setCrncyCd(in.getCrncyCd());
    entryIn.setDpstWhdrwlDscd(DpstWhdrwlEnum.DPST.getValue());
    entryIn.setTxAmt(in.getTxAmt());

    // 현금/대체/수표 금액 설정
    BigDecimal cashAmt = in.getCashAmt() != null ? in.getCashAmt() : BigDecimal.ZERO;
    BigDecimal trnsfrAmt = in.getTrnsfrAmt() != null ? in.getTrnsfrAmt() : BigDecimal.ZERO;
    BigDecimal chkAmt = in.getChkAmt() != null ? in.getChkAmt() : BigDecimal.ZERO;
    BigDecimal othrChkAmt = in.getOthrChkAmt() != null ? in.getOthrChkAmt() : BigDecimal.ZERO;

    entryIn.setCashAmt(cashAmt);
    entryIn.setTrnsfrAmt(trnsfrAmt);
    entryIn.setChkAmt(chkAmt);
    entryIn.setOthrChkAmt(othrChkAmt);

    // 현금대체구분코드 설정
    if (cashAmt.compareTo(BigDecimal.ZERO) > 0 && trnsfrAmt.compareTo(BigDecimal.ZERO) > 0) {
      entryIn.setCashTrnsfrDscd(CashTrnsfrEnum.MIX.getValue());
    } else if (trnsfrAmt.compareTo(BigDecimal.ZERO) > 0) {
      entryIn.setCashTrnsfrDscd(CashTrnsfrEnum.TRNSFR.getValue());
    } else {
      entryIn.setCashTrnsfrDscd(CashTrnsfrEnum.CASH.getValue());
    }

    txEntrys.add(entryIn);
    arrTxStdFrmtIn.setTxEntry(txEntrys);

    // 4. 확장정보 조립
    List<ArrTxXtnCntntIn> xtnInfo = new ArrayList<>();

    // 적요 설정
    if (!StringUtils.isEmpty(in.getTxRmkCntnt())) {
      ArrTxXtnCntntIn rmkXtnInfo = new ArrTxXtnCntntIn();
      rmkXtnInfo.setXtnAtrbtNm(ArrTxXtnInfoEnum.TX_RMK_CNTNT.getValue());
      rmkXtnInfo.setXtnAtrbtCntnt(in.getTxRmkCntnt());
      xtnInfo.add(rmkXtnInfo);
    }

    // 타점권수표입금금액
    if (othrChkAmt.compareTo(BigDecimal.ZERO) > 0) {
      ArrTxXtnCntntIn othrChkXtnInfo = new ArrTxXtnCntntIn();
      othrChkXtnInfo.setXtnAtrbtNm(ArrTxXtnInfoEnum.OTHER_CHECK_AMOUNT.getValue());
      othrChkXtnInfo.setXtnAtrbtCntnt(othrChkAmt.toString());
      xtnInfo.add(othrChkXtnInfo);
    }

    // 출금계좌번호
    if (!StringUtils.isEmpty(in.getWhdrwlAcctNbr())) {
      ArrTxXtnCntntIn whdrwlAcctNbrXtnInfo = new ArrTxXtnCntntIn();
      whdrwlAcctNbrXtnInfo.setXtnAtrbtNm(ArrTxXtnInfoEnum.WITHDRAWAL_ACCOUNT_NUMBER.getValue());
      whdrwlAcctNbrXtnInfo.setXtnAtrbtCntnt(in.getWhdrwlAcctNbr());
      xtnInfo.add(whdrwlAcctNbrXtnInfo);
    }

    arrTxStdFrmtIn.setXtnInfo(xtnInfo);

    // 5. 거래 생성
    ArrTx tx = _getArrTxMngr().createArrTx(arrTxStdFrmtIn, arr);

    return tx;
  }

  /**
   * Register check cash
   */
  private void _registerCheckCash(DemandDepositDepositInput in, ArrReal arr, ArrTx tx) throws BizApplicationException {
    /*
     * @SPEC-START 3.3.4 수표자금화 등록
     * ──────────────────────────────────────────
     * 조건: 당행수표입금금액이 있는 경우
     * 처리: 당행수표입금금액 자금화 등록
     * 예외: 자금화 등록 실패 시 예외 발생
     *
     * 조건: 타점권수표입금금액이 있는 경우
     * 처리: 타점권수표입금금액 자금화 등록
     * 예외: 자금화 등록 실패 시 예외 발생
     * @SPEC-END
     */
    BigDecimal chkAmt = in.getChkAmt() != null ? in.getChkAmt() : BigDecimal.ZERO;
    BigDecimal othrChkAmt = in.getOthrChkAmt() != null ? in.getOthrChkAmt() : BigDecimal.ZERO;

    // 수표입금금액이 있는 경우 자금화 등록
    if (chkAmt.compareTo(BigDecimal.ZERO) > 0 || othrChkAmt.compareTo(BigDecimal.ZERO) > 0) {

      // 당행수표 자금화 등록
      if (chkAmt.compareTo(BigDecimal.ZERO) > 0) {
        ArrChkTxMngrIn arrChkTxMngrIn = new ArrChkTxMngrIn();
        arrChkTxMngrIn.setInstCd(ServiceContext.getInstCode());
        arrChkTxMngrIn.setChkNbr(in.getChkNbr());
        arrChkTxMngrIn.setArrId(arr.getArrId());
        arrChkTxMngrIn.setTxDt(tx.getTxDt());
        arrChkTxMngrIn.setTxSeqNbr(tx.getTxSeqNbr());
        arrChkTxMngrIn.setTxAmt(chkAmt);
        arrChkTxMngrIn.setChkIssueBnkCd(in.getChkIssueBnkCd());
        arrChkTxMngrIn.setCptlztnYn(CCM01.YES);  // 당행수표는 즉시 자금화
        arrChkTxMngrIn.setCptlztnDt(tx.getTxDt());

        _getArrChkTxMngr().registerStChkCptlztnM(arrChkTxMngrIn);
      }

      // 타점권수표 자금화 등록
      if (othrChkAmt.compareTo(BigDecimal.ZERO) > 0) {
        ArrChkTxMngrIn arrChkTxMngrIn = new ArrChkTxMngrIn();
        arrChkTxMngrIn.setInstCd(ServiceContext.getInstCode());
        arrChkTxMngrIn.setChkNbr(in.getOthrChkNbr());
        arrChkTxMngrIn.setArrId(arr.getArrId());
        arrChkTxMngrIn.setTxDt(tx.getTxDt());
        arrChkTxMngrIn.setTxSeqNbr(tx.getTxSeqNbr());
        arrChkTxMngrIn.setTxAmt(othrChkAmt);
        arrChkTxMngrIn.setChkIssueBnkCd(in.getOthrChkIssueBnkCd());
        arrChkTxMngrIn.setCptlztnYn(CCM01.NO);   // 타점권수표는 자금화 대기
        arrChkTxMngrIn.setCptlztnDt(in.getCptlztnDt());

        _getArrChkTxMngr().registerStChkCptlztnM(arrChkTxMngrIn);
      }
    }
  }

  /**
   * Send SMS notification
   */
  private void _sendSMS(DemandDepositDepositInput in, ArrReal arr, ArrTx tx) throws BizApplicationException {
    /*
     * @SPEC-START 3.4.1 SMS 입금완료 메시지 작성
     * ──────────────────────────────────────────
     * 조건: 메시지코드 = 현금입금
     * 처리: 계좌번호 마스킹 처리 및 메시지 형식 적용
     * 예외: 메시지 작성 실패 시 예외 발생
     * @SPEC-END
     */
    try {
      String custId = arr.getMainArrCustId();
      if (StringUtils.isEmpty(custId)) {
        return;
      }

      // 고객 조회
      Cust cust = _getCustMngr().getCust(custId);
      if (cust == null) {
        return;
      }

      // 통지 정보 객체 생성
      NoticeToActorIO noticeIO = new NoticeToActorIO();
      noticeIO.setNoticeTrgtTpCd(NoticeTrgtTpEnum.CUST.getValue());
      noticeIO.setNoticeTrgtId(custId);
      noticeIO.setDemandDeptId(ServiceContext.getDeptId());
      noticeIO.setNoticeImdcyCd(NoticeImdcyEnum.REAL_TIME_NOTICE.getValue());
      noticeIO.setNoticeMsgCd("CASH_DEPOSIT");

      // 확장 속성 목록 설정 (메시지에 포함될 변수)
      List<NoticeXtnAtrbtIO> xtnAtrbtList = new ArrayList<>();

      // 계좌번호 (마스킹 처리)
      NoticeXtnAtrbtIO acctNbrXtn = new NoticeXtnAtrbtIO();
      acctNbrXtn.setXtnAtrbtNm(ActorNoticeXtnAtrbNmEnum.ACCT_NBR.getValue());
      acctNbrXtn.setXtnAtrbtCntnt(_maskAcctNbr(arr.getAcctNbr()));
      xtnAtrbtList.add(acctNbrXtn);

      // 거래금액
      NoticeXtnAtrbtIO txAmtXtn = new NoticeXtnAtrbtIO();
      txAmtXtn.setXtnAtrbtNm(ActorNoticeXtnAtrbNmEnum.TX_AMT.getValue());
      txAmtXtn.setXtnAtrbtCntnt(String.format("%,.0f", tx.getTxAmt()));
      xtnAtrbtList.add(txAmtXtn);

      // 거래후잔액
      NoticeXtnAtrbtIO txAfBalXtn = new NoticeXtnAtrbtIO();
      txAfBalXtn.setXtnAtrbtNm(ActorNoticeXtnAtrbNmEnum.TX_AF_BAL.getValue());
      txAfBalXtn.setXtnAtrbtCntnt(String.format("%,.0f", tx.getTxAfBal()));
      xtnAtrbtList.add(txAfBalXtn);

      // 거래일자
      NoticeXtnAtrbtIO txDtXtn = new NoticeXtnAtrbtIO();
      txDtXtn.setXtnAtrbtNm(ActorNoticeXtnAtrbNmEnum.TX_DT.getValue());
      txDtXtn.setXtnAtrbtCntnt(tx.getTxDt());
      xtnAtrbtList.add(txDtXtn);

      noticeIO.setXtnAtrbtList(xtnAtrbtList);

      // 통지 요청
      _getNotice().requestToActor(noticeIO);

    } catch (Exception e) {
      // SMS 발송 실패는 거래 실패가 아니므로 로깅만 수행
      logger.warn("SMS notification failed - AcctNbr: {}, Error: {}", arr.getAcctNbr(), e.getMessage());
    }
  }

  /**
   * Assemble service output
   */
  private DemandDepositDepositOutput _makeServiceOutput(String crncyCd, ArrTx tx) throws BizApplicationException {
    DemandDepositDepositOutput out = new DemandDepositDepositOutput();

    /*
     * @SPEC-START 3.5.1 출력 조립
     * ──────────────────────────────────────────
     * 거래일자, 거래일련번호, 거래시간, 거래후잔액, 고객명, 거래지점명, 전표번호 설정
     * @SPEC-END
     */
    ArrReal arr = tx.getArr();

    // 거래일자
    out.setTxDt(tx.getTxDt());

    // 거래일련번호
    out.setTxSeqNbr(tx.getTxSeqNbr());

    // 거래시간
    out.setTxHms(tx.getTxHms());

    // 거래후잔액
    ArrBal principalBal = _getArrBalMngr().getArrPrincipalBal(arr, crncyCd);
    out.setTxAfBal(principalBal != null ? principalBal.getLastBal() : tx.getTxAfBal());

    // 고객명
    String custId = arr.getMainArrCustId();
    Cust cust = _getCustMngr().getCust(custId);
    out.setCustNm(cust != null ? cust.getName() : null);

    // 거래지점명
    String deptId = ServiceContext.getDeptId();
    DeptCm dept = _getDeptCmMngr().getDept(deptId);
    out.setTxDeptNm(dept != null ? dept.getDeptNm() : null);

    // 전표번호 (거래일자 + 거래일련번호 조합)
    out.setSlipNbr(tx.getTxDt() + "-" + String.format("%06d", tx.getTxSeqNbr()));

    // 추가 정보
    out.setAcctNbr(arr.getAcctNbr());
    out.setTxAmt(tx.getTxAmt());

    return out;
  }

  /**
   * 계좌번호 마스킹 처리
   */
  private String _maskAcctNbr(String acctNbr) {
    if (StringUtils.isEmpty(acctNbr) || acctNbr.length() < 8) {
      return acctNbr;
    }
    // 앞 4자리와 뒤 4자리만 보여주고 중간은 마스킹
    int len = acctNbr.length();
    StringBuilder masked = new StringBuilder();
    masked.append(acctNbr.substring(0, 4));
    for (int i = 4; i < len - 4; i++) {
      masked.append("*");
    }
    masked.append(acctNbr.substring(len - 4));
    return masked.toString();
  }

  /**
   * Get arrangement
   */
  private ArrReal _getArr(String acctNbr) throws BizApplicationException {
    ArrReal arr = _getArrMngr().getArrRealByAcctNbr(acctNbr, null);
    if (arr == null) {
      throw new BizApplicationException("AAPARE0007", new Object[] {acctNbr});
    }
    return arr;
  }

  // Dependency getter methods
  private ArrMngr _getArrMngr() {
    if (arrMngr == null) {
      arrMngr = CbbApplicationContext.getBean(ArrMngr.class);
    }
    return arrMngr;
  }

  private ArrTxMngr _getArrTxMngr() {
    if (arrTxMngr == null) {
      arrTxMngr = CbbApplicationContext.getBean(ArrTxMngr.class);
    }
    return arrTxMngr;
  }

  private ArrBalMngr _getArrBalMngr() {
    if (arrBalMngr == null) {
      arrBalMngr = CbbApplicationContext.getBean(ArrBalMngr.class);
    }
    return arrBalMngr;
  }

  private ArrSrvcCntr _getArrSrvcCntr() {
    if (arrSrvcCntr == null) {
      arrSrvcCntr = CbbApplicationContext.getBean(ArrSrvcCntr.class);
    }
    return arrSrvcCntr;
  }

  private CustMngr _getCustMngr() {
    if (custMngr == null) {
      custMngr = CbbApplicationContext.getBean(CustMngr.class);
    }
    return custMngr;
  }

  private DeptCmMngr _getDeptCmMngr() {
    if (deptCmMngr == null) {
      deptCmMngr = CbbApplicationContext.getBean(DeptCmMngr.class);
    }
    return deptCmMngr;
  }

  private AprvlCnd _getAprvlCnd() {
    if (aprvlCnd == null) {
      aprvlCnd = CbbApplicationContext.getBean(AprvlCnd.class);
    }
    return aprvlCnd;
  }

  private DpstDormantSvc _getDpstDormantSvc() {
    if (dpstDormantSvc == null) {
      dpstDormantSvc = CbbApplicationContext.getBean(DpstDormantSvc.class);
    }
    return dpstDormantSvc;
  }

  private DpstWhdrwlSvc _getDpstWhdrwlSvc() {
    if (dpstWhdrwlSvc == null) {
      dpstWhdrwlSvc = CbbApplicationContext.getBean(DpstWhdrwlSvc.class);
    }
    return dpstWhdrwlSvc;
  }

  private ArrChkTxMngr _getArrChkTxMngr() {
    if (arrChkTxMngr == null) {
      arrChkTxMngr = CbbApplicationContext.getBean(ArrChkTxMngr.class);
    }
    return arrChkTxMngr;
  }

  private Notice _getNotice() {
    if (notice == null) {
      notice = CbbApplicationContext.getBean(Notice.class);
    }
    return notice;
  }
}
