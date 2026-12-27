package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val PlungeIntoDarkness = card("Plunge into Darkness") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Sacrifice any number of creatures. You gain 3 life for each creature sacrificed this way.\n" +
        "• Pay any amount of life, then look at that many cards from the top of your library. Put one of " +
        "those cards into your hand and exile the rest.\n" +
        "Entwine {B} (Choose both if you pay the entwine cost.)"

    entwine("{B}")

    spell {
        entwineModal {
            mode("Sacrifice any number of creatures and gain 3 life for each") {
                effect = Effects.Pipeline {
                    val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature, forSacrifice = true))
                    val chosen = chooseAnyNumber(creatures, prompt = "Choose any number of creatures to sacrifice", useTargetingUI = true)
                    sacrifice(chosen)
                    run(Effects.GainLife(chosen.count * 3))
                }
            }
            mode("Pay any amount of life, look at that many cards, keep one and exile the rest") {
                effect = Effects.MayPayAnyAmountOfLife(
                    then = Patterns.Library.lookAtTopAndKeep(
                        count = DynamicAmounts.xValue(),
                        keepCount = DynamicAmounts.fixed(1),
                        restDestination = CardDestination.ToZone(Zone.EXILE)
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d21c74b4-dd9e-43d6-ad0a-06e026a8d672.jpg?1783944397"
        ruling("2004-12-01", "Everything other than the mode/entwine choice (and paying the {1}{B}, of course) is done on resolution.")
        ruling("2004-12-01", "Assuming the entwine cost has been paid, the effect is (1) sacrifice any number of creatures, (2) gain 3 life for each sacrificed creature, (3) choose X, (4) pay X life, and (5) look at the top X cards of your library, put one into your hand, and exile the rest.")
    }
}
