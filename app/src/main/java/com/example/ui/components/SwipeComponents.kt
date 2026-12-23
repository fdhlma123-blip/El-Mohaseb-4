package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CurrencyEntity
import com.example.ui.theme.MohasebPrimaryBlue
import kotlinx.coroutines.launch

/**
 * Tabs that can also be changed by swiping the content left / right.
 * The layout direction is RTL, so the pager follows the Arabic reading direction automatically.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeTabsPager(
  tabs: List<String>,
  selectedIndex: Int,
  onSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
  tabColors: List<Color> = emptyList(),
  content: @Composable (Int) -> Unit
) {
  if (tabs.isEmpty()) return
  val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
  val pagerState = rememberPagerState(initialPage = safeIndex, pageCount = { tabs.size })
  val scope = rememberCoroutineScope()
  val latestOnSelected by rememberUpdatedState(onSelected)

  // Swipe -> keep the caller's selection in sync.
  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.currentPage }.collect { page -> latestOnSelected(page) }
  }
  // Selection changed from outside (e.g. a tab disappeared) -> move the pager.
  LaunchedEffect(safeIndex) {
    if (pagerState.currentPage != safeIndex) pagerState.scrollToPage(safeIndex)
  }

  Column(modifier = modifier) {
    ScrollableTabRow(
      selectedTabIndex = pagerState.currentPage.coerceIn(0, tabs.lastIndex),
      containerColor = Color.White,
      contentColor = MohasebPrimaryBlue,
      edgePadding = 8.dp
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = pagerState.currentPage == index,
          onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
          text = {
            Text(
              title,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              color = tabColors.getOrNull(index) ?: Color.Unspecified
            )
          }
        )
      }
    }
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxWidth().weight(1f)
    ) { page -> content(page) }
  }
}

/** A tappable box (same look as the party box on invoices) that shows the current choice. */
@Composable
fun PickerField(
  label: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  placeholder: String = "اضغط للاختيار",
  icon: ImageVector = Icons.Default.Person
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(label, fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(Color.White)
        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(icon, contentDescription = null, tint = MohasebPrimaryBlue, modifier = Modifier.size(22.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = if (value.isBlank()) placeholder else value,
        modifier = Modifier.weight(1f),
        fontSize = 14.sp,
        fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
        color = if (value.isBlank()) Color(0xFF94A3B8) else Color(0xFF0F172A),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF64748B))
    }
  }
}

/** Full-width searchable list dialog, with an optional "add new" row on top. */
@Composable
fun <T> SearchablePickerDialog(
  title: String,
  items: List<T>,
  itemTitle: (T) -> String,
  itemSubtitle: (T) -> String,
  onPick: (T) -> Unit,
  onDismiss: () -> Unit,
  addLabel: String? = null,
  onAdd: (() -> Unit)? = null
) {
  var query by remember { mutableStateOf("") }
  val filtered = items.filter {
    query.isBlank() || itemTitle(it).contains(query, ignoreCase = true) || itemSubtitle(it).contains(query, ignoreCase = true)
  }
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color.White,
      modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MohasebPrimaryBlue)
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("بحث...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        if (onAdd != null && addLabel != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFFE3F2FD))
              .clickable { onAdd() }
              .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = MohasebPrimaryBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text(addLabel, color = MohasebPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
          }
        }
        if (filtered.isEmpty()) {
          Text(
            "لا توجد نتائج",
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            textAlign = TextAlign.Center,
            color = Color(0xFF64748B)
          )
        } else {
          LazyColumn(modifier = Modifier.weight(1f, fill = false).padding(top = 6.dp)) {
            items(filtered) { entry ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onPick(entry) }
                  .padding(vertical = 10.dp, horizontal = 6.dp)
              ) {
                Text(itemTitle(entry), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                val sub = itemSubtitle(entry)
                if (sub.isNotBlank()) Text(sub, fontSize = 11.5.sp, color = Color(0xFF64748B))
              }
              Divider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
            }
          }
        }
        TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("إغلاق") }
      }
    }
  }
}

/** Currency chooser: swipe the card left / right to switch between the available currencies. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CurrencySwipeSelector(
  currencies: List<CurrencyEntity>,
  selected: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  if (currencies.isEmpty()) return
  val initial = currencies.indexOfFirst { it.name == selected }.coerceAtLeast(0)
  val pagerState = rememberPagerState(initialPage = initial, pageCount = { currencies.size })
  val latestCurrencies by rememberUpdatedState(currencies)
  val latestOnSelect by rememberUpdatedState(onSelect)

  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.currentPage }.collect { page ->
      latestCurrencies.getOrNull(page)?.let { latestOnSelect(it.name) }
    }
  }

  Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      if (currencies.size > 1) "العملة  (اسحب يمينًا أو يسارًا للتبديل)" else "العملة",
      fontSize = 11.5.sp,
      color = Color(0xFF64748B)
    )
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    ) { page ->
      val currency = currencies[page]
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFE3F2FD))
          .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("${currency.name} (${currency.symbol})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MohasebPrimaryBlue)
          Text("سعر الصرف: %,.2f".format(currency.exchangeRate), fontSize = 11.sp, color = Color(0xFF475569))
        }
      }
    }
    if (currencies.size > 1) {
      Row(modifier = Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        currencies.forEachIndexed { index, _ ->
          Box(
            modifier = Modifier
              .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
              .background(
                if (index == pagerState.currentPage) MohasebPrimaryBlue else Color(0xFFCBD5E1),
                CircleShape
              )
          )
        }
      }
    }
  }
}
