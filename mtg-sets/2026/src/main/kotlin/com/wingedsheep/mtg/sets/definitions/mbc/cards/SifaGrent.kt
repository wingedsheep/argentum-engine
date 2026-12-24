package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SifaGrent = card("Sifa Grent") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Planeswalker — Sifa"
    oracleText = "Whenever a creature dies, target opponent loses 1 life and you gain 1 life.\n" +
        "+1: Goad up to two target creatures.\n" +
        "−6: Each opponent exiles the top two cards of their library. Until end of turn, you may play " +
        "those cards without paying their mana costs.\n" +
        "Sifa Grent can be your commander."

    startingLoyalty = 4

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(1, t) then Effects.GainLife(1)
    }

    loyaltyAbility(1) {
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.Goad(EffectTarget.ContextTarget(0)))
    }

    loyaltyAbility(-6) {
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.EachOpponent) { gather(CardSource.TopOfLibrary(2)) }
            exile(cards)
            run(Effects.GrantMayPlayFromExile(cards))
            run(Effects.GrantPlayWithoutPayingCost(cards))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8724ac3-45f2-4f4e-91c4-04c8d1c4eed5.jpg?1796744343"
    }
}
