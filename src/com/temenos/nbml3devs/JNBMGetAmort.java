package com.temenos.nbml3devs;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.temenos.api.TField;
import com.temenos.api.TStructure;
import com.temenos.t24.api.arrangement.accounting.Contract;
import com.temenos.t24.api.complex.aa.contractapi.BalanceMovement;
import com.temenos.t24.api.complex.eb.enquiryhook.EnquiryContext;
import com.temenos.t24.api.complex.eb.enquiryhook.FilterCriteria;
import com.temenos.t24.api.hook.system.Enquiry;
import com.temenos.t24.api.records.aaaccountdetails.AaAccountDetailsRecord;
import com.temenos.t24.api.records.aabilldetails.AaBillDetailsRecord;
import com.temenos.t24.api.records.aabilldetails.PropertyClass;
import com.temenos.t24.api.records.aachargedetails.AaChargeDetailsRecord;
import com.temenos.t24.api.records.aaprddestermamount.AaPrdDesTermAmountRecord;
import com.temenos.t24.api.records.dates.DatesRecord;
import com.temenos.t24.api.system.DataAccess;

/**
 * TODO: Document me! Form outArr for amortization report
 * 
 * @author goladejo
 *
 */
public class JNBMGetAmort extends Enquiry {
 
    static String arr;
    static String outData;
    static String arrFee = "";
    static String newArrFees = "";
    static String procFee = "";
    static String procFees = "";
    static String billType = "";
    static String billType1 = "";
    static float totPer = 0F;
    float finAmt = 0.0F;
    float totAmt = 0.0F;
    float bals = 0.0F;
    final String[] accType = { "ACCMGMTFEE", "ACCARRFEE", "ACCNEWARRFEE", "ACCPROCFEE", "ACCPROCFEES",
            "ACCMAINTENANCEFEE" };

    @Override
    public String setValue(String value, String currentId, TStructure currentRecord,
            List<FilterCriteria> filterCriteria, EnquiryContext enquiryContext) {
        // TODO Auto-generated method stub
        arr = value;
        outData = "";
        float arrFeeVal = 0F;
        String arrProcFee = "";
        String otherDet = "";
        float getAccrBal = 0F;
        float amortAmt = 0F;
        float mAmort = 0F;

        DataAccess das = new DataAccess(this);
        setFeeName();
        try {
            String names = arr + "-" + arrFee;
            AaChargeDetailsRecord chgdarrFee = new AaChargeDetailsRecord(das.getRecord("AA.CHARGE.DETAILS", names));
            // AaChargeDetailsRecord chgnewArrFees = new
            // AaChargeDetailsRecord(das.getRecord("AA.CHARGE.DETAILS",
            // arr+"-"+arrFee));

            arrFeeVal = getCollectedFee(chgdarrFee, arr);
            arrProcFee = String.valueOf(arrFeeVal);

            otherDet = getOtherInfo(arr);
            getAccrBal = getAccrualBal(arr);
            amortAmt = arrFeeVal - getAccrBal;

            // outData = outData + "#" + otherDet;

            mAmort = getMonthlyVal(totPer, arrFeeVal);
            
        } catch (Exception e) {
            System.out.println("get everything");
        }

        // tenor#montsonbook#monthly.recog#income.recog.till.date#bal.outs
        outData = arrProcFee + "#" + otherDet + "#" + mAmort + "#" + amortAmt + "#" + getAccrBal;

        return outData;
    }

    private float getMonthlyVal(float arn, float arrFeeVal) {
        // TODO Auto-generated method stub
        float mth = 0F;
        try {
            mth = arrFeeVal / arn;
        } catch (Exception e) {
            System.out.println("get monthly val");
        }
        return mth;
    }

    private float getAccrualBal(String arr2) {
        // TODO Auto-generated method stub
        String dateType = "VALUE";
        Contract contract = new Contract(this);
        contract.setContractId(arr2);
        bals = 0;

        try {
            int balLen = accType.length;
            for (int j = 0; j < balLen; j++) {
                String baltype = accType[j];
                List<BalanceMovement> per = contract.getBalanceMovements(baltype, dateType);
                if (!per.isEmpty()) {
                    float accBal = per.get(0).getBalance().floatValue();
                    // sum of total unamortized balances
                    bals += accBal;
                    accBal = 0;
                }
            }
        } catch (Exception e) {
            System.out.println("failed at accrual");
        }

        return bals;
    }

