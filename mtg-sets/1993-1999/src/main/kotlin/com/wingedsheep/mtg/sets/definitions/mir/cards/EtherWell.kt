package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EtherWell = card("Ether Well") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Put target creature on top of its owner's library. If that creature is red, you may put it on the " +
        "bottom of its owner's library instead."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature.withColor(Color.RED), creature),
            Effects.ChooseAction(
                listOf(
                    EffectChoice("Put it on top of its owner's library", Effects.PutOnTopOfLibrary(creature)),
                    EffectChoice("Put it on the bottom of its owner's library", Effects.PutOnBottomOfLibrary(creature))
                )
            ),
            Effects.PutOnTopOfLibrary(creature)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Charles Gillespie"
        flavorText = "\"Whoa—my tail will *never* fit through that hole!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a2cf195-01bf-4076-a0c6-ca5403d84f7d.jpg?1783947111"
        ruling("2004-10-04", "The choice of where to put the creature is made on resolution.")
    }
}
