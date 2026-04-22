package com.ldapps.winratepro

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

class MainActivity : AppCompatActivity() {

    // Main UI
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tvBalance: TextView
    private lateinit var tvTotalProfit: TextView
    private lateinit var tvTotalLoss: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvMonthLabel: TextView
    private lateinit var tvEntryCount: TextView
    private lateinit var rvTransactions: RecyclerView
    private lateinit var rvMonths: RecyclerView
    private lateinit var fabWin: FloatingActionButton
    private lateinit var fabLoss: FloatingActionButton
    private lateinit var btnMenu: ImageButton

    // Odds Calculator
    private lateinit var tvOddInput: TextView
    private lateinit var tvAmountInput: TextView
    private lateinit var numpadLayout: LinearLayout
    private lateinit var resultCard: LinearLayout
    private lateinit var tvEstPayout: TextView
    private lateinit var tvCalcProfit: TextView
    private lateinit var tvFormula: TextView

    // Numpad buttons
    private lateinit var btn0: Button
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var btn4: Button
    private lateinit var btn5: Button
    private lateinit var btn6: Button
    private lateinit var btn7: Button
    private lateinit var btn8: Button
    private lateinit var btn9: Button
    private lateinit var btnDot: Button
    private lateinit var btnBackspace: Button
    private lateinit var btnDone: Button

    // State: 0 = odd field, 1 = amount field, -1 = none
    private var activeField = -1
    private var oddValue = ""
    private var amountValue = ""

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var monthAdapter: MonthAdapter

    private val colorGreen by lazy { Color.parseColor("#00E676") }
    private val colorRed by lazy { Color.parseColor("#FF5252") }
    private val colorInputActive by lazy { Color.parseColor("#1A2A3A") }
    private val colorInputNormal by lazy { Color.parseColor("#0D0D18") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        initViews()
        setupAdapters()
        setupListeners()
        setupOddsCalculator()
        setupBackPress()
        refreshUI()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        tvBalance = findViewById(R.id.tvBalance)
        tvTotalProfit = findViewById(R.id.tvTotalProfit)
        tvTotalLoss = findViewById(R.id.tvTotalLoss)
        tvDate = findViewById(R.id.tvDate)
        tvMonthLabel = findViewById(R.id.tvMonthLabel)
        tvEntryCount = findViewById(R.id.tvEntryCount)
        rvTransactions = findViewById(R.id.rvTransactions)
        rvMonths = findViewById(R.id.rvMonths)
        fabWin = findViewById(R.id.fabWin)
        fabLoss = findViewById(R.id.fabLoss)
        btnMenu = findViewById(R.id.btnMenu)

        // Odds calculator views
        tvOddInput = findViewById(R.id.tvOddInput)
        tvAmountInput = findViewById(R.id.tvAmountInput)
        numpadLayout = findViewById(R.id.numpadLayout)
        resultCard = findViewById(R.id.resultCard)
        tvEstPayout = findViewById(R.id.tvEstPayout)
        tvCalcProfit = findViewById(R.id.tvProfit)
        tvFormula = findViewById(R.id.tvFormula)

        // Numpad buttons
        btn0 = findViewById(R.id.btn0)
        btn1 = findViewById(R.id.btn1)
        btn2 = findViewById(R.id.btn2)
        btn3 = findViewById(R.id.btn3)
        btn4 = findViewById(R.id.btn4)
        btn5 = findViewById(R.id.btn5)
        btn6 = findViewById(R.id.btn6)
        btn7 = findViewById(R.id.btn7)
        btn8 = findViewById(R.id.btn8)
        btn9 = findViewById(R.id.btn9)
        btnDot = findViewById(R.id.btnDot)
        btnBackspace = findViewById(R.id.btnBackspace)
        btnDone = findViewById(R.id.btnDone)

        tvDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        tvMonthLabel.text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    }

    // ─────────────────────────────────────────────
    // ODDS CALCULATOR
    // ─────────────────────────────────────────────

    private fun setupOddsCalculator() {
        tvOddInput.setOnClickListener {
            activeField = 0
            updateInputHighlight()
            numpadLayout.visibility = View.VISIBLE
        }

        tvAmountInput.setOnClickListener {
            activeField = 1
            updateInputHighlight()
            numpadLayout.visibility = View.VISIBLE
        }

        val digitMap = mapOf(
            btn0 to "0", btn1 to "1", btn2 to "2", btn3 to "3",
            btn4 to "4", btn5 to "5", btn6 to "6", btn7 to "7",
            btn8 to "8", btn9 to "9"
        )
        digitMap.forEach { (btn, digit) -> btn.setOnClickListener { appendDigit(digit) } }

        btnDot.setOnClickListener { appendDot() }
        btnBackspace.setOnClickListener { backspace() }
        btnDone.setOnClickListener { doneEditing() }
    }

