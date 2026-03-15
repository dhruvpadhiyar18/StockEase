package com.stockease.inventory.ui.dashboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.stockease.inventory.R
import com.stockease.inventory.databinding.ActivityDashboardBinding
import com.stockease.inventory.ui.products.AddProductActivity
import com.stockease.inventory.ui.products.ProductListActivity
import com.stockease.inventory.ui.reports.DailyReportActivity
import com.stockease.inventory.ui.reports.LowStockActivity
import com.stockease.inventory.ui.sales.SalesActivity
import com.stockease.inventory.ui.settings.SettingsActivity
import com.stockease.inventory.ui.stock.StockUpdateActivity
import com.stockease.inventory.viewmodel.DashboardViewModel
import java.util.concurrent.TimeUnit

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // We can handle the case where the user denies the permission if needed,
        // but for now, we just request it.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeDashboard()
        checkTrialStatus()
    }

    private fun checkTrialStatus() {
        val prefs = getSharedPreferences("TRIAL_PREFS", Context.MODE_PRIVATE)
        val isPremium = prefs.getBoolean("IS_PREMIUM", false)

        if (isPremium) {
            // If the user is premium, unlock the app and skip all trial checks.
            enableSoftLock(false)
            return
        }

        val trialStartDate = prefs.getLong("TRIAL_START_DATE", 0L)

        if (trialStartDate == 0L) {
            // This should not happen if login is correct, but as a fallback, lock the app.
            enableSoftLock(true)
            return
        }

        val daysPassed = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - trialStartDate)

        if (daysPassed > 30) { // The check is now restored to 30 days.
            enableSoftLock(true) // Trial is over
        } else {
            enableSoftLock(false) // Trial is active
        }
    }

    private fun enableSoftLock(lock: Boolean) {
        if (lock) {
            // TODO: Add a TextView to your activity_dashboard.xml with this ID
            // binding.trialExpiredBanner.visibility = View.VISIBLE

            binding.fabAddProduct.isEnabled = false
            binding.productsCard.isEnabled = false
            binding.stockUpdateButton.isEnabled = false
            binding.salesButton.isEnabled = false
            binding.lowStockCard.isEnabled = false
            binding.dailyReportButton.isEnabled = false
        } else {
            // If you add the banner, make sure to hide it here.
            // binding.trialExpiredBanner.visibility = View.GONE

            binding.fabAddProduct.isEnabled = true
            binding.productsCard.isEnabled = true
            binding.stockUpdateButton.isEnabled = true
            binding.salesButton.isEnabled = true
            binding.lowStockCard.isEnabled = true
            binding.dailyReportButton.isEnabled = true
        }
    }

    private fun initializeDashboard() {
        setSupportActionBar(binding.toolbar)
        observeViewModel()
        setupClickListeners()
        askForNotificationPermission()
    }

    private fun observeViewModel() {
        viewModel.totalProductsCount.observe(this) { count ->
            binding.productCountValue.text = count?.toString() ?: "0"
        }

        viewModel.lowStockCount.observe(this) { count ->
            binding.lowStockCountValue.text = count?.toString() ?: "0"
        }
    }

    private fun setupClickListeners() {
        binding.fabAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        binding.productsCard.setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        binding.stockUpdateButton.setOnClickListener {
            startActivity(Intent(this, StockUpdateActivity::class.java))
        }

        binding.salesButton.setOnClickListener {
            startActivity(Intent(this, SalesActivity::class.java))
        }

        binding.lowStockCard.setOnClickListener {
            startActivity(Intent(this, LowStockActivity::class.java))
        }

        binding.dailyReportButton.setOnClickListener {
            startActivity(Intent(this, DailyReportActivity::class.java))
        }
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
