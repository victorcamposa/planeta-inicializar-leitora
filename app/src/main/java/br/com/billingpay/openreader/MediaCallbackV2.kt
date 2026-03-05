package br.com.billingpay.openreader


import android.util.Log
import br.inf.planeta.extra.Apdu
import br.inf.planeta.extra.TransactionDetails
import br.inf.planeta.vlibconfig.Action
import br.inf.planeta.vlibconfig.interfaces.IMediaCallback
import br.inf.planeta.vlibconfig.interfaces.IReader

// Import adicionado
class MediaCallbackV2(clReader: IReader?, closedLoopSamReader: IReader) : IMediaCallback {
    var clReader: IReader?
    var closedLoopSamReader: IReader?

    init {
        closedLoopSamReader.setApduTimeout(1000)
        closedLoopSamReader.sCardTransmit(Apdu.samAtr)

        try {
            Thread.sleep(100)
        } catch (e: InterruptedException) {
            Log.e(TAG, "MediaCallbackV2: ", e)
        }

        closedLoopSamReader.sCardTransmit(
            byteArrayOf(
                0x00,
                0x50,
                0x97.toByte(),
                0x02,
                0x08,
                0x43,
                0x48,
                0x47,
                0x41,
                0x54,
                0x52,
                0x58,
                0x43
            )
        )

        try {
            Thread.sleep(100)
        } catch (e: InterruptedException) {
            Log.e(TAG, "MediaCallbackV2: ", e)
        }

        closedLoopSamReader.sCardTransmit(Apdu.samAtr)
        this.clReader = clReader
        this.closedLoopSamReader = closedLoopSamReader
    }

    override fun detected(cardinfo: ByteArray): Action {
        Log.i(TAG, "cardDetected 1")


        //        MainActivity.instance.waitCardRemove();
        return Action.RestartPolling
    }

    override fun error(res: Int, emvTransactionDetails: TransactionDetails?): Action {

        return Action.RestartPolling
    }

    override fun notFound() {
        try {
            Log.e(TAG, "notFound: ")
        } catch (e: Exception) {
            Log.e(TAG, "notFound: ", e)
        }
    }

    companion object {
        private const val TAG = "MediaCallbackV2"
        @JvmField
        var lastUid: ByteArray? = null
        @JvmField
        var lastPAN: String = ""
    }
}