package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.PipelineBuilder
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate

private val creatureYouDontControl = GameObjectFilter.Creature.withControllerPredicate(
    ControllerPredicate.Not(ControllerPredicate.ControlledByYou)
)

private fun PipelineBuilder.exileAndRampEachController(source: CardSource) {
    val creatures = gather(source)
    val controllers = captureControllers(creatures)
    val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
    forEachCaptured(exiled, original = creatures, controllers = controllers) { count ->
        run(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                count = count.amount,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )
        )
    }
}

val WindsOfAbandon = card("Winds of Abandon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target creature you don't control. For each creature exiled this way, its controller " +
        "searches their library for a basic land card. Those players put those cards onto the battlefield " +
        "tapped, then shuffle.\n" +
        "Overload {4}{W}{W} (You may cast this spell for its overload cost. If you do, change \"target\" " +
        "in its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{W}{W}"))

    spell {
        target(TargetFilter(creatureYouDontControl))
        effect = Effects.Pipeline { exileAndRampEachController(CardSource.ChosenTargets) }

        overloadEffect = Effects.Pipeline {
            exileAndRampEachController(CardSource.BattlefieldMatching(creatureYouDontControl))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Noah Bradley"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bb17913-fe4d-4acd-9b75-71f5a90f898b.jpg?1783933150"
        ruling(
            "2024-01-12",
            "Because a spell with overload doesn't target when its overload cost is paid, it may affect " +
                "permanents with hexproof or with protection from the appropriate color."
        )
        ruling(
            "2024-01-12",
            "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't " +
                "choose to pay its overload cost instead."
        )
        ruling(
            "2019-06-14",
            "If a creature is exiled but ends up in another zone, it's still a \"creature exiled this way\" " +
                "for Winds of Abandon."
        )
    }
}
