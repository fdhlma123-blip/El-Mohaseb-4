package com.example.ui.screens

import com.example.ui.components.CurrencySwipeSelector
import com.example.ui.components.SearchablePickerDialog
import com.example.ui.components.PickerField
import com.example.ui.components.SwipeTabsPager
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.util.toPlainText
import com.example.ui.util.ShareHelper
import com.example.ui.util.ScrollableDialogBody
import com.example.ui.util.ListTables
import com.example.ui.util.rememberExportActions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoucherEntity
import com.example.ui.theme.MohasebBorder
import com.example.ui.theme.MohasebPrimaryBlue
import com.example.ui.viewmodel.AccountingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VouchersScreen(
  viewModel: AccountingViewModel,
  onBack: () -> Unit
) {
  val vouchers by viewModel.allVouchers.collectAsState()
  val exports = rememberExportActions(viewModel)
  val context = androidx.compose.ui.platform.LocalContext.current
  val accounts by viewModel.allAccounts.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Receipt (قبض), 2: Payment (صرف)
  var showNewVoucherDialog by remember { mutableStateOf(false) }
  var showSaveConfirmDialog by remember { mutableStateOf(false) }
  var selectedVoucherForDetails by remember { mutableStateOf<VoucherEntity?>(null) }
  var voucherToEdit by remember { mutableStateOf<VoucherEntity?>(null) }
  var voucherToDelete by remember { mutableStateOf<VoucherEntity?>(null) }

  // New voucher form states
  var voucherType by remember { mutableStateOf("RECEIPT") } // "RECEIPT" or "PAYMENT"
  var selectedAccount by remember { mutableStateOf("") }
  var amountInput by remember { mutableStateOf("") }
  var statementInput by remember { mutableStateOf("") }
  var notesInput by remember { mutableStateOf("") }
  var currency by remember { mutableStateOf("محلي") }
  var showAccountPicker by remember { mutableStateOf(false) }
  var showQuickAddAccount by remember { mutableStateOf(false) }
  val currencies by viewModel.allCurrencies.collectAsState()
  val activeCurrency by viewModel.activeCurrency.collectAsState()

  val filteredVouchers = vouchers.filter {
    when (selectedTab) {
      1 -> it.type == "RECEIPT"
      2 -> it.type == "PAYMENT"
      else -> true
    }
  }

  val totalReceipts = vouchers.filter { it.type == "RECEIPT" }.sumOf { it.amount }
  val totalPayments = vouchers.filter { it.type == "PAYMENT" }.sumOf { it.amount }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "سندات القبض والصرف",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("back_from_vouchers")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
          }
        },
        actions = {
          IconButton(onClick = { exports.pdf(ListTables.vouchers(filteredVouchers)) }) {
            Box(
              modifier = Modifier
                .size(28.dp)
                .background(Color(0xFFE53935), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.White, modifier = Modifier.size(16.dp))
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MohasebPrimaryBlue)
      )
    },
    bottomBar = {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp),
        color = MohasebPrimaryBlue
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "صافي الصندوق: %,.0f ر.ي".format(totalReceipts - totalPayments),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )

          FloatingActionButton(
            onClick = {
              selectedAccount = ""
              currency = activeCurrency
              amountInput = ""
              statementInput = ""
              notesInput = ""
              showNewVoucherDialog = true
            },
            containerColor = Color.White,
            contentColor = MohasebPrimaryBlue,
            shape = CircleShape,
            modifier = Modifier
              .size(44.dp)
              .testTag("add_voucher_fab")
          ) {
            Icon(Icons.Default.Add, contentDescription = "إضافة سند", modifier = Modifier.size(26.dp))
          }
        }
      }
    },
    containerColor = Color(0xFFF8FAFC)
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Swipe left / right (or tap) to move between: all, receipts, payments
      SwipeTabsPager(
        tabs = listOf(
          "الكل (${vouchers.size})",
          "قبض (${vouchers.count { it.type == "RECEIPT" }})",
          "صرف (${vouchers.count { it.type == "PAYMENT" }})"
        ),
        selectedIndex = selectedTab,
        onSelected = { selectedTab = it },
        tabColors = listOf(Color.Unspecified, Color(0xFF2E7D32), Color(0xFFC62828)),
        modifier = Modifier.fillMaxSize()
      ) { page ->
        val pageVouchers = vouchers.filter {
          when (page) {
            1 -> it.type == "RECEIPT"
            2 -> it.type == "PAYMENT"
            else -> true
          }
        }
        if (pageVouchers.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا توجد سندات مسجلة...", color = Color(0xFF64748B), fontSize = 16.sp)
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(pageVouchers) { v ->
              val isReceipt = v.type == "RECEIPT"
              val tint = if (isReceipt) Color(0xFF2E7D32) else Color(0xFFC62828)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White)
                  .clickable { selectedVoucherForDetails = v }
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier.size(42.dp).background(tint.copy(alpha = 0.12f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    if (isReceipt) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    v.accountName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                  )
                  Text(
                    (if (isReceipt) "سند قبض" else "سند صرف") + " #" + v.voucherNumber + "  •  " + v.date,
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1
                  )
                  if (v.statement.isNotBlank()) {
                    Text(
                      v.statement,
                      fontSize = 11.5.sp,
                      color = Color(0xFF94A3B8),
                      maxLines = 1,
                      overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  "%,.0f %s".format(v.amount, v.currency),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = tint,
                  maxLines = 1
                )
              }
            }
          }
        }
      }
    }
  }

  // Dialog: new voucher (swipe currency, account box with search + quick add)
  if (showNewVoucherDialog) {
    AlertDialog(
      onDismissRequest = { showNewVoucherDialog = false },
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf("RECEIPT" to "سند قبض", "PAYMENT" to "سند صرف").forEach { (type, label) ->
            val selected = voucherType == type
            val tint = if (type == "RECEIPT") Color(0xFF2E7D32) else Color(0xFFC62828)
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) tint else Color(0xFFF1F5F9))
                .clickable { voucherType = type }
                .padding(vertical = 10.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                label,
                color = if (selected) Color.White else Color(0xFF334155),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
            }
          }
        }
      },
      text = {
        ScrollableDialogBody {
          CurrencySwipeSelector(
            currencies = currencies,
            selected = currency,
            onSelect = { currency = it }
          )

          Spacer(modifier = Modifier.height(12.dp))

          PickerField(
            label = "الحساب / العميل *",
            value = selectedAccount,
            placeholder = "اضغط لاختيار الحساب",
            onClick = { showAccountPicker = true },
            modifier = Modifier.testTag("input_voucher_account")
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("المبلغ *") },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
              keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("input_voucher_amount")
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = statementInput,
            onValueChange = { statementInput = it },
            label = { Text("البيان") },
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = notesInput,
            onValueChange = { notesInput = it },
            label = { Text("ملاحظات") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val amount = amountInput.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
            if (amount > 0 && selectedAccount.isNotBlank()) {
              showSaveConfirmDialog = true
            } else {
              viewModel.showMessage("يرجى اختيار الحساب وإدخال مبلغ صالح أكبر من صفر")
            }
          },
          modifier = Modifier.testTag("confirm_voucher_button")
        ) {
          Text("حفظ", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewVoucherDialog = false }) {
          Text("إلغاء")
        }
      }
    )
  }

  if (showAccountPicker) {
    SearchablePickerDialog(
      title = "اختيار الحساب",
      items = accounts,
      itemTitle = { it.name },
      itemSubtitle = { "${it.parentCategory}  •  الرصيد %,.0f".format(it.balance) },
      onPick = {
        selectedAccount = it.name
        showAccountPicker = false
      },
      onDismiss = { showAccountPicker = false },
      addLabel = "إضافة حساب جديد",
      onAdd = {
        showAccountPicker = false
        showQuickAddAccount = true
      }
    )
  }

  if (showQuickAddAccount) {
    var newName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("العملاء") }
    AlertDialog(
      onDismissRequest = { showQuickAddAccount = false },
      title = { Text("حساب جديد", fontWeight = FontWeight.Bold, color = MohasebPrimaryBlue) },
      text = {
        ScrollableDialogBody {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("اسم الحساب *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text("التصنيف", fontSize = 12.sp, color = Color(0xFF64748B))
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf("العملاء", "الموردون", "الصناديق", "البنوك", "مصروفات").forEach { cat ->
              val selected = cat == newCategory
              Text(
                cat,
                fontSize = 11.5.sp,
                color = if (selected) Color.White else Color(0xFF334155),
                modifier = Modifier
                  .clip(CircleShape)
                  .background(if (selected) MohasebPrimaryBlue else Color(0xFFF1F5F9))
                  .clickable { newCategory = cat }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          val name = newName.trim()
          viewModel.addAccount(name, newCategory, "", "", "", false, false) {
            selectedAccount = name
            showQuickAddAccount = false
          }
        }) { Text("إضافة", fontWeight = FontWeight.Bold) }
      },
      dismissButton = { TextButton(onClick = { showQuickAddAccount = false }) { Text("إلغاء") } }
    )
  }

  // Dialog: Confirm Save
  if (showSaveConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showSaveConfirmDialog = false },
      title = { Text("حفظ", fontWeight = FontWeight.Bold) },
      text = { ScrollableDialogBody { Text("هل تريد حفظ السند نهائياً وتحديث أرصدة الحساب؟") }},
      confirmButton = {
        TextButton(
          onClick = {
            val amount = amountInput.toDoubleOrNull() ?: 0.0
            showSaveConfirmDialog = false
            showNewVoucherDialog = false
            viewModel.saveVoucher(
              type = voucherType,
              accountName = selectedAccount.trim(),
              amount = amount,
              currency = currency,
              statement = statementInput.trim(),
              notes = notesInput.trim(),
              onSuccess = {}
            )
          }
        ) {
          Text("نعم", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveConfirmDialog = false }) {
          Text("لا")
        }
      }
    )
  }

  // Dialog: Voucher Details & Actions
  selectedVoucherForDetails?.let { v ->
    AlertDialog(
      onDismissRequest = { selectedVoucherForDetails = null },
      title = {
        Text(
          text = "${if (v.type == "RECEIPT") "سند قبض" else "سند صرف"} #${v.voucherNumber}",
          fontWeight = FontWeight.Bold,
          color = MohasebPrimaryBlue
        )
      },
      text = { ScrollableDialogBody {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("الحساب: ${v.accountName}", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
          Text(
            text = "المبلغ: %,.0f %s".format(v.amount, v.currency),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (v.type == "RECEIPT") Color(0xFF2E7D32) else Color(0xFFC62828)
          )
          Text("التاريخ: ${v.date}", fontSize = 12.5.sp, color = Color.Gray)
          if (v.statement.isNotBlank()) Text("البيان: ${v.statement}", fontSize = 12.5.sp)
          if (v.notes.isNotBlank()) Text("ملاحظات: ${v.notes}", fontSize = 12.sp, color = Color.Gray)
        }
      }},
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              voucherToEdit = v
              selectedVoucherForDetails = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = MohasebPrimaryBlue)
          ) {
            Icon(Icons.Default.Edit, contentDescription = "تعديل", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("تعديل")
          }

          Button(
            onClick = {
              voucherToDelete = v
              selectedVoucherForDetails = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
          ) {
            Icon(Icons.Default.Delete, contentDescription = "حذف", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("حذف")
          }
        }
      },
      dismissButton = {
        Row {
          TextButton(onClick = { exports.print(ListTables.voucherDocument(v)) }) { Text("طباعة") }
          TextButton(onClick = {
            val doc = ListTables.voucherDocument(v)
            if (!ShareHelper.shareText(context, doc.title, doc.toPlainText())) viewModel.showMessage("تعذر فتح قائمة المشاركة")
          }) { Text("مشاركة") }
          TextButton(onClick = { selectedVoucherForDetails = null }) { Text("إغلاق") }
        }
      }
    )
  }

  // Dialog: Edit Voucher
  voucherToEdit?.let { targetV ->
    var editAccount by remember { mutableStateOf(targetV.accountName) }
    var showEditPicker by remember { mutableStateOf(false) }
    var editAmount by remember { mutableStateOf(targetV.amount.toString()) }
    var editStatement by remember { mutableStateOf(targetV.statement) }
    var editNotes by remember { mutableStateOf(targetV.notes) }

    AlertDialog(
      onDismissRequest = { voucherToEdit = null },
      title = { Text("تعديل السند #${targetV.voucherNumber}", fontWeight = FontWeight.Bold, color = MohasebPrimaryBlue) },
      text = { ScrollableDialogBody {
        Column {
          PickerField(
            label = "الحساب",
            value = editAccount,
            onClick = { showEditPicker = true }
          )
          if (showEditPicker) {
            SearchablePickerDialog(
              title = "اختيار الحساب",
              items = accounts,
              itemTitle = { it.name },
              itemSubtitle = { "${it.parentCategory}  •  الرصيد %,.0f".format(it.balance) },
              onPick = {
                editAccount = it.name
                showEditPicker = false
              },
              onDismiss = { showEditPicker = false }
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = editAmount,
            onValueChange = { editAmount = it },
            label = { Text("المبلغ") },
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = editStatement,
            onValueChange = { editStatement = it },
            label = { Text("البيان") },
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = editNotes,
            onValueChange = { editNotes = it },
            label = { Text("ملاحظات") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      }},
      confirmButton = {
        TextButton(
          onClick = {
            val amt = editAmount.toDoubleOrNull() ?: 0.0
            if (amt > 0 && editAccount.isNotBlank()) {
              viewModel.updateVoucher(
                targetV.copy(
                  accountName = editAccount.trim(),
                  amount = amt,
                  statement = editStatement.trim(),
                  notes = editNotes.trim()
                )
              ) {
                voucherToEdit = null
              }
            }
          }
        ) {
          Text("حفظ التعديل", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { voucherToEdit = null }) {
          Text("إلغاء")
        }
      }
    )
  }

  // Dialog: Confirm Delete Voucher
  voucherToDelete?.let { v ->
    AlertDialog(
      onDismissRequest = { voucherToDelete = null },
      title = { Text("تأكيد حذف السند", fontWeight = FontWeight.Bold, color = Color(0xFFC62828)) },
      text = { ScrollableDialogBody { Text("هل تريد حذف السند رقم #${v.voucherNumber} بمبلغ %,.0f ر.ي؟ سيتم استرجاع الرصيد للحساب.".format(v.amount)) }},
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteVoucher(v) {
              voucherToDelete = null
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
        ) {
          Text("نعم، احذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { voucherToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}
