package com.stockease.inventory.ui.reports

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.stockease.inventory.databinding.ActivityDailyReportBinding
import com.stockease.inventory.viewmodel.DailyReportViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDailyReportBinding
    private val viewModel: DailyReportViewModel by viewModels()
    private lateinit var soldItemsAdapter: SoldItemsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()

        val today = Calendar.getInstance()
        setupUIForDate(today)

        viewModel.report.observe(this) { report ->
            if (report != null) {
                val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

                binding.totalRevenueValue.text = currencyFormat.format(report.totalRevenue)
                binding.totalCostValue.text = currencyFormat.format(report.totalCost)
                binding.totalProfitValue.text = currencyFormat.format(report.totalProfit)

                if (report.soldItems.isNotEmpty()) {
                    soldItemsAdapter.submitList(report.soldItems)
                    binding.soldItemsRecyclerView.visibility = View.VISIBLE
                    binding.noSalesText.visibility = View.GONE
                } else {
                    binding.soldItemsRecyclerView.visibility = View.GONE
                    binding.noSalesText.visibility = View.VISIBLE
                }
            } else {
                // Handle null report case
                binding.soldItemsRecyclerView.visibility = View.GONE
                binding.noSalesText.visibility = View.VISIBLE
            }
        }

        viewModel.generateReportForDay(today)
    }

    private fun setupRecyclerView() {
        soldItemsAdapter = SoldItemsAdapter()
        binding.soldItemsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@DailyReportActivity)
            adapter = soldItemsAdapter
        }
    }

    private fun setupUIForDate(date: Calendar) {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        binding.reportDateText.text = "Report for: ${dateFormat.format(date.time)}"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}