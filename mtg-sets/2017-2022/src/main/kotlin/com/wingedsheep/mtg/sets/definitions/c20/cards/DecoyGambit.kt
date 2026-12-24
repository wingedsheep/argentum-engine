package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DecoyGambit = card("Decoy Gambit") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "For each opponent, choose up to one target creature that player controls, then return that " +
        "creature to its owner's hand unless its controller has you draw a card."

    spell {
        targets(
            TargetFilter.CreatureOpponentControls,
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true,
        )
        effect = Effects.Pipeline {
            val targets = gather(CardSource.ChosenTargets)
            val spared = collectFrom(Player.EachOpponent) {
                val mine = filter(gather(CardSource.ChosenTargets), GameObjectFilter.Creature.youControl())
                chooseUpTo(
                    1, mine,
                    prompt = "Choose your creature to have the caster draw a card instead of returning it",
                )
            }
            run(Effects.DrawCards(spared.count))
            move(exclude(targets, spared), CardDestination.ToZone(Zone.HAND))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Ravenna Tran"
        flavorText = "\"We'll distract them. The rest of you, get out of here!\"\n—Alux, Skysail defender"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39671ac5-c730-4ba2-a2d9-23d5ac13f12b.jpg?1783931222"
        ruling("2020-04-17", "As the Decoy Gambit resolves, first the next opponent in turn order (or, if it’s an opponent’s turn, the opponent whose turn it is) chooses whether you’ll draw a card or return their creature that was targeted to its owner’s hand, then each other opponent in turn order does so knowing the choices made before them. After all choices are made, you draw the appropriate number of cards. After you’ve drawn, the appropriate creatures are all simultaneously returned to their owners’ hands.")
        ruling("2020-04-17", "If a creature targeted by Decoy Gambit changes controller, it’s no longer a legal target.")
        ruling("2020-04-17", "For each opponent, if you didn’t choose a target creature they control or if that creature has become an illegal target, that player can’t choose for you to draw a card.")
    }
}
