package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EbonyCharm = card("Ebony Charm") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target opponent loses 1 life and you gain 1 life.\n" +
        "• Exile up to three target cards from a single graveyard.\n" +
        "• Target creature gains fear until end of turn. (It can't be blocked except by artifact creatures " +
        "and/or black creatures.)"

    spell {
        modal(chooseCount = 1) {
            mode("Target opponent loses 1 life and you gain 1 life") {
                val opponent = target(Targets.Opponent)
                effect = Effects.LoseLife(1, opponent) then Effects.GainLife(1)
            }
            mode("Exile up to three target cards from a single graveyard") {
                targets(TargetFilter.CardInGraveyard, count = 3, optional = true, sameOwner = true)
                effect = Effects.ForEachTarget(
                    Effects.Move(EffectTarget.ContextTarget(0), Zone.EXILE)
                )
            }
            mode("Target creature gains fear until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.FEAR, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Gerry Grace"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/937c8016-43c8-418b-9057-b5d6715f71f7.jpg?1783947094"
        ruling("2004-10-04", "It targets the cards in the graveyard. These targets are selected when casting the spell.")
    }
}
