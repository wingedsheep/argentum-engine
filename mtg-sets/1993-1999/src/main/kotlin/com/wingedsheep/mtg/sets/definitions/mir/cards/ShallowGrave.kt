package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CollectionFilter

val ShallowGrave = card("Shallow Grave") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Return the top creature card of your graveyard to the battlefield. That creature gains haste " +
        "until end of turn. Exile it at the beginning of the next end step."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val top = filter(creatures, CollectionFilter.LastAdded)
            val returned = moveTracked(top, CardDestination.ToZone(Zone.BATTLEFIELD))
            ifNotEmpty(returned) {
                run(Effects.GrantKeyword(Keyword.HASTE, returned.asTarget))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(returned),
                    effect = Effects.Exile(returned.asTarget, fromZone = Zone.BATTLEFIELD)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "John Coulthart"
        flavorText = "Good help is hard to dig up."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5c782cc-c951-4c6f-a93f-774ae6c1c214.jpg?1783947088"
        ruling("2004-10-04", "Only exiles the creature if the creature is still on the battlefield at the beginning of the end step.")
    }
}
