package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HelmOfObedience = card("Helm of Obedience") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Target opponent mills a card, then repeats this process until a creature card or X " +
        "cards have been put into their graveyard this way, whichever comes first. If one or more creature " +
        "cards were put into that graveyard this way, sacrifice this artifact and put one of them onto the " +
        "battlefield under your control. X can't be 0."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        minimumXValue = 1
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            // A replacement that exiles a milled card neither increments X's tally nor stops the loop.
            val milled = repeatAccumulating { previous ->
                val arrived = filter(mill(1, opponent.asPlayer), GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
                val total = storeNumber(DynamicAmounts.distinctEntitiesIn(listOf(previous, arrived)))
                arrived to RepeatCondition.WhileCondition(Conditions.All(
                    Conditions.Not(whenMatches(arrived, GameObjectFilter.Creature)),
                    Conditions.CompareAmounts(total.amount, ComparisonOperator.LT, DynamicAmounts.xValue()),
                    Conditions.CompareAmounts(DynamicAmounts.count(opponent.asPlayer, Zone.LIBRARY), ComparisonOperator.GT, 0)
                ))
            }
            val creatures = filter(milled, GameObjectFilter.Creature)
            ifNotEmpty(creatures) {
                run(Effects.SacrificeTarget(EffectTarget.Self))
                val taken = chooseExactly(1, creatures, prompt = "Put a creature onto the battlefield under your control.")
                move(taken, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b17e9216-b1ed-4101-a04e-2bb139ccfa55.jpg?1783947163"
        ruling("2008-10-01", "You put the creature card onto the battlefield even if you can’t sacrifice Helm of Obedience (because it’s left the battlefield by the time its ability resolves, for example).")
        ruling("2008-10-01", "If an effect like that of Leyline of the Void prevents cards from being put into your opponent’s graveyard, the process described in the first sentence of Helm of Obedience’s effect will never stop. Your opponent’s entire library will be exiled, even if X is 1.")
    }
}
