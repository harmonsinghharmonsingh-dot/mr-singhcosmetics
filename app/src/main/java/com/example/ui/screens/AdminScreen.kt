package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CosmeticProduct
import com.example.data.OrderStatus
import com.example.data.OrderWithItems
import com.example.data.formatPrice
import com.example.ui.AdminTab
import com.example.ui.components.CosmeticImage
import com.example.ui.components.MrSinghLogoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.InfoSlate
import com.example.ui.theme.InfoSlateBg
import com.example.ui.theme.PureSilk
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.SuccessSage
import com.example.ui.theme.SuccessSageBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminScreen(
    activeTab: AdminTab,
    orders: List<OrderWithItems>,
    products: List<CosmeticProduct>,
    pendingOrderCount: Int,
    onBack: () -> Unit,
    onLockAdmin: () -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onUpdateOrderStatus: (Long, String) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    onPublishCosmetic: (
        title: String,
        priceText: String,
        category: String,
        description: String,
        pickedImageUri: Uri?,
        presetImageRef: String?,
        onComplete: (Boolean, String) -> Unit
    ) -> Unit,
    onUpdateProduct: (CosmeticProduct, String, String) -> Unit,
    onDeleteProduct: (CosmeticProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    Column(modifier = modifier.fillMaxSize()) {
        // Admin Header Bar
        Surface(color = EspressoInk, contentColor = PureSilk) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            tint = PureSilk
                        )
                    }
                    MrSinghLogoBadge(size = 36.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Area",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureSilk
                        )
                        Text(
                            text = "MR.SINGH MANAGEMENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                    }
                    IconButton(
                        onClick = onLockAdmin,
                        modifier = Modifier.testTag("admin_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Lock admin area",
                            tint = ChampagneGold
                        )
                    }
                }

                // 2-Option Tab Row: Orders & Publish Cosmetic
                SecondaryTabRow(
                    selectedTabIndex = activeTab.ordinal,
                    containerColor = EspressoInk,
                    contentColor = ChampagneGold,
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(activeTab.ordinal),
                            color = ChampagneGold
                        )
                    }
                ) {
                    Tab(
                        selected = activeTab == AdminTab.ORDERS,
                        onClick = { onSelectTab(AdminTab.ORDERS) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (pendingOrderCount > 0) {
                                        "${stringResource(R.string.admin_tab_orders)} ($pendingOrderCount)"
                                    } else {
                                        stringResource(R.string.admin_tab_orders)
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        selectedContentColor = ChampagneGold,
                        unselectedContentColor = PureSilk.copy(alpha = 0.65f),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("admin_tab_orders")
                    )

                    Tab(
                        selected = activeTab == AdminTab.PUBLISH,
                        onClick = { onSelectTab(AdminTab.PUBLISH) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddBox,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.admin_tab_publish),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        selectedContentColor = ChampagneGold,
                        unselectedContentColor = PureSilk.copy(alpha = 0.65f),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("admin_tab_publish")
                    )
                }
            }
        }

        when (activeTab) {
            AdminTab.ORDERS -> AdminOrdersTab(
                orders = orders,
                onUpdateStatus = onUpdateOrderStatus,
                onDeleteOrder = onDeleteOrder
            )

            AdminTab.PUBLISH -> AdminPublishTab(
                products = products,
                onPublishCosmetic = onPublishCosmetic,
                onUpdateProduct = onUpdateProduct,
                onDeleteProduct = onDeleteProduct
            )
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<OrderWithItems>,
    onUpdateStatus: (Long, String) -> Unit,
    onDeleteOrder: (Long) -> Unit
) {
    var orderToDelete by remember { mutableStateOf<OrderWithItems?>(null) }

    if (orderToDelete != null) {
        val target = orderToDelete!!
        AlertDialog(
            onDismissRequest = { orderToDelete = null },
            title = { Text("Remove Order #${target.order.orderNumber}?") },
            text = { Text("This will permanently remove the order record from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteOrder(target.order.id)
                        orderToDelete = null
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val totalRevenueCents = orders.sumOf { it.order.totalCents }
    val pendingCount = orders.count { it.order.status == OrderStatus.PENDING }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_orders_list")
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricSummaryTile(
                    label = "ORDERS",
                    value = orders.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryTile(
                    label = "PENDING",
                    value = pendingCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryTile(
                    label = "REVENUE",
                    value = formatPrice(totalRevenueCents),
                    modifier = Modifier.weight(1.35f)
                )
            }
        }

        if (orders.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.orders_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.orders_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(items = orders, key = { it.order.id }) { orderWithItems ->
                AdminOrderCard(
                    orderWithItems = orderWithItems,
                    onUpdateStatus = { newStatus ->
                        onUpdateStatus(orderWithItems.order.id, newStatus)
                    },
                    onDeleteClick = { orderToDelete = orderWithItems }
                )
            }
        }
    }
}

@Composable
private fun MetricSummaryTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    orderWithItems: OrderWithItems,
    onUpdateStatus: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val order = orderWithItems.order
    val formattedDate = remember(order.createdAtMillis) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
            .format(Date(order.createdAtMillis))
    }

    val (badgeBg, badgeFg) = when (order.status) {
        OrderStatus.DELIVERED -> SuccessSageBg to SuccessSage
        OrderStatus.SHIPPED -> InfoSlateBg to InfoSlate
        OrderStatus.CONFIRMED -> SoftGoldTint to EspressoInk
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Order #${order.orderNumber}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = order.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_order_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete order",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Ordered Items List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                orderWithItems.items.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CosmeticImage(
                            imageRef = line.productImageRef,
                            contentDescription = line.productTitle,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = line.productTitle,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Qty ${line.quantity} × ${formatPrice(line.unitPriceCents)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatPrice(line.unitPriceCents * line.quantity),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

            // Shipping Details Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SHIPPING DETAILS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Phone: ${order.phone}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${order.addressLine}, ${order.city} ${order.postalCode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (order.deliveryNotes.isNotBlank()) {
                        Text(
                            text = "Note: ${order.deliveryNotes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Order Total + Status Update Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Paid",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatPrice(order.totalCents),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(OrderStatus.all) { status ->
                    val selected = order.status == status
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateStatus(status) },
                        label = { Text(status, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EspressoInk,
                            selectedLabelColor = ChampagneGold
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("order_${order.id}_status_${status.lowercase()}")
                    )
                }
            }
        }
    }
}
