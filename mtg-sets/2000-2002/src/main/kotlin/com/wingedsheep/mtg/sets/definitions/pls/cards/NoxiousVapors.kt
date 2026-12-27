package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NoxiousVapors = card("Noxious Vapors") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player reveals their hand, chooses one card of each color from it, then discards all other " +
        "nonland cards."

    spell {
        effect = Effects.Pipeline {
            forEachPlayer(Player.Each) { run(Effects.RevealHand(EffectTarget.Controller)) }
            val discards = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val hand = gather(Zone.HAND)
                // A multicolored card can be chosen again for another color.
                val remaining = Color.entries.fold(hand) { rest, color ->
                    val kept = chooseExactly(
                        1, from = hand, filter = GameObjectFilter.Any.withColor(color, fixedColor = true),
                        prompt = "Keep a ${color.name.lowercase()} card"
                    )
                    exclude(rest, kept)
                }
                listOf(filter(remaining, GameObjectFilter.Nonland))
            }.single()
            discard(discards)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Ben Thompson"
        flavorText = "Urborg would just as soon steal your memories as your life."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3cf9326-6e1c-4a05-abea-16d6b6cb2a6d.jpg?1783945620"
    }
}
