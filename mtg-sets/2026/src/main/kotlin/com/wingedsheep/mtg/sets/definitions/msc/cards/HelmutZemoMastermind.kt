package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HelmutZemoMastermind = card("Helmut Zemo, Mastermind") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Noble Villain"
    power = 2
    toughness = 2
    oracleText = "Whenever Helmut Zemo attacks, you may cast target instant or sorcery card with mana value less " +
        "than or equal to his power from your graveyard. If that spell would be put into your graveyard, " +
        "exile it instead. If you cast a spell this way, put a +1/+1 counter on Helmut Zemo."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedByYou().manaValueAtMostDynamic(DynamicAmounts.powerOf(EffectTarget.Self)), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val card = gather(CardSource.ChosenTargets)
            run(Effects.May(Effects.CastFromCollection(
                card, insteadOfGraveyard = AfterResolveDestination.EXILE, storeCastTo = "castSpell"
            )))
            run(Effects.If(Conditions.CollectionContainsMatch("castSpell"), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/545f7f8d-f6a3-4e85-a53c-3eb9b28ebd14.jpg?1783903292"
    }
}