    private fun updateInputHighlight() {
        tvOddInput.setBackgroundColor(if (activeField == 0) colorInputActive else colorInputNormal)
        tvAmountInput.setBackgroundColor(if (activeField == 1) colorInputActive else colorInputNormal)
    }

    private fun appendDigit(digit: String) {
        when (activeField) {
            0 -> {
                // ODD field — allow max 2 decimal places
                if (oddValue.contains(".") && oddValue.substringAfter(".").length >= 2) return
                oddValue += digit
                tvOddInput.text = oddValue
            }
            1 -> {
                // STAKE field — integer only, max 7 digits
                if (amountValue.length >= 7) return
                amountValue += digit
                tvAmountInput.text = getString(R.string.rupee_prefix, amountValue)
            }
        }
        calculateResult()
    }

    private fun appendDot() {
        if (activeField != 0) return          // dot only for odd field
        if (oddValue.contains(".")) return    // one dot only
        if (oddValue.isEmpty()) oddValue = "1"
        oddValue += "."
        tvOddInput.text = oddValue
    }

    private fun backspace() {
        when (activeField) {
            0 -> {
                if (oddValue.isNotEmpty()) {
                    oddValue = oddValue.dropLast(1)
                    tvOddInput.text = oddValue.ifEmpty { null }
                    if (oddValue.isEmpty()) tvOddInput.hint = "1.00"
                }
            }
            1 -> {
                if (amountValue.isNotEmpty()) {
                    amountValue = amountValue.dropLast(1)
                    tvAmountInput.text = if (amountValue.isEmpty()) null
                    else getString(R.string.rupee_prefix, amountValue)
                    if (amountValue.isEmpty()) tvAmountInput.hint = "₹0"
                }
            }
        }
        calculateResult()
    }

    private fun doneEditing() {
        activeField = -1
        numpadLayout.visibility = View.GONE
        tvOddInput.setBackgroundColor(colorInputNormal)
        tvAmountInput.setBackgroundColor(colorInputNormal)
        calculateResult()
    }

    private fun calculateResult() {
        val odd = oddValue.toDoubleOrNull()
        val amount = amountValue.toDoubleOrNull()

        if (odd != null && amount != null && odd > 0.0 && amount > 0.0) {
            val payout = odd * amount
            val profit = payout - amount
            val color = if (profit >= 0) colorGreen else colorRed

            tvEstPayout.text = getString(R.string.rupee_prefix, formatAmount(payout))
            tvCalcProfit.text = getString(R.string.rupee_prefix, formatAmount(profit))
            tvFormula.text = getString(R.string.formula_format, oddValue, amountValue)

            tvEstPayout.setTextColor(color)
            tvCalcProfit.setTextColor(color)
            resultCard.visibility = View.VISIBLE
        } else {
            resultCard.visibility = View.GONE
        }
    }

    // ─────────────────────────────────────────────
    // ADAPTERS
    // ─────────────────────────────────────────────

