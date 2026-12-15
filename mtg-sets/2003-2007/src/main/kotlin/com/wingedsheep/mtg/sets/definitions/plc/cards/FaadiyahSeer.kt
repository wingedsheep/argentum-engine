package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Fa'adiyah Seer
 * {1}{G}
 * Creature — Human Shaman
 * 1/1
 * {T}: Draw a card and reveal it. If it isn't a land card, discard it.
 *
 * The green Planar Chaos shift of Sindbad, scripted the same way.
 */
val FaadiyahSeer = card("Fa'adiyah Seer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "{T}: Draw a card and reveal it. If it isn't a land card, discard it."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            // Peek at the card about to be drawn so the pipeline can branch on it after the
            // draw. The InZone(HAND) re-check keeps it honest: if the draw is replaced or the
            // library is empty, the peeked card never reaches the hand and nothing is revealed
            // or discarded (the 2007 ruling).
            val toDraw = gather(CardSource.TopOfLibrary(1))
            run(Effects.DrawCards(1))
            val drawn = filter(toDraw, GameObjectFilter.Any.currentlyIn(Zone.HAND))
            reveal(drawn, revealToSelf = false)
            val (_, notLand) = filterSplit(drawn, GameObjectFilter.Land)
            discard(notLand)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Heather Hudson"
        flavorText = "\"My visions don't show me home. They show me where home is yet to be found.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a9985e8-535d-4815-8a58-a98c3edb68d4.jpg?1783943137"
        ruling("2007-02-01", "If the draw is replaced by another effect, none of the rest of Fa'adiyah Seer's ability applies, even if the draw is replaced by another draw (such as with Enduring Renewal).")
        ruling("2007-02-01", "To avoid confusion, reveal the card you draw before putting it with the rest of the cards in your hand.")
    }
}
