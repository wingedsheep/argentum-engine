package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DisorderInTheCourt = card("Disorder in the Court") {
    manaCost = "{X}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Exile X target creatures, then investigate X times. Return the exiled cards to the battlefield " +
        "tapped under their owners' control at the beginning of the next end step. (To investigate, create " +
        "a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    spell {
        targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            run(Effects.Investigate(DynamicAmounts.xValue()))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    move(
                        exiled, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped),
                        underOwnersControl = true
                    )
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/576bee63-54d8-4d5c-ab30-6c9b2a72a501.jpg?1783924997"
    }
}
