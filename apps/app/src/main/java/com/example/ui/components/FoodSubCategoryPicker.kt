package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun FoodSubCategoryPicker(
    selected: String,
    onSelected: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val options = listOf(
        "Breakfast",
        "Lunch",
        "Dinner",
        "Snack"
    )

    OutlinedTextField(
        value = selected,
        onValueChange = {},
        readOnly = true,
        label = {
            Text("Food Type")
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                expanded = true
            },
        trailingIcon = {
            Icon(
                Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.clickable {
                    expanded = true
                }
            )
        }
    )

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = {
            expanded = false
        }
    ) {

        options.forEach { option ->

            DropdownMenuItem(

                text = {
                    Text(option)
                },

                onClick = {

                    onSelected(option)

                    expanded = false
                }
            )
        }
    }
}