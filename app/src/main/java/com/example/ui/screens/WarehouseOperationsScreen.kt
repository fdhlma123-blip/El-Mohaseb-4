package com.example.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.components.SearchablePickerDialog
import com.example.ui.components.PickerField
import com.example.ui.components.SwipeTabsPager
import com.example.ui.util.ScrollableDialogBody
import com.example.data.repository.OperationLineRequest
import com.example.data.model.ItemEntity
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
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
import com.example.data.model.WarehouseOperationEntity
import com.example.ui.theme.MohasebPrimaryBlue
import com.example.ui.viewmodel.AccountingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehouseOperationsScreen(
  initialOpType: String = "الكل",
  viewModel: AccountingViewModel,
  onBack: () -> Unit
) {
  val operations by viewModel.allOperations.collectAsState()
  val exports = rememberExportActions(viewModel)
  val allItems by viewModel.allItems.collectAsState()
  val stockRows by viewModel.allWarehouseStock.collectAsState()
  val opLines by viewModel.allOperationLines.collectAsState()
  val warehouses by viewModel.allWarehouses.collectAsState()
  val activeWarehouse by viewModel.activeWarehouse.collectAsState()

  var selectedTab by remember {
    mutableIntStateOf(
      when {
        initialOpType.contains("توريد") -> 1
        initialOpType.contains("صرف") -> 2
        initialOpType.contains("تحويل") -> 3
        initialOpType.contains("تسوية") -> 4
        initialOpType.contains("جرد") -> 5
        else -> 0
      }
    )
  }
  val tabs = listOf("الكل", "توريد", "صرف", "تحويل", "تسوية", "جرد")

  var showNewOpDialog by remember { mutableStateOf(false) }
  var selectedOpForDetails by remember { mutableStateOf<WarehouseOperationEntity?>(null) }
  var opToDelete by remember { mutableStateOf<WarehouseOperationEntity?>(null) }

  val filteredOps = operations.filter { op ->
    when (selectedTab) {
      1 -> op.operationType.contains("توريد")
      2 -> op.operationType.contains("صرف")
      3 -> op.operationType.contains("تحويل")
      4 -> op.operationType.contains("تسوية")
      5 -> op.operationType.contains("جرد")
      else -> true
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "العمليات المخزنية",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("back_from_wh_ops")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
          }
        },
        actions = {
          IconButton(onClick = { exports.pdf(ListTables.operations(filteredOps)) }) {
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
            text = "المخزن: $activeWarehouse",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )

          FloatingActionButton(
            onClick = { showNewOpDialog = true },
            containerColor = Color.White,
            contentColor = MohasebPrimaryBlue,
            shape = CircleShape,
            modifier = Modifier
              .size(44.dp)
              .testTag("add_warehouse_op_fab")
          ) {
            Icon(Icons.Default.Add, contentDescription = "عملية جديدة", modifier = Modifier.size(26.dp))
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
      // Swipe left / right (or tap) between operation types
      fun matchesOp(op: WarehouseOperationEntity, tab: Int): Boolean = when (tab) {
        1 -> op.operationType.contains("توريد")
        2 -> op.operationType.contains("صرف")
        3 -> op.operationType.contains("تحويل")
        4 -> op.operationType.contains("تسوية")
        5 -> op.operationType.contains("جرد")
        else -> true
      }
      SwipeTabsPager(
        tabs = tabs.mapIndexed { index, title -> "$title (${operations.count { matchesOp(it, index) }})" },
        selectedIndex = selectedTab,
        onSelected = { selectedTab = it },
        modifier = Modifier.fillMaxSize()
      ) { page ->
        val pageOps = operations.filter { matchesOp(it, page) }
        if (pageOps.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = "لا توجد عمليات... اضغط (+) للإضافة",
              color = Color(0xFF64748B),
              fontSize = 16.sp
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(pageOps) { op ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White)
                  .clickable { selectedOpForDetails = op }
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    op.operationType + " #" + op.operationNumber,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MohasebPrimaryBlue,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                  )
                  Text(
                    op.warehouseName + (if (op.targetWarehouseName.isNotBlank()) " ← " + op.targetWarehouseName else "") + "  •  " + op.date,
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("%,.0f".format(op.totalCost), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                  Text("${op.totalItems} صنف", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                }
              }
            }
          }
        }
      }
    }
  }

  // Dialog: new stock operation with real item lines (updates per-warehouse stock)
  if (showNewOpDialog) {
    var opType by remember { mutableStateOf("توريد مخزني") }
    var selectedWh by remember { mutableStateOf(activeWarehouse) }
    var targetWh by remember { mutableStateOf(warehouses.lastOrNull()?.name ?: "") }
    var partyInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }
    var whMenu by remember { mutableStateOf(false) }
    var targetMenu by remember { mutableStateOf(false) }
    var itemMenu by remember { mutableStateOf(false) }
    val lineItems = remember { mutableStateListOf<Pair<ItemEntity, String>>() }

    val qtyLabel = when {
      opType.contains("تسوية") -> "التغيير (+ زيادة / - نقص)"
      opType.contains("جرد") -> "الكمية المجرودة فعليًا"
      else -> "الكمية"
    }

    AlertDialog(
      onDismissRequest = { showNewOpDialog = false },
      title = { Text("تسجيل عملية مخزنية جديدة", fontWeight = FontWeight.Bold, color = MohasebPrimaryBlue) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text("نوع العملية:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            listOf("توريد مخزني", "صرف مخزني", "تحويل مخزني", "تسوية مخزنية", "جرد مخزني").forEach { type ->
              val isSel = type == opType
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSel) MohasebPrimaryBlue else Color(0xFFE2E8F0))
                  .clickable { opType = type }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
              ) {
                Text(type, color = if (isSel) Color.White else Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Medium)
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          PickerField(
            label = "المخزن",
            value = selectedWh,
            onClick = { whMenu = true },
            icon = Icons.Default.Add
          )
          if (whMenu) {
            SearchablePickerDialog(
              title = "اختيار المخزن",
              items = warehouses,
              itemTitle = { it.name },
              itemSubtitle = { "" },
              onPick = { selectedWh = it.name; whMenu = false },
              onDismiss = { whMenu = false }
            )
          }

          if (opType.contains("تحويل")) {
            Spacer(modifier = Modifier.height(6.dp))
            PickerField(
              label = "إلى مخزن *",
              value = targetWh,
              placeholder = "اختر المخزن الهدف",
              onClick = { targetMenu = true },
              icon = Icons.Default.Add
            )
            if (targetMenu) {
              SearchablePickerDialog(
                title = "المخزن الهدف",
                items = warehouses.filter { it.name != selectedWh },
                itemTitle = { it.name },
                itemSubtitle = { "" },
                onPick = { targetWh = it.name; targetMenu = false },
                onDismiss = { targetMenu = false }
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = partyInput,
            onValueChange = { partyInput = it },
            label = { Text("الطرف المعني / الحساب") },
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(10.dp))
          Text("الأصناف:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          lineItems.forEachIndexed { index, line ->
            val available = stockRows.firstOrNull { it.itemId == line.first.id && it.warehouseName == selectedWh }?.quantity ?: 0.0
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Column(modifier = Modifier.weight(1.3f)) {
                Text(line.first.name, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("المتاح: %,.2f".format(available), fontSize = 10.5.sp, color = Color(0xFF64748B))
              }
              OutlinedTextField(
                value = line.second,
                onValueChange = { lineItems[index] = line.first to it },
                label = { Text(qtyLabel, fontSize = 9.sp, maxLines = 1) },
                singleLine = true,
                modifier = Modifier.weight(1f)
              )
              IconButton(onClick = { lineItems.removeAt(index) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red, modifier = Modifier.size(18.dp))
              }
            }
          }
          OutlinedButton(onClick = { itemMenu = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(" إضافة صنف")
          }
          if (itemMenu) {
            SearchablePickerDialog(
              title = "اختيار صنف",
              items = allItems.filter { candidate -> lineItems.none { it.first.id == candidate.id } },
              itemTitle = { it.name },
              itemSubtitle = { "كود ${it.code}  •  المتاح %,.0f".format(it.currentStock) },
              onPick = { lineItems.add(it to ""); itemMenu = false },
              onDismiss = { itemMenu = false }
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = notesInput,
            onValueChange = { notesInput = it },
            label = { Text("ملاحظات وبيان") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val parsed = lineItems.map { (item, text) -> item to text.trim().replace(',', '.').toDoubleOrNull() }
            if (parsed.isEmpty()) {
              viewModel.showMessage("أضف صنفًا واحدًا على الأقل")
            } else if (parsed.any { it.second == null }) {
              viewModel.showMessage("أدخل كمية صالحة لكل صنف")
            } else {
              viewModel.addStockOperation(
                opType = opType,
                warehouse = selectedWh,
                toWarehouse = targetWh,
                party = partyInput,
                notes = notesInput,
                lines = parsed.map { OperationLineRequest(it.first.id, it.second ?: 0.0) }
              ) {
                showNewOpDialog = false
              }
            }
          },
          modifier = Modifier.testTag("submit_wh_op_button")
        ) {
          Text("حفظ العملية", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewOpDialog = false }) {
          Text("إلغاء")
        }
      }
    )
  }

  // Dialog: Operation Details & Delete
  selectedOpForDetails?.let { op ->
    AlertDialog(
      onDismissRequest = { selectedOpForDetails = null },
      title = { Text("${op.operationType} #${op.operationNumber}", fontWeight = FontWeight.Bold, color = MohasebPrimaryBlue) },
      text = { ScrollableDialogBody {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("المخزن: ${op.warehouseName}", fontSize = 13.5.sp)
          if (op.targetWarehouseName.isNotBlank()) Text("إلى مخزن: ${op.targetWarehouseName}", fontSize = 13.5.sp)
          if (op.partyOrAccount.isNotBlank()) Text("الطرف المعني: ${op.partyOrAccount}", fontSize = 13.sp)
          Text("التاريخ: ${op.date}", fontSize = 12.5.sp, color = Color.Gray)
          Text("عدد الأصناف: ${op.totalItems} • إجمالي التكلفة: %,.0f ر.ي".format(op.totalCost), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
          opLines.filter { it.operationId == op.id }.forEach { line ->
            val shown = if (op.operationType.contains("جرد")) line.quantity else if (op.operationType.contains("تسوية")) line.sourceDelta else kotlin.math.abs(line.sourceDelta)
            Text("• ${line.itemName}: %,.2f".format(shown), fontSize = 12.5.sp)
          }
          if (op.notes.isNotBlank()) Text("ملاحظات: ${op.notes}", fontSize = 12.sp, color = Color.Gray)
        }
      }},
      confirmButton = {
        Button(
          onClick = {
            opToDelete = op
            selectedOpForDetails = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
        ) {
          Icon(Icons.Default.Delete, contentDescription = "حذف", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("حذف")
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedOpForDetails = null }) {
          Text("إغلاق")
        }
      }
    )
  }

  // Dialog: Confirm Delete Operation
  opToDelete?.let { op ->
    AlertDialog(
      onDismissRequest = { opToDelete = null },
      title = { Text("تأكيد الحذف", fontWeight = FontWeight.Bold, color = Color(0xFFC62828)) },
      text = { ScrollableDialogBody { Text("هل تريد حذف العملية المخزنية #${op.operationNumber} (${op.operationType}) من قاعدة البيانات؟") }},
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteWarehouseOperation(op) {
              opToDelete = null
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
        ) {
          Text("نعم، احذف")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { opToDelete = null }) {
          Text("إلغاء")
        }
      }
    )
  }
}
