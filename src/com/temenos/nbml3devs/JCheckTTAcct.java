package com.temenos.nbml3devs;

import java.io.IOException;

import com.temenos.api.TField;
import com.temenos.api.TStructure;
import com.temenos.api.TValidationResponse;
import com.temenos.t24.api.complex.eb.templatehook.TransactionContext;
import com.temenos.t24.api.hook.system.RecordLifecycle;
import com.temenos.t24.api.records.account.AccountRecord;
import com.temenos.t24.api.records.fundstransfer.FundsTransferRecord;
import com.temenos.t24.api.records.teller.Account1Class;
import com.temenos.t24.api.records.teller.TellerRecord;
import com.temenos.t24.api.system.DataAccess;

/**
 * TODO: Document me!
 * Check teller txn not within deposit series
 * @author goladejo
 *
 */
public class JCheckTTAcct extends RecordLifecycle {

    @Override
    public TValidationResponse validateRecord(String application, String currentRecordId, TStructure currentRecord,
            TStructure unauthorisedRecord, TStructure liveRecord, TransactionContext transactionContext) {
        // TODO Auto-generated method stub
        String allowedCateg = "";
        boolean result1 = false;
        boolean result2 = false;
        
        DataAccess ds = new DataAccess(this);
        TellerRecord teRec = new TellerRecord(currentRecord);
        try {
            allowedCateg = application;
            if (application.equalsIgnoreCase("TELLER")) {

                TField debAcctField = teRec.getAccount2();
                Account1Class credAcctField1 = teRec.getAccount1(0);
                TField credAcctField = credAcctField1.getAccount1();
                
                String debAcct = debAcctField.getValue();
                String credAct = credAcctField.getValue();

                if (debAcct != null) {
                    AccountRecord debAcctRec = new AccountRecord(ds.getRecord("ACCOUNT", debAcct));
                    result1 = com.temenos.nbml3devs.JCheckAcctCateg.checkAccount(debAcctRec);
                }

                if (credAct != null) {
                    AccountRecord credAcctRec = new AccountRecord(ds.getRecord("ACCOUNT", credAct));
                    result2 = com.temenos.nbml3devs.JCheckAcctCateg.checkAccount(credAcctRec);
                } 

                if (result1) {
                    debAcctField.setError("TT-TT.INVALID.TXN.ACCT");
                }
                
                if (result2 ) {
                    credAcctField.setError("TT-TT.INVALID.TXN.ACCT");
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return teRec.getValidationResponse();
    }

}
