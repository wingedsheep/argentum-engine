package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val BreathstealersCrypt = card("Breathstealer's Crypt") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Enchantment"
    oracleText = "If a player would draw a card, instead they draw a card and reveal it. If it's a creature card, " +
        "that player discards it unless they pay 3 life."

    replacementEffect(
        ReplaceDrawWith(
            appliesTo = EventPattern.DrawEvent(player = Player.Each),
            replacementEffect = Effects.Pipeline {
                // The replacement runs as the drawing player. Keep only newly drawn cards
                // so that an earlier draw this turn can never be discarded instead.
                val before = gather(CardSource.FromZone(Zone.HAND))
                run(Effects.DrawCards(1))
                val after = gather(CardSource.FromZone(Zone.HAND, filter = GameObjectFilter.Any.drawnThisTurn()))
                val drawn = exclude(after, minus = before)
                reveal(drawn, fromZone = Zone.LIBRARY, toZone = Zone.HAND)
                val creatures = filter(drawn, GameObjectFilter.Creature)
                ifNotEmpty(creatures) {
                    run(Effects.PayOrSuffer(
                        cost = Costs.pay.PayLife(3),
                        suffer = Effects.Pipeline { discard(creatures) },
                        consequenceDescription = "discard the revealed creature"
                    ))
                }
            }
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Blackie del Rio"
        flavorText = "\"Far too many soldiers have died in their beds.\"\n—Telim'Tor"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f87ace53-d77c-4df5-b200-4be2ac2b7fdb.jpg?1783946979"
    }
}
