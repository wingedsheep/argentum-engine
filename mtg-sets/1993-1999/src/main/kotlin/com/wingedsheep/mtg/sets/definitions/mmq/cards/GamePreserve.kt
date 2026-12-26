package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player

val GamePreserve = card("Game Preserve") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, each player reveals the top card of their library. If all cards " +
        "revealed this way are creature cards, put those cards onto the battlefield under their owners' " +
        "control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val shown = collectFrom(Player.Each) {
                val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
                reveal(top)
                top
            }
            val creatures = filter(shown, GameObjectFilter.Creature)
            run(Effects.If(
                Conditions.CompareAmounts(shown.count, ComparisonOperator.EQ, creatures.count),
                then = Effects.Pipeline {
                    move(shown, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "248"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1bb62356-72bb-4dc1-a2f9-45a3aca62e41.jpg?1783945925"
    }
}
