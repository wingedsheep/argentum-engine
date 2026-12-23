package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WordOfBlasting = card("Word of Blasting") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target Wall. It can't be regenerated. Word of Blasting deals damage equal to that Wall's " +
        "mana value to the Wall's controller."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype(Subtype.WALL)))
        effect = Effects.Destroy(t, noRegenerate = true) then Effects.DealDamage(
            DynamicAmounts.manaValueOf(t),
            EffectTarget.PlayerRef(Player.ControllerOf("that Wall", t))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "224"
        artist = "Ken Meyer, Jr."
        flavorText = "\"Walls? What walls?\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46b383c8-d604-4131-a869-9e9d13e30b94.jpg?1783947481"
    }
}
