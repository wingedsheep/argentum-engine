package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GuffRewritesHistory = card("Guff Rewrites History") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "For each player, choose target nonenchantment, nonland permanent that player controls. Those " +
        "permanents' owners shuffle them into their libraries. Each player who controlled one of those " +
        "permanents exiles cards from the top of their library until they exile a nonland card, then puts " +
        "the rest on the bottom of their library in a random order. Each player may cast the nonland card " +
        "they exiled without paying its mana cost."

    spell {
        target = TargetObject(
            filter = TargetFilter.NonlandPermanent.withCardPredicate(CardPredicate.Not(CardPredicate.IsEnchantment)),
            ownerDistribution = OwnerDistribution.EXACTLY_ONE,
            distributeByController = true
        )
        effect = Effects.Pipeline {
            val permanents = gather(CardSource.ChosenTargets)
            val players = captureControllers(permanents)
            run(Effects.ForEachInCollection(permanents, Effects.ShuffleIntoLibrary(EffectTarget.IterationEntity)))
            val spells = collectFrom(players.asPlayers) {
                val (hit, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
                exile(seen)
                toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
                hit
            }
            forEachPlayer(Player.ActivePlayerFirst) {
                val own = filter(spells, GameObjectFilter.Any.ownedByYou())
                castOneForFree(own)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "737"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e16c6ab7-cab9-4ee3-9f17-d6817f61efcc.jpg?1783915480"
    }
}
