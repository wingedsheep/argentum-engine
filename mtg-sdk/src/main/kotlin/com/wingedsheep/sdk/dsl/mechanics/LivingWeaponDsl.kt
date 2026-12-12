package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color

/** Create the Germ and attach the Equipment in the same resolution. */
fun CardBuilder.livingWeapon(imageUri: String? = null) = equipmentMakesItsOwnBearer(
    token = Effects.CreateToken(
        power = 0,
        toughness = 0,
        colors = setOf(Color.BLACK),
        creatureTypes = setOf("Phyrexian", "Germ"),
        imageUri = imageUri
    ),
    reminderText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian " +
        "Germ creature token, then attach this to it.)"
)
