package com.nimons360.app.ui.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nimons360.app.MyApplication
import com.nimons360.app.databinding.DialogNoInternetBinding
import kotlinx.coroutines.launch

/**
 * - Base Activity yang secara otomatis menampilkan dan menyembunyikan dialog "Disconnected" ketika status koneksi internet berubah.
 * - Semua Activity di aplikasi ini harus mengextend [BaseActivity] sebagai pengganti [AppCompatActivity].
 */
abstract class BaseActivity : AppCompatActivity() {

    private var noInternetDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeNetworkStatus()
    }

    // Network observer

    private fun observeNetworkStatus() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                MyApplication.networkMonitor.isConnected.collect { isConnected ->
                    runOnUiThread {
                        if (isConnected) {
                            hideNoInternetDialog()
                        } else {
                            showNoInternetDialog()
                        }
                    }
                }
            }
        }
    }

    private fun showNoInternetDialog() {
        if (noInternetDialog?.isShowing == true) return
        if (isFinishing || isDestroyed) return

        val binding = DialogNoInternetBinding.inflate(layoutInflater)

        noInternetDialog = Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(binding.root)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setCancelable(false)
            setCanceledOnTouchOutside(false)
            show()
        }
    }

    private fun hideNoInternetDialog() {
        noInternetDialog?.dismiss()
        noInternetDialog = null
    }

    // Utility

    /**
     * - Kembalikan true jika saat ini perangkat terhubung ke internet.
     * - Berguna sebelum melakukan request ke server dari suatu event.
     */
    protected fun isNetworkAvailable(): Boolean =
        MyApplication.networkMonitor.isConnected.value

    override fun onDestroy() {
        super.onDestroy()
        // Pastikan tidak ada window leak
        noInternetDialog?.dismiss()
        noInternetDialog = null
    }
}
