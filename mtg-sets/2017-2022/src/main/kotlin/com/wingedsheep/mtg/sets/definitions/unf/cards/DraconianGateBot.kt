package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DraconianGateBot = card("Draconian Gate-Bot") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Robot"
    power = 4
    toughness = 2
    oracleText = "When this creature enters, choose one —\n" +
        "• Open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "• Destroy target Attraction. (It's put into its owner's junkyard.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.OpenAttraction()),
                mode("Destroy target Attraction.") {
                    effect = Effects.Destroy(target(TargetFilter.Permanent.withSubtype("Attraction")))
                }
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "188"
        artist = "Ralph Horsley"
        flavorText = "\"YOU MUST BE THIS TALL TO RIDE. YOU HAVE TEN SECONDS TO COMPLY.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c97bdec-d085-4929-927b-ba0d81a2987d.jpg?1783920532"
        ruling("2022-10-07", "If an Attraction that is not normally an Attraction (probably because it's a copy of an Attraction) is destroyed, it will go to its owner's graveyard as normal, not their junkyard.")
    }
}
