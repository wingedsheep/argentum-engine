package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate

val WindsOfAbandon = card("Winds of Abandon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target creature you don't control. For each creature exiled this way, its controller searches their library for a basic land card. Those players put those cards onto the battlefield tapped, then shuffle.\n" +
        "Overload {4}{W}{W} (You may cast this spell for its overload cost. If you do, change \"target\" in its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{W}{W}"))

    spell {
        val notYours = GameObjectFilter.Creature.withControllerPredicate(
            ControllerPredicate.Not(ControllerPredicate.ControlledByYou)
        )
        val creature = target(TargetFilter(notYours))

        fun abandon(overloaded: Boolean) = Effects.Pipeline {
            val creatures = if (overloaded) gather(GroupFilter(notYours)) else storeEntity(creature)
            val controllers = captureControllers(creatures)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
            // Each controller searches once, then all chosen lands enter together (CR 701.23h–i).
            val (lands, searchers) = forEachCapturedCollecting(exiled, creatures, controllers) { count ->
                val basics = gather(CardSource.FromZone(Zone.LIBRARY, filter = GameObjectFilter.BasicLand), search = true)
                val found = chooseUpTo(count.amount, basics, prompt = "Search your library for basic land cards")
                listOf(found, storePlayer())
            }
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
            forEachPlayer(searchers.asPlayers) {
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            }
        }

        effect = abandon(false)
        overloadEffect = abandon(true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Noah Bradley"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bb17913-fe4d-4acd-9b75-71f5a90f898b.jpg?1783933150"
        ruling("2019-06-14", "If a creature is exiled but ends up in another zone, it's still a \"creature exiled this way\" for Winds of Abandon.")
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-01-12", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2024-01-12", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-01-12", "If you don't pay the overload cost of a spell with overload, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
    }
}