    public String getOtherInfo(String arr2) {

        String info = "";
        String facRepPer = "";

        DataAccess day = new DataAccess(this);

        try {
            Contract contract = new Contract(this);
            contract.setContractId(arr2);

            // DatesRecord date = new DatesRecord(day.getRecord("DATES",
            // contract.getContract().getCoCode()));
            DatesRecord date = new DatesRecord(day.getRecord("DATES", "MW0010001"));

            String today = date.getToday().getValue();
            AaAccountDetailsRecord aaDet = new AaAccountDetailsRecord(day.getRecord("AA.ACCOUNT.DETAILS", arr2));

            String term = contract.getTerm();
            String sDate = contract.getContract().getStartDate().getValue();
            sDate = aaDet.getStartDate().getValue();
            // String mDate = contract.getMaturityDate().toString();

            AaPrdDesTermAmountRecord aaterm = contract.getCommitmentCondition("COMMITMENT");
            String matDate = aaterm.getMaturityDate().getValue();
            // sDate = matDate;
            int daysBtw = 0;
            int monthUsed = 0;

            if (!sDate.isEmpty() && !today.isEmpty()) {
                daysBtw = noOfDaysBetweenTwoDates(sDate, today);
            } else {
                daysBtw = 0;
            }
            // int daysBtw = noOfDaysBetweenTwoDates(sDate, today);
            if (daysBtw > 30) {
                monthUsed = (int) daysBtw / 30;
            } else {
                monthUsed = 0;
            }

            if (!term.isEmpty()) {
                String termType = String.valueOf(term.charAt(term.length() - 1));

                switch (termType) {
                case "M":
                    int months = Integer.valueOf(term.substring(0, term.length() - 1));
                    totPer = months;
                    facRepPer = months + "";
                    break;
                case "Y":
                    int year = Integer.valueOf(term.substring(0, term.length() - 1));
                    totPer = year * 12;
                    facRepPer = (year * 12) + "";
                    break;
                case "D":
                    int days = Integer.valueOf(term.substring(0, term.length() - 1));
                    totPer = days / 30;
                    facRepPer = (days / 30) + "";
                    break;
                default:
                    System.out.println("Do nothing");
                }
            }

            //totPer = Float.valueOf(facRepPer);

            info = facRepPer + "#" + monthUsed;
        } catch (Exception e) {
            System.out.println("failed at get other info");
            info = "";
        }

        return info;
    }

    public float getCollectedFee(AaChargeDetailsRecord chgdarrFee, String arr2) {
        // TODO Auto-generated method stub
        AaBillDetailsRecord billRec;

        DataAccess da = new DataAccess(this);
        Contract cts = new Contract(this);
        cts.setContractId(arr2);

        try {

            float totalPay = cts.getTotalReceivedRepaymentForProperty(arrFee).floatValue();
            totalPay = totalPay + 0;

            List<String> billId = cts.getBillIdsForBillType(billType);

            int billCnt = billId.size();
            String curBill = "";
            if (billCnt > 0) {

                for (int i = 0; i < billCnt; i++) {
                    curBill = billId.get(i);
                    billRec = new AaBillDetailsRecord(da.getRecord("AA.BILL.DETAILS", curBill));
                    List<PropertyClass> pc = billRec.getProperty();
                    TField currppt = pc.get(0).getProperty();
                    String pptVal = currppt.getValue();
                    if (pptVal.equals(arrFee) || pptVal.equals(newArrFees) || pptVal.equals(procFee)
                            || pptVal.equals(procFees)) {
                        float orAmt = Float.parseFloat(pc.get(0).getOrPropAmount().getValue());
                        float osAmt = Float.parseFloat(pc.get(0).getOsPropAmount().getValue());

                        finAmt = orAmt - osAmt;
                        totAmt += finAmt;
                        finAmt = 0;

                        String dueRef = billRec.getDeferReference().getValue();

                    }
                }
            }
        } catch (Exception e) {
            System.out.println("failed at coll fee");
            totAmt = 0;
        }

        return totAmt;
    }

    static public void setFeeName() {
        // TODO Auto-generated method stub MGMTFEE 
        // arrFee = "MAINTENANCEFEE";
        arrFee = "ARRFEE";
        newArrFees = "NEWARRFEE";
        procFee = "PROCFEE";
        procFees = "PROCFEES";
        // billType = "PAYMENT";
        billType = "ACT.CHARGE";
    }

    public int noOfDaysBetweenTwoDates(String startDate, String endDate) {

        int noOfDaysBetween = 0;
        try {

            // Formatting and Parsing the date : (YYYYMMDD) to (YYYY-MM-DD)
            String startDateFormat = startDate.substring(0, 4) + "-" + startDate.substring(4, 6) + "-"
                    + startDate.substring(6, 8);
            String endDateFormat = endDate.substring(0, 4) + "-" + endDate.substring(4, 6) + "-"
                    + endDate.substring(6, 8);

            LocalDate dateBefore = LocalDate.parse(startDateFormat);
            LocalDate dateAfter = LocalDate.parse(endDateFormat);

            // calculating number of days in between
            noOfDaysBetween = (int) ChronoUnit.DAYS.between(dateBefore, dateAfter);
        } catch (Exception ne) {
            noOfDaysBetween = 0;
        }

        return noOfDaysBetween;
    }

}
