package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlaneswalkersMischief = card("Planeswalker's Mischief") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{3}{U}: Target opponent reveals a card at random from their hand. If it's an instant or sorcery " +
        "card, exile it. You may cast it without paying its mana cost for as long as it remains exiled. At " +
        "the beginning of the next end step, if you haven't cast it, return it to its owner's hand. " +
        "Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        timing = TimingRule.SorcerySpeed
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed) {
                val spell = filter(revealed, GameObjectFilter.InstantOrSorcery)
                val exiled = moveTracked(spell, CardDestination.ToZone(Zone.EXILE))
                run(Effects.GrantMayPlayFromExile(
                    from = exiled, expiry = MayPlayExpiry.Permanent,
                    nonLandOnly = true, withoutPayingManaCost = true
                ))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END, carry = listOf(exiled),
                    interveningIf = Conditions.CollectionContainsMatch(exiled),
                    effect = Effects.ForEachInCollection(
                        exiled, Effects.Move(EffectTarget.IterationEntity, Zone.HAND, fromZone = Zone.EXILE)
                    )
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79aa232c-3f16-4c68-99dc-09a7aeef477b.jpg?1783945625"
        ruling("2004-10-04", "If the opponent has no cards in hand, then the ability does nothing.")
        ruling("2004-10-04", "If Planeswalker’s Mischief leaves the battlefield, any cards it exiled are still under the effect of the ability and can be cast (and if they are not cast, they are returned to the owner’s hand).")
        ruling("2004-10-04", "When cast, the card goes to its owner’s graveyard after it resolves.")
    }
}
