package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val VolcanicWind = card("Volcanic Wind") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Volcanic Wind deals X damage divided as you choose among any number of target creatures, where X " +
        "is the number of creatures on the battlefield as you cast this spell."

    spell {
        val count = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).count()
        captureAtCast("x", count)
        targets(unlimited = true, minCount = 0, filter = TargetFilter.Creature, dynamicMaxCount = count)
        effect = Effects.DividedDamage(dynamicTotal = DynamicAmounts.capturedAtCast("x"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "223"
        artist = "Rebecca Guay"
        flavorText = "The Cho-Arrim call it \"the fury of Ramos.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c69dd00-46ce-42b2-a2ed-43b4cf04a975.jpg?1783945931"
        ruling("2004-10-04", "The value of X is determined at the time you announce this spell, and you choose the targets and the division of damage among those targets as part of the announcement as well.")
        ruling("2004-10-04", "If there are no creatures on the battlefield when you cast this, you do not pick any targets and it deals no damage.")
    }
}
