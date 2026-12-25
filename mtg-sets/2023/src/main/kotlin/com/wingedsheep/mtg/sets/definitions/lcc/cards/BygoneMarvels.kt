package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BygoneMarvels = card("Bygone Marvels") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Descend 8 — When you cast this spell, if there are eight or more permanent cards in your " +
        "graveyard, copy this spell twice. You may choose new targets for the copies.\n" +
        "Return target permanent card from your graveyard to your hand. Exile Bygone Marvels."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        interveningIf = Conditions.CardsInGraveyardMatchingAtLeast(8, GameObjectFilter.Permanent)
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copies = DynamicAmounts.fixed(2))
    }

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Constantin Marin"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23f083f9-d6cd-4076-b926-e29d083bcb8f.jpg?1783913918"
        ruling("2023-11-10", "The triggered ability will resolve before Bygone Marvels does. If Bygone Marvels is countered in response to its own triggered ability, you will still copy Bygone Marvels twice.")
        ruling("2023-11-10", "Some descend triggered abilities include intervening \"if\" clauses (i.e. \"if you have [four or eight] permanent cards in your graveyard\" in the middle of the ability). Each of these abilities checks your graveyard at the moment it would trigger to see if it does. If you don't have the required number of permanent cards in your graveyard at that time, the ability doesn't trigger at all. If it does trigger, it will check again as it tries to resolve. If you don't have the required number of permanent cards in your graveyard at that time, the ability won't resolve and none of its effects will happen.")
        ruling("2023-11-10", "Cards with the ability word \"descend N\" have abilities that care if you have at least N permanent cards in your graveyard.")
    }
}
