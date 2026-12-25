package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VanishIntoMemory = card("Vanish into Memory") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Exile target creature. You draw cards equal to that creature's power. At the beginning of your " +
        "next upkeep, return that card to the battlefield under its owner's control. If you do, discard " +
        "cards equal to that creature's toughness."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val power = storeNumber(DynamicAmounts.powerOf(t))
            val exiled = moveTracked(gather(CardSource.Entity(t)), CardDestination.ToZone(Zone.EXILE))
            run(Effects.DrawCards(power.amount))
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP, fireOnPlayer = EffectTarget.Controller,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    val returned = moveTracked(
                        exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true,
                        filter = GameObjectFilter.Any.currentlyIn(Zone.EXILE)
                    )
                    ifNotEmpty(returned) {
                        run(Effects.Discard(DynamicAmounts.toughnessOf(returned.asTarget(0))))
                    }
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Rebekah Lynn"
        flavorText = "Out of sight, into mind."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6da89cfe-274f-452d-a5ca-b034534898c7.jpg?1783943321"
        ruling("2017-03-14", "Vanish into Memory cares about the creature's power just before it left the battlefield and its toughness just after it returns to the battlefield. For example, if you target a 2/2 creature with two +1/+1 counters on it, you'll draw four cards, then when it returns to the battlefield without any counters on it, you'll discard two cards.")
        ruling("2017-03-14", "If the creature exiled with Vanish into Memory never returns to the battlefield (because it was a token creature, for example), you don't discard any cards.")
        ruling("2017-03-14", "If the creature exiled with Vanish into Memory isn't a creature card (for example, a crewed Vehicle), that card will still be returned to the battlefield, but not as a creature. Since the card returned to the battlefield has no toughness, you discard no cards.")
    }
}
