package com.lihan.kardo.core.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import com.lihan.kardo.core.designsystem.R

/**
 * Centralized icon accessor for the Kardo design system.
 */
object KardoIcons {
    val Add: Painter
        @Composable get() = painterResource(R.drawable.ic_add)

    val Check: Painter
        @Composable get() = painterResource(R.drawable.ic_check)

    val Delete: Painter
        @Composable get() = painterResource(R.drawable.ic_delete)

    val ArrowBack: Painter
        @Composable get() = painterResource(R.drawable.ic_arrow_back)

    val Edit: Painter
        @Composable get() = painterResource(R.drawable.ic_edit)

    val Close: Painter
        @Composable get() = painterResource(R.drawable.ic_close)

    val Sync: Painter
        @Composable get() = painterResource(R.drawable.ic_sync)

    val Sun: Painter
        @Composable get() = painterResource(R.drawable.ic_sun)

    val Moon: Painter
        @Composable get() = painterResource(R.drawable.ic_moon)

    val Save: Painter
        @Composable get() = painterResource(R.drawable.ic_save)

    val Invoice: Painter
        @Composable get() = painterResource(R.drawable.ic_card_invoice)

    val SevenEleven: Painter
        @Composable get() = painterResource(R.drawable.ic_card_seven_eleven)

    val FamilyMart: Painter
        @Composable get() = painterResource(R.drawable.ic_card_family_mart)

    val PxMart: Painter
        @Composable get() = painterResource(R.drawable.ic_card_px_mart)

    val Coffee: Painter
        @Composable get() = painterResource(R.drawable.ic_card_coffee)

    val Fuel: Painter
        @Composable get() = painterResource(R.drawable.ic_card_fuel)

    val ShoppingBag: Painter
        @Composable get() = painterResource(R.drawable.ic_card_shopping_bag)

    val Supermarket: Painter
        @Composable get() = painterResource(R.drawable.ic_card_supermarket)

    val Store: Painter
        @Composable get() = painterResource(R.drawable.ic_card_store)

    val Tag: Painter
        @Composable get() = painterResource(R.drawable.ic_card_tag)

    val Utensils: Painter
        @Composable get() = painterResource(R.drawable.ic_card_utensils)

    val CupSoda: Painter
        @Composable get() = painterResource(R.drawable.ic_card_cup_soda)

    val Cake: Painter
        @Composable get() = painterResource(R.drawable.ic_card_cake)

    val Car: Painter
        @Composable get() = painterResource(R.drawable.ic_card_car)

    val Train: Painter
        @Composable get() = painterResource(R.drawable.ic_card_train)

    val Bike: Painter
        @Composable get() = painterResource(R.drawable.ic_card_bike)

    val Pill: Painter
        @Composable get() = painterResource(R.drawable.ic_card_pill)

    val Heart: Painter
        @Composable get() = painterResource(R.drawable.ic_card_heart)

    val Dumbbell: Painter
        @Composable get() = painterResource(R.drawable.ic_card_dumbbell)

    val PawPrint: Painter
        @Composable get() = painterResource(R.drawable.ic_card_paw_print)

    val Film: Painter
        @Composable get() = painterResource(R.drawable.ic_card_film)

    val BookOpen: Painter
        @Composable get() = painterResource(R.drawable.ic_card_book_open)

    val Gamepad: Painter
        @Composable get() = painterResource(R.drawable.ic_card_gamepad)

    val Gift: Painter
        @Composable get() = painterResource(R.drawable.ic_card_gift)
}

/**
 * Built-in monochrome card icon shapes, decoupled from [com.lihan.kardo.core.designsystem.theme.KardoCardTone].
 */
enum class KardoCardIcon(
    @param:DrawableRes val drawableRes: Int,
    @param:StringRes val labelRes: Int
) {
    Invoice(
        drawableRes = R.drawable.ic_card_invoice,
        labelRes = R.string.card_icon_invoice
    ),
    SevenEleven(
        drawableRes = R.drawable.ic_card_seven_eleven,
        labelRes = R.string.card_icon_seven_eleven
    ),
    FamilyMart(
        drawableRes = R.drawable.ic_card_family_mart,
        labelRes = R.string.card_icon_family_mart
    ),
    PxMart(
        drawableRes = R.drawable.ic_card_px_mart,
        labelRes = R.string.card_icon_px_mart
    ),
    Coffee(
        drawableRes = R.drawable.ic_card_coffee,
        labelRes = R.string.card_icon_coffee
    ),
    Fuel(
        drawableRes = R.drawable.ic_card_fuel,
        labelRes = R.string.card_icon_fuel
    ),
    ShoppingBag(
        drawableRes = R.drawable.ic_card_shopping_bag,
        labelRes = R.string.card_icon_shopping_bag
    ),
    Supermarket(
        drawableRes = R.drawable.ic_card_supermarket,
        labelRes = R.string.card_icon_supermarket
    ),
    Store(
        drawableRes = R.drawable.ic_card_store,
        labelRes = R.string.card_icon_store
    ),
    Tag(
        drawableRes = R.drawable.ic_card_tag,
        labelRes = R.string.card_icon_tag
    ),
    Utensils(
        drawableRes = R.drawable.ic_card_utensils,
        labelRes = R.string.card_icon_utensils
    ),
    CupSoda(
        drawableRes = R.drawable.ic_card_cup_soda,
        labelRes = R.string.card_icon_cup_soda
    ),
    Cake(
        drawableRes = R.drawable.ic_card_cake,
        labelRes = R.string.card_icon_cake
    ),
    Car(
        drawableRes = R.drawable.ic_card_car,
        labelRes = R.string.card_icon_car
    ),
    Train(
        drawableRes = R.drawable.ic_card_train,
        labelRes = R.string.card_icon_train
    ),
    Bike(
        drawableRes = R.drawable.ic_card_bike,
        labelRes = R.string.card_icon_bike
    ),
    Pill(
        drawableRes = R.drawable.ic_card_pill,
        labelRes = R.string.card_icon_pill
    ),
    Heart(
        drawableRes = R.drawable.ic_card_heart,
        labelRes = R.string.card_icon_heart
    ),
    Dumbbell(
        drawableRes = R.drawable.ic_card_dumbbell,
        labelRes = R.string.card_icon_dumbbell
    ),
    PawPrint(
        drawableRes = R.drawable.ic_card_paw_print,
        labelRes = R.string.card_icon_paw_print
    ),
    Film(
        drawableRes = R.drawable.ic_card_film,
        labelRes = R.string.card_icon_film
    ),
    BookOpen(
        drawableRes = R.drawable.ic_card_book_open,
        labelRes = R.string.card_icon_book_open
    ),
    Gamepad(
        drawableRes = R.drawable.ic_card_gamepad,
        labelRes = R.string.card_icon_gamepad
    ),
    Gift(
        drawableRes = R.drawable.ic_card_gift,
        labelRes = R.string.card_icon_gift
    )
}
