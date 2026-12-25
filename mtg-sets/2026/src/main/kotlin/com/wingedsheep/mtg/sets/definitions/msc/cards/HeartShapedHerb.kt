package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val HeartShapedHerb = card("Heart-Shaped Herb") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If a source an opponent controls would deal damage to you, prevent 1 of that damage.\n" +
        "{2}, {T}, Sacrifice this artifact: You may sacrifice a creature. If you do, return that card to " +
        "the battlefield under its owner's control with three +1/+1 counters on it and you become the " +
        "monarch."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(1),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You, source = GameObjectFilter.Any.opponentControls())
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.BATTLEFIELD, Player.You, GameObjectFilter.Creature))
            val chosen = chooseUpTo(1, creatures, prompt = "You may sacrifice a creature")
            ifNotEmpty(chosen) {
                run(Effects.IfYouDo(
                    Effects.SacrificeTarget(chosen.asTarget(0)),
                    Effects.Move(
                        chosen.asTarget(0), Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
                        entryCounters = listOf(EntryCounter(CounterType.PLUS_ONE_PLUS_ONE, count = DynamicAmounts.fixed(3)))
                    ) then Effects.BecomeMonarch(),
                    successCriterion = SuccessCriterion.PermanentsSacrificed
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Andreia Ugrai"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1725b91a-bac4-4f91-b2b5-bb66086b54a3.jpg?1796744832"
    }
}
