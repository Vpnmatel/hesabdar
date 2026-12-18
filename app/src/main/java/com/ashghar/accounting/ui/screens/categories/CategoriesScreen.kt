package com.ashghar.accounting.ui.screens.categories
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.abs
import kotlin.math.absoluteValue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.db.CategoryEntity
import com.ashghar.accounting.data.db.TransactionType

@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    onCategoryClick: (CategoryEntity) -> Unit,
    onAddCategory: () -> Unit,
    onEditCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var selectedType by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(TransactionType.EXPENSE) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "دسته‌بندی‌ها", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TypeTab(text = "هزینه", type = TransactionType.EXPENSE, isSelected = selectedType == TransactionType.EXPENSE, onClick = { selectedType = TransactionType.EXPENSE })
            TypeTab(text = "درآمد", type = TransactionType.INCOME, isSelected = selectedType == TransactionType.INCOME, onClick = { selectedType = TransactionType.INCOME })
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            val filtered = categories.filter { it.type == selectedType }
            val rootCategories = filtered.filter { it.parentId == null }
            items(rootCategories) { category ->
                CategoryRow(
                    category = category,
                    subCategories = filtered.filter { it.parentId == category.id },
                    onClick = { onCategoryClick(category) },
                    onEdit = { onEditCategory(category) },
                    onDelete = { onDeleteCategory(category) }
                )
            }
            if (filtered.isEmpty()) {
                item {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Category,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "دسته‌بندی‌ای وجود ندارد", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        androidx.compose.material3.FloatingActionButton(
            onClick = onAddCategory,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "افزودن دسته", modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun TypeTab(
    text: String,
    type: TransactionType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val color = if (type == TransactionType.INCOME) Color(0xFF2E7D32) else Color(0xFFC62828)

    androidx.compose.material3.SegmentedButton(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.weight(1f),
        colors = androidx.compose.material3.SegmentedButtonDefaults.segmentedButtonColors(
            containerColor = if (isSelected) color else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CategoryRow(
    category: CategoryEntity,
    subCategories: List<CategoryEntity>,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp)
                                .background(Color(category.color).copy(alpha = 0.15f))
                                .clip(RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = getCategoryIcon(category.icon), contentDescription = null, tint = Color(category.color), modifier = Modifier.size(20.dp))
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = category.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            if (category.isSystem) {
                                Text(text = "سیستمی", fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (expanded) androidx.compose.material.icons.Icons.Default.ExpandLess else androidx.compose.material.icons.Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        androidx.compose.material3.IconButton(onClick = onEdit) {
                            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(18.dp))
                        }
                        androidx.compose.material3.IconButton(onClick = onDelete) {
                            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (expanded && subCategories.isNotEmpty()) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.padding(start = 52.dp)
                    ) {
                        subCategories.forEach { sub ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(32.dp)
                                            .background(Color(sub.color).copy(alpha = 0.1f))
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = getCategoryIcon(sub.icon), contentDescription = null, tint = Color(sub.color), modifier = Modifier.size(16.dp))
                                    }
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = sub.name, fontSize = 13.sp)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    androidx.compose.material3.IconButton(onClick = { onEditCategory(sub) }) {
                                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(16.dp))
                                    }
                                    androidx.compose.material3.IconButton(onClick = { onDeleteCategory(sub) }) {
                                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "restaurant" -> androidx.compose.material.icons.Icons.Default.Restaurant
        "shopping_cart" -> androidx.compose.material.icons.Icons.Default.ShoppingCart
        "local_gas_station" -> androidx.compose.material.icons.Icons.Default.LocalGasStation
        "receipt" -> androidx.compose.material.icons.Icons.Default.Receipt
        "checkroom" -> androidx.compose.material.icons.Icons.Default.Checkroom
        "sports_esports" -> androidx.compose.material.icons.Icons.Default.SportsEsports
        "build" -> androidx.compose.material.icons.Icons.Default.Build
        "attach_money" -> androidx.compose.material.icons.Icons.Default.AttachMoney
        "category" -> androidx.compose.material.icons.Icons.Default.Category
        else -> androidx.compose.material.icons.Icons.Default.Category
    }
}
