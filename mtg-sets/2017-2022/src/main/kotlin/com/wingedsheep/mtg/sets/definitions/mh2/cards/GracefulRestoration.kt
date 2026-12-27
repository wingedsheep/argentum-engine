package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GracefulRestoration = card("Graceful Restoration") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "BW"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Return target creature card from your graveyard to the battlefield with an additional +1/+1 counter on it.\n" +
        "• Return up to two target creature cards with power 2 or less from your graveyard to the battlefield."

    spell {
        modal(chooseCount = 1) {
            mode("Return a creature with an additional +1/+1 counter") {
                target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.Pipeline {
                    val creature = gather(CardSource.ChosenTargets)
                    move(creature, CardDestination.ToZone(Zone.BATTLEFIELD), addCounterType = CounterType.PLUS_ONE_PLUS_ONE)
                }
            }
            mode("Return up to two creatures with power 2 or less") {
                target = TargetObject(
                    filter = TargetFilter.CreatureInYourGraveyard.powerAtMost(2),
                    count = 2, optional = true
                )
                effect = Effects.Pipeline {
                    val creatures = gather(CardSource.ChosenTargets)
                    move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "201"
        artist = "Robbie Trevino"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f03d7c3c-02f2-4c42-bcfa-0b83de30f607.jpg?1783926814"
    }
}
