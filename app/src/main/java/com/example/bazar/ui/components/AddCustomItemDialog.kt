package com.example.bazar.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors

@Composable
fun AddCustomItemDialog(
    onDismiss: () -> Unit,
    onAddItem: (String) -> Unit,
) {
    var itemName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BazarThemeColors.cardUnselectedBg,
        title = {
            Text(
                text = "Add items",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textPrimary,
            )
        },
        text = {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                placeholder = {
                    Text(
                        text = "যেমন: আলু, টমেটো...",
                        color = BazarThemeColors.textSecondary.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (itemName.isNotBlank()) {
                        onAddItem(itemName)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BazarThemeColors.headerBg),
            ) {
                Text("Add Item", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BazarThemeColors.textSecondary)
            }
        },
        shape = RoundedCornerShape(20.dp),
    )
}

@Preview
@Composable
fun AddCustomItemDialogPreview() {
    BazarTheme {
        AddCustomItemDialog(
            onDismiss = {},
            onAddItem = {},
        )
    }
}
