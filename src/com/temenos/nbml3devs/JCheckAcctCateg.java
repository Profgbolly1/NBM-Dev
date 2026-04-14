package com.temenos.nbml3devs;

import java.io.IOException;
import com.temenos.api.TField;
import com.temenos.api.TStructure;
import com.temenos.api.TValidationResponse;
import com.temenos.t24.api.complex.eb.templatehook.TransactionContext;
import com.temenos.t24.api.hook.system.RecordLifecycle;
import com.temenos.t24.api.records.account.AccountRecord;
import com.temenos.t24.api.records.fundstransfer.FundsTransferRecord;
import com.temenos.t24.api.records.teller.TellerRecord;
import com.temenos.t24.api.system.DataAccess;

/**
 * TODO: Document me!
 * Check FT transaction if category is not a deposit series1
 * @author goladejo
 *
 */
public class JCheckAcctCateg extends RecordLifecycle {

    @Override
    public TValidationResponse validateRecord(String application, String currentRecordId, TStructure currentRecord,
            TStructure unauthorisedRecord, TStructure liveRecord, TransactionContext transactionContext) {
        // TODO Auto-generated method stub

        @SuppressWarnings("unused")
        String allowedCateg = "";
        boolean result1 = false;
        boolean result2 = false;
        allowedCateg = "hold";
        DataAccess ds = new DataAccess(this);
        FundsTransferRecord ftRec = new FundsTransferRecord(currentRecord);
        try {
            allowedCateg = application;
            if (application.equalsIgnoreCase("FUNDS.TRANSFER")) {

                TField debAcctField = ftRec.getDebitAcctNo();
                TField credAcctField = ftRec.getCreditAcctNo();

                String debAcct = debAcctField.getValue();
                String credAct = credAcctField.getValue();

                if (debAcct != null) {
                    AccountRecord debAcctRec = new AccountRecord(ds.getRecord("ACCOUNT", debAcct));
                    result1 = checkAccount(debAcctRec);
                }

                if (credAct != null) {
                    AccountRecord credAcctRec = new AccountRecord(ds.getRecord("ACCOUNT", credAct));
                    result2 = checkAccount(credAcctRec);
                }

                if (result1) {
                    debAcctField.setError("FT-FT.INVALID.TXN.ACCT");
                }
                if (result2 ) {
                    credAcctField.setError("FT-FT.INVALID.TXN.ACCT");
                }
                
            }
        } catch (Exception e) {
            //throw new RuntimeException(new IOException("Error reading account record: " + e.getMessage(), e));
            System.out.println(e.getMessage());
        }

        return ftRec.getValidationResponse();
    }

    /**
     * @param debAcctRec
     * @return
     */
    static boolean checkAccount(AccountRecord debAcctRec) {
        // TODO Auto-generated method stub
        boolean res = false;
        String categs = debAcctRec.getCategory().getValue();
        int catCode = Integer.valueOf(categs);
        if ((catCode > 6600) && (catCode < 6699)) {
            res = true;
        }
        return res;
    }

}
