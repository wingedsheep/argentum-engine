package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShiArSoldier = card("Shi'ar Soldier") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shi'ar Soldier"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "{U}, {T}: Return another target permanent you control to its owner's hand. Activate only during " +
        "your turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl()).other())
        effect = Effects.ReturnToHand(t)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "637"
        artist = "Tyler Walpole"
        flavorText = "\"For the Majestrix! For Chandilar!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fb26734-efbf-4d0b-9fcc-63a2db68adba.jpg?1783903069"
    }
}
