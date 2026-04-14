package com.temenos.nbml3devs;

import java.util.List;

import com.temenos.api.TField;
import com.temenos.api.TStructure;
import com.temenos.api.TValidationResponse;
import com.temenos.t24.api.arrangement.accounting.Contract;
import com.temenos.t24.api.complex.eb.templatehook.TransactionContext;
import com.temenos.t24.api.hook.system.RecordLifecycle;
import com.temenos.t24.api.party.Customer;
import com.temenos.t24.api.records.aaarrangement.AaArrangementRecord;
import com.temenos.t24.api.records.aaarrangementactivity.AaArrangementActivityRecord;
import com.temenos.t24.api.records.aaarrangementactivity.CustomerClass;
import com.temenos.t24.api.records.aaprddesinterest.AaPrdDesInterestRecord;
import com.temenos.t24.api.records.aaprddessettlement.AaPrdDesSettlementRecord;
import com.temenos.t24.api.records.account.AccountRecord;
import com.temenos.t24.api.system.DataAccess;

/**
 * TODO: Document me! Validate if the customer has not more than one active
 * pdayday loan
 * 
 * @author goladejo
 *
 */
public class JValPaydayLoan extends RecordLifecycle {

    static String validprod = "NBM.IND.PAY.DAY";
    //test with CONSUMER.LOAN
    //static String validprod = "CONSUMER.LOAN";

    @Override
    public TValidationResponse validateRecord(String application, String currentRecordId, TStructure currentRecord,
            TStructure unauthorisedRecord, TStructure liveRecord, TransactionContext transactionContext) {
        // TODO Auto-generated method stub

        DataAccess da = new DataAccess(this);

        AaArrangementActivityRecord aaRec = new AaArrangementActivityRecord(currentRecord);
        List<CustomerClass> custID = aaRec.getCustomer();
        TField dprod = aaRec.getProduct();
        String product = dprod.getValue();

        if (product.equalsIgnoreCase(validprod)) {
            CustomerClass oneCus = custID.get(0);
            TField oneCusField = oneCus.getCustomer();
            String actualID = oneCusField.getValue();

            Customer cus = new Customer(this);
            cus.setCustomerId(actualID);
            try {
                List<String> accList = cus.getAccountNumbers();
                for (String accId : accList) {

                    AccountRecord acRec = new AccountRecord(da.getRecord("ACCOUNT", accId));
                    String categCode = acRec.getCategory().getValue();
                    String arrID = acRec.getArrangementId().getValue();
                    if (!arrID.isEmpty()) {
                        boolean check = checkArrStatus(arrID);
                        if (check) {
                            // throw error
                            dprod.setError("AA-AA.MULT.PROD");
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

        return aaRec.getValidationResponse();
    }

    /**
     * check current arr
     */
    private boolean checkArrStatus(String ArrangementID) {
        // TODO Auto-generated method stub
        DataAccess ds = new DataAccess(this);
        boolean res = false;
        String validprod1 = "NBM.IND.PAY.DAY";
        //String validprod1 = "CONSUMER.LOAN";
        AaArrangementRecord arrRec = new AaArrangementRecord(ds.getRecord("AA.ARRANGEMENT", ArrangementID));
        //Contract contractObj = new Contract(this);
        //contractObj.setContractId(ArrangementID)
        //List<AaPrdDesInterestRecord> aaIntRec = contractObj.getInterestCondition("PRINCIPALINT");
        //List<AaPrdDesSettlementRecord> aaIntRecs = contractObj.get RepaymentCondition("SETTLEMENT");
        //String dayBasis = aaIntRec.get(0).getDayBasis().getValue();
                
        String loanProd = arrRec.getProduct().get(0).getProduct().getValue();
        String arrStatus = arrRec.getArrStatus().getValue();
        if ((loanProd.equalsIgnoreCase(validprod1) && ((arrStatus.equalsIgnoreCase("CURRENT")) || (arrStatus.equalsIgnoreCase("EXPIRED"))))) {
            res = true;
        }
        return res;
    }

}
