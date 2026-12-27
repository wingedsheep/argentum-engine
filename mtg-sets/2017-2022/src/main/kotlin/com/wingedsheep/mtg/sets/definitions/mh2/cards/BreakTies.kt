package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BreakTies = card("Break Ties") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact.\n" +
        "• Destroy target enchantment.\n" +
        "• Exile target card from a graveyard.\n" +
        "Reinforce 1—{W} ({W}, Discard this card: Put a +1/+1 counter on target creature.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        description = "Reinforce 1—{W}"
        val x = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, x)
    }

    spell {
        modal {
            mode("Destroy target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.Destroy(artifact)
            }
            mode("Destroy target enchantment") {
                val enchantment = target(TargetFilter.Enchantment)
                effect = Effects.Destroy(enchantment)
            }
            mode("Exile target card from a graveyard") {
                val card = target(TargetFilter.CardInGraveyard)
                effect = Effects.Exile(card)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Tyler Walpole"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/723ec2ef-aa82-449d-88b0-405d06454fc2.jpg?1783926894"
    }
}
