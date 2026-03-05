package br.com.billingpay.openreader

import android.hardware.usb.UsbDevice
import android.os.Bundle
import android.util.AndroidRuntimeException
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.inf.planeta.readers.interfaces.IReaderCallback
import br.inf.planeta.vlibconfig.VLibConfig
import br.inf.planeta.vlibconfig.interfaces.IReader
import br.inf.planeta.vlibservice.VLibWorker
import br.inf.planeta.vlibservice.VLibWorkerStatus

class MainActivity : AppCompatActivity() {

    val TAG = "MainActivity"

    var vlibWorker: VLibWorker? = null
        private set
    var vlibConfig: VLibConfig? = null

    var button: Button? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        button = findViewById<Button>(R.id.button)

        button?.setOnClickListener {
            try {

                vlibWorker?.startPolling()
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao clicar no botão: ${e.message}")
            }
        }


        startVLibWorker()


    }


    @Throws(Exception::class)
    fun startVLibWorker() {
        try {

            // TODO: 12/07/2023 Voltar apos testes

//        downloadOvpnFile();
            if (vlibWorker == null) {
                Log.d(TAG, "startVLibWorker: ")
                vlibConfig = VLibConfig()
                vlibConfig!!.retail.syncTransactionNumberOfTries = 1
                vlibConfig!!.retail.syncTransactionTimeoutRetry = 20

                //                vlibConfig.connectivity.serverPort = Integer.parseInt(defaultValues.get("pmsPort").toString());
                vlibConfig!!.disableSamUpdate = true
                vlibConfig!!.deviceId = "123"
                vlibConfig!!.pollingFrequency = 200
                vlibConfig!!.pollingMaxWaitTime = 0
                //                if (BuildConfig.DEBUG) {
//                    vlibConfig.apduDebug = true;
//                    vlibConfig.debug = true;
//                } else {
//                    vlibConfig.apduDebug = false;
//                    vlibConfig.debug = false;
//                }
                vlibConfig!!.terminalId = "123"
                //                vlibConfig.retailTransaction = false;
                vlibConfig!!.skipUsbPermissionDialog = false
                vlibConfig!!.retail.syncTransactionNumberOfTries = 1
                vlibConfig!!.retail.syncTransactionTimeoutRetry = 5 // 5 segundos

                // 0 -> Default,
                // 1 -> Enquanto lê o cartão tenta já abrir conexão com o PSP para ganhar tempo,
                // 2 -> Tenta sempre manter a conexão aberta
//                vlibConfig.connectivity.connectionMode = 0;
//                // Tempo entre pings para manter conexão aberta
//                vlibConfig.connectivity.pingSilence = 5;
                // Tempo do cache do DNS
                vlibConfig!!.connectivity.dnsTTL = 86400
                vlibConfig!!.disableInternalMux = false
                vlibConfig!!.enableTestKeys = false
                vlibConfig!!.enableTransactionDump = false

                //configuração de retry para update do sam
                vlibConfig!!.connectivity.samUpdateInterval = 14400
                vlibConfig!!.connectivity.ulibTries = 5
                vlibConfig!!.transit.maxOfflineTime = Int.MAX_VALUE
                vlibConfig!!.transit.maxOfflineTaps = Int.MAX_VALUE

//                vlibConfig.retailTransaction = true;
//                vlibConfig.retail.syncTransactionTimeoutRetry = 0;
//                vlibConfig.retail.autoApproveTransactionTimeout = 0;
//                vlibConfig.retail.syncTransactionTimeBetweenRetry = 0;
                vlibWorker = VLibWorker(this, vlibConfig)

//                vlibWorker.enableLogger(this.getCacheDir().getPath() ,"https://sms.planeta.inf.br:443/integration/files");
                vlibWorker!!.autoDetectReader(object : IReaderCallback {
                    override fun disconnected(usbDevice: UsbDevice) {
                        try {
                            Log.d(TAG, "disconnected: USB DESCONECTADA")
                            Thread.sleep(3000)
                        } catch (e: RuntimeException) {
                            Log.e(TAG, "disconnected: ", e)
                        } catch (e: InterruptedException) {
                            Log.e(TAG, "disconnected: ", e)
                        }
                        throw AndroidRuntimeException("ERRO LEITORA DESCONECTADA")
                    }

                    override fun searching() {}
                    override fun notFound() {}
                    override fun detected(readers: ArrayList<IReader>) {
                        if (readers.size > 0) {
                            try {
                                if (vlibWorker!!.status == VLibWorkerStatus.Configured) {
                                    vlibWorker!!.setEMVCallback(EMVCallback())
                                    vlibWorker!!.setMediaCallback(
                                        MediaCallbackV2(
                                            vlibWorker!!.contactlessReader,
                                            vlibWorker!!.samReader
                                        )
                                    )

                                    Log.e(TAG, "startVLibWorker -> OK")
                                    vlibWorker!!.start()
                                    Log.d(TAG, "detected: " + vlibWorker!!.status.toString())
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "startVLibWorker: ", e)
                                throw RuntimeException(e)
                            }
                        }
                    }
                })
            } else {
                Log.e(TAG, "startVLibWorker: VLIB JA ESTA INICIALIZADA")
            }


        } catch (e: Exception) {
            Log.e(TAG, "startVLibWorker: ", e)
        }
    }


}