package com.example.kotlinlab4.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class Category(
    val id: Int,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int
)
