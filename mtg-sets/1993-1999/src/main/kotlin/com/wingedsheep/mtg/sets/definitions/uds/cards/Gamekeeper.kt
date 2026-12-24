package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Gamekeeper = card("Gamekeeper") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, you may exile it. If you do, reveal cards from the top of your library " +
        "until you reveal a creature card. Put that card onto the battlefield and put all other cards " +
        "revealed this way into your graveyard."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Exile(EffectTarget.Self),
                then = Effects.Pipeline {
                    val (creature, cards) = gatherUntilMatch(GameObjectFilter.Creature)
                    reveal(cards)
                    move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                    toGraveyard(exclude(cards, creature))
                }
            ),
            sourceRequiredZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Scott Hampton"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6006c21-28b5-4550-8b4e-ac631f39cdf7.jpg?1783946063"
        ruling("2022-12-08", "If Gamekeeper is no longer in your graveyard as its triggered ability resolves, you can’t choose to exile it. You won’t reveal cards from your library.")
    }
}
