package com.lihan.kardo.feature.barcode.presentation.createedit

import com.lihan.kardo.core.designsystem.icon.KardoCardIcon

internal const val QUICK_PICK_ICON_COUNT = 5

fun orderCardIcons(
    selectedIcon: KardoCardIcon,
    allIcons: List<KardoCardIcon> = KardoCardIcon.entries
): List<KardoCardIcon> {
    val distinctIcons = allIcons.distinct()
    val result = ArrayList<KardoCardIcon>(distinctIcons.size)
    if (KardoCardIcon.Invoice in distinctIcons) {
        result.add(KardoCardIcon.Invoice)
    }
    if (selectedIcon != KardoCardIcon.Invoice && selectedIcon in distinctIcons) {
        result.add(selectedIcon)
    }
    distinctIcons.forEach { icon ->
        if (icon !in result) {
            result.add(icon)
        }
    }
    return result
}
