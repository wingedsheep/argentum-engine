package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DivergentTransformations = card("Divergent Transformations") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Undaunted (This spell costs {1} less to cast for each opponent.)\n" +
        "Exile two target creatures. For each of those creatures, its controller reveals cards from the " +
        "top of their library until they reveal a creature card, puts that card onto the battlefield, then " +
        "shuffles the rest into their library."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.playerCount()),
            ),
        )
    }

    spell {
        targets(TargetFilter.Creature, count = 2)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ChosenTargets)
            val controllers = captureControllers(creatures)
            exile(creatures)
            forEachCaptured(creatures, creatures, controllers) { count ->
                run(Effects.Repeat(count.amount, Effects.Pipeline {
                    val (found, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                    reveal(revealed, fromZone = Zone.LIBRARY, toZone = Zone.BATTLEFIELD)
                    move(found, CardDestination.ToZone(Zone.BATTLEFIELD))
                    run(Effects.ShuffleLibrary())
                }))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fb220db-604d-4779-9f57-fbcaf5c92cbf.jpg?1783937088"
        ruling("2016-11-08", "The two creatures that are put onto the battlefield are put onto the battlefield sequentially. Triggered abilities of the second won't see the first enter the battlefield.")
        ruling("2016-11-08", "Causing an opponent to lose the game after you've announced that you're casting a spell with undaunted and determined its total cost won't cause you to have to pay more mana.")
        ruling("2016-11-08", "Effects that reduce what you pay to cast a spell don't affect its mana value.")
        ruling("2016-11-08", "You can't cast Divergent Transformations without two target creatures. If a targeted creature becomes an illegal target for Divergent Transformations after it's been cast, its controller won't exile or replace that creature, but the other creature is still affected.")
        ruling("2016-11-08", "If one player's creatures are exiled this way, that player repeats this process twice.")
        ruling("2016-11-08", "Any abilities that trigger during the resolution of Divergent Transformations will wait to be put onto the stack until Divergent Transformations finishes resolving. An ability that triggers on the first creature entering the battlefield may target the second creature and vice versa.")
        ruling("2016-11-08", "If the controller of a creature exiled this way has no creature cards left in their library, that player reveals the cards in their library, then shuffles it.")
        ruling("2016-11-08", "If two players' creatures are exiled this way, start with the player whose turn it is. If that player controlled a creature exiled this way, that player follows the process on Divergent Transformations to replace it. If not, proceed to the next player in turn order. Repeat until the players who controlled the exiled creatures have each replaced those creatures.")
    }
}
