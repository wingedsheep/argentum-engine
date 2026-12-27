package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KindleTheCarnage = card("Kindle the Carnage") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Discard a card at random. If you do, Kindle the Carnage deals damage equal to that card's mana value to each creature. You may repeat this process any number of times."

    spell {
        effect = Effects.RepeatWhile(
            body = Effects.Pipeline {
                val card = chooseRandom(1, gather(Zone.HAND))
                discard(card)
                ifNotEmpty(card) {
                    run(Effects.ForEachInGroup(
                        GroupFilter.AllCreatures,
                        Effects.DealDamage(DynamicAmounts.manaValueSumOf(card), EffectTarget.IterationEntity)
                    ))
                }
            },
            repeatCondition = RepeatCondition.PlayerChooses(
                decider = EffectTarget.Controller,
                prompt = "Discard another card at random to repeat the process?",
                onlyIf = Conditions.CardsInHandAtLeast(1)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Dany Orizio"
        flavorText = "\"Start knockin' heads, boys, and don't stop 'til the ragamuffyn sings!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b5dfa91-8f93-41b7-95e9-3374550f1617.jpg?1783943419"
        ruling("2006-05-01", "A single regeneration shield is sufficient to save a particular creature, no matter how many instances of damage are on it.")
        ruling("2006-05-01", "A creature that’s been dealt lethal damage by an iteration of this effect will remain on the battlefield and be dealt more damage by any further iterations. After you stop, all creatures that have been dealt lethal damage are put into their owners’ graveyards at the same time.")
        ruling("2006-05-01", "Any damage prevention or regeneration abilities must be activated before Kindle the Carnage starts resolving in order to have any effect. You can’t wait to see which (if any) cards are discarded.")
        ruling("2006-05-01", "You decide whether to repeat the process after each iteration. In other words, you discard a card, see what it is, Kindle the Carnage deals damage, then you decide whether to continue. If so, you discard a card, see what it is, Kindle the Carnage deals damage, then you decide whether to continue, and so on.")
        ruling("2006-05-01", "All the damage has the same source. However, each iteration of this process is a separate instance of damage. An effect that prevents damage the “next time” this card would deal it will prevent damage from only one iteration.")
    }
}
