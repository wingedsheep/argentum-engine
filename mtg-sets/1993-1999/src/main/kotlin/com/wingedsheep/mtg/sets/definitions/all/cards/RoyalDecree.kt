package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoyalDecree = card("Royal Decree") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {W} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Whenever a Swamp, Mountain, black permanent, or red permanent becomes tapped, this enchantment " +
        "deals 1 damage to that permanent's controller."

    cumulativeUpkeep(ManaCost.parse("{W}"))

    triggeredAbility {
        val permanent = GameObjectFilter.Land.withSubtype(Subtype.SWAMP) or
            GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN) or
            GameObjectFilter.Permanent.withColor(Color.BLACK) or
            GameObjectFilter.Permanent.withColor(Color.RED)
        trigger = Triggers.a(permanent).becomesTapped()
        effect = Effects.DealDamage(1, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever a Swamp, Mountain, black permanent, or red permanent becomes tapped, " +
            "this enchantment deals 1 damage to that permanent's controller."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d22231f5-30af-4f46-b2c9-0b71124c6939.jpg?1783947199"
        ruling("2008-10-01", "Royal Decree’s ability will trigger a maximum of once for each permanent that becomes tapped, even if that permanent meets multiple criteria. (For example, Badlands is both a Swamp and a Mountain.)")
    }
}
