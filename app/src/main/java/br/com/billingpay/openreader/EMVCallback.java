package br.com.billingpay.openreader;

import br.inf.planeta.extra.EMVTransactionDetails;
import br.inf.planeta.vlibconfig.Action;
import br.inf.planeta.vlibconfig.interfaces.IEMVCallback;

public class EMVCallback implements IEMVCallback {
    private static final String TAG = "EMVCallback";

    final int VLIB_CLOSE_EXTRA_DATA = 1;
    final int VLIB_EXTRA_TAG_PAN_INDEX = 0x1F1D;
    byte[] receipt = new byte[4096];

    @Override
    public Action transactionResult(EMVTransactionDetails s) {



        return Action.RestartPolling;
    }

    @Override
    public void transactionValidated() {

    }

    @Override
    public Action error(EMVTransactionDetails emvTransactionDetails) {

        return Action.RestartPolling;
    }
}