    private fun setupAdapters() {
        transactionAdapter = TransactionAdapter(mutableListOf()) { showDeleteDialog(it) }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = transactionAdapter

        monthAdapter = MonthAdapter(mutableListOf()) { monthData ->
            showMonthDetailDialog(monthData)
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        rvMonths.layoutManager = LinearLayoutManager(this)
        rvMonths.adapter = monthAdapter
    }

    // ─────────────────────────────────────────────
    // LISTENERS
    // ─────────────────────────────────────────────

    private fun setupListeners() {
        btnMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START)
            else
                drawerLayout.openDrawer(GravityCompat.START)
        }
        fabWin.setOnClickListener { showAmountDialog(true) }
        fabLoss.setOnClickListener { showAmountDialog(false) }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    numpadLayout.visibility == View.VISIBLE -> doneEditing()
                    drawerLayout.isDrawerOpen(GravityCompat.START) ->
                        drawerLayout.closeDrawer(GravityCompat.START)
                    else -> { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
                }
            }
        })
    }

    // ─────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────

    private fun showAmountDialog(isWin: Boolean) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_amount)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )

        val tvTitle = dialog.findViewById<TextView>(R.id.tvDialogTitle)
        val etAmount = dialog.findViewById<EditText>(R.id.etAmount)
        val etNote = dialog.findViewById<EditText>(R.id.etNote)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnConfirm = dialog.findViewById<Button>(R.id.btnConfirm)

        if (isWin) {
            tvTitle.text = getString(R.string.add_win)
            tvTitle.setTextColor(colorGreen)
            btnConfirm.setBackgroundColor(Color.parseColor("#00C853"))
            btnConfirm.text = getString(R.string.add_win)
        } else {
            tvTitle.text = getString(R.string.add_loss)
            tvTitle.setTextColor(colorRed)
            btnConfirm.setBackgroundColor(Color.parseColor("#D50000"))
            btnConfirm.text = getString(R.string.add_loss)
        }

        etAmount.requestFocus()
        btnCancel.setOnClickListener { dialog.dismiss() }

        btnConfirm.setOnClickListener {
            val amountStr = etAmount.text.toString().trim()
            if (amountStr.isEmpty()) { etAmount.error = getString(R.string.error_enter_amount); return@setOnClickListener }
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) { etAmount.error = getString(R.string.error_valid_amount); return@setOnClickListener }
            val note = etNote.text.toString().trim().ifEmpty { if (isWin) "Win" else "Loss" }
            dbHelper.insertTransaction(
                Transaction(0, if (isWin) "WIN" else "LOSS", amount, note, System.currentTimeMillis())
            )
            dialog.dismiss()
            refreshUI()
        }
        dialog.show()
    }

    private fun showDeleteDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_title))
            .setMessage(getString(R.string.delete_message, transaction.type, formatAmount(transaction.amount)))
            .setPositiveButton(getString(R.string.delete_confirm)) { _, _ ->
                dbHelper.deleteTransaction(transaction.id)
                refreshUI()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showMonthDetailDialog(monthData: MonthData) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_month_detail)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )

        val tvTitle = dialog.findViewById<TextView>(R.id.tvMonthDetailTitle)
        val tvNet = dialog.findViewById<TextView>(R.id.tvDetailNet)
        val tvProfit = dialog.findViewById<TextView>(R.id.tvDetailProfit)
        val tvLoss = dialog.findViewById<TextView>(R.id.tvDetailLoss)
        val tvEntries = dialog.findViewById<TextView>(R.id.tvDetailEntries)
        val btnClose = dialog.findViewById<Button>(R.id.btnDetailClose)

        tvTitle.text = monthData.monthName.uppercase()

        val net = monthData.totalProfit - monthData.totalLoss
        if (net >= 0) {
            tvNet.text = getString(R.string.amount_positive, formatAmount(net))
            tvNet.setTextColor(colorGreen)
        } else {
            tvNet.text = getString(R.string.amount_negative, formatAmount(abs(net)))
            tvNet.setTextColor(colorRed)
        }

        tvProfit.text = getString(R.string.rupee_prefix, formatAmount(monthData.totalProfit))
        tvLoss.text = getString(R.string.rupee_prefix, formatAmount(monthData.totalLoss))
        tvEntries.text = getString(R.string.entries_count, monthData.entryCount)

        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // ─────────────────────────────────────────────
    // DATA REFRESH
    // ─────────────────────────────────────────────

    private fun refreshUI() {
        val currentKey = currentMonthKey()
        val all = dbHelper.getAllTransactions()
        val current = all.filter { monthKey(it.timestamp) == currentKey }

        var profit = 0.0
        var loss = 0.0
        current.forEach { if (it.type == "WIN") profit += it.amount else loss += it.amount }
        val balance = profit - loss

        tvBalance.text = if (balance >= 0)
            getString(R.string.rupee_prefix, formatAmount(balance))
        else
            getString(R.string.amount_negative, formatAmount(abs(balance)))
        tvBalance.setTextColor(if (balance >= 0) colorGreen else colorRed)

        tvTotalProfit.text = getString(R.string.rupee_prefix, formatAmount(profit))
        tvTotalLoss.text = getString(R.string.rupee_prefix, formatAmount(loss))
        tvEntryCount.text = getString(R.string.entries_count, current.size)

        transactionAdapter.updateData(current.sortedByDescending { it.timestamp }.toMutableList())

        // Build month summary map
        val monthMap = mutableMapOf<String, MonthData>()
        all.forEach { t ->
            val key = monthKey(t.timestamp)
            val name = monthName(t.timestamp)
            val prev = monthMap.getOrDefault(key, MonthData(key, name, 0.0, 0.0, 0))
            monthMap[key] = if (t.type == "WIN")
                prev.copy(totalProfit = prev.totalProfit + t.amount, entryCount = prev.entryCount + 1)
            else
                prev.copy(totalLoss = prev.totalLoss + t.amount, entryCount = prev.entryCount + 1)
        }
        monthAdapter.updateData(monthMap.values.sortedByDescending { it.monthKey }.toMutableList())
    }

    // ─────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────

    private fun currentMonthKey() = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    private fun monthKey(ts: Long) = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(ts))
    private fun monthName(ts: Long) = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(ts))

    fun formatAmount(amount: Double): String =
        if (amount == floor(amount)) amount.toLong().toString()
        else String.format(Locale.getDefault(), "%.2f", amount)
}