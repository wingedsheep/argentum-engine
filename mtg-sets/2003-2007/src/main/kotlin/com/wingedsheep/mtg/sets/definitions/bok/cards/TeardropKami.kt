package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TeardropKami = card("Teardrop Kami") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: You may tap or untap target creature."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(t), "Tap target creature"),
                    Mode.noTarget(Effects.Untap(t), "Untap target creature")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Michael Sutfin"
        flavorText = "\"Do not fall into the trap of thinking you understand the kami. Cannot a drop of water be dew on the meadow, a glacier's thaw, or the tear of a child?\"\n—Sensei Hisoka"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b015ae03-c083-4e4a-b4a2-88e55aef9001.jpg?1783944202"
    }
}
