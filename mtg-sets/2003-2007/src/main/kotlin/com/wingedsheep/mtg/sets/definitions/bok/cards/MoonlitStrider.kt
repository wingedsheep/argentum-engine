package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoonlitStrider = card("Moonlit Strider") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 4
    oracleText = "Sacrifice this creature: Target creature you control gains protection from the color of your choice until end of turn.\n" +
        "Soulshift 3 (When this creature dies, you may return target Spirit card with mana value 3 or less from your graveyard to your hand.)"

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(t))
    }

    soulshift(3)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9d39ff1-402c-4218-ad42-276a22c087a7.jpg?1783944212"
    }
}
