package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MurderousSpoils = card("Murderous Spoils") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature. It can't be regenerated. You gain control of all Equipment that " +
        "were attached to it. (This effect lasts indefinitely.)"

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Pipeline {
            val equipment = gather(CardSource.AttachedTo(t, GameObjectFilter.Permanent.withSubtype("Equipment")))
            run(Effects.Destroy(t, noRegenerate = true))
            run(Effects.ForEachInCollection(equipment, Effects.GainControl(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Adam Rex"
        flavorText = "Scavengers are always the first to pay their respects."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91ece344-c516-449e-ab7c-2e78d4778f02.jpg?1783944442"
    }
}
