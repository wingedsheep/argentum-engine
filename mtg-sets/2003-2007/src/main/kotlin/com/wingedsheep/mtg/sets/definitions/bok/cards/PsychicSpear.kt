package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PsychicSpear = card("Psychic Spear") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. You choose a Spirit or Arcane card from it. That player discards that card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.RevealHand(t) then Effects.Pipeline {
            val options = gather(Zone.HAND, t.asPlayer, GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
            val selected = chooseExactly(1, options, prompt = "Choose a Spirit or Arcane card to discard")
            discard(selected, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Ron Spears"
        flavorText = "\"The wizards of Takenuma Swamp faced the horrors of humanity every day. It's no wonder they fared so well against the kami.\"\n—*Observations of the Kami War*"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c2f024b-e77e-426b-930e-85b87e046f9b.jpg?1783944196"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}
