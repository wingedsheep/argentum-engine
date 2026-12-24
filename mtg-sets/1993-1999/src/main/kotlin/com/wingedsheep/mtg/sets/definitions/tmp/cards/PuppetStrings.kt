package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PuppetStrings = card("Puppet Strings") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: You may tap or untap target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(t), "Tap target"),
                    Mode.noTarget(Effects.Untap(t), "Untap target")
                ),
                countsAsModalSpell = false
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "304"
        artist = "Scott Kirschner"
        flavorText = "\"Have no illusions,\" Volrath warned Greven, \"about free will.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92b55586-9ea3-403e-96ec-2604f91c79cc.jpg?1783946601"
    }
}
