package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GraveConsequences = card("Grave Consequences") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Each player may exile any number of cards from their graveyard. Then each player loses 1 life for each card in their graveyard.\n" +
        "Draw a card."

    spell {
        effect = Effects.Pipeline {
            // Everyone chooses before any of the cards leave their graveyards.
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val picks = chooseAnyNumber(
                    gather(Zone.GRAVEYARD),
                    prompt = "Choose cards to exile. You lose 1 life for each card left in your graveyard.",
                    selectedLabel = "Exile",
                )
                // Public choices are known to the next player in turn order.
                reveal(picks, revealToSelf = false, fromZone = Zone.GRAVEYARD)
                picks
            }
            exile(chosen)
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.LoseLife(DynamicAmounts.count(Player.You, Zone.GRAVEYARD), EffectTarget.Controller))
            }
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9ad5f9f2-282a-4ee0-a259-cc24404ddf6f.jpg"
    }
}
