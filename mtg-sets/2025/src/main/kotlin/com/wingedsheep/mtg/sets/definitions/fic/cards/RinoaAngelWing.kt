package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RinoaAngelWing = card("Rinoa, Angel Wing") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel Warlock"
    power = 2
    toughness = 4
    oracleText = "At the beginning of combat on your turn, creatures you control with flying get +1/+1 and gain " +
        "vigilance until end of turn.\n" +
        "Whenever one or more attacking creatures you control die, you may return one of them to the " +
        "battlefield tapped under its owner's control with a flying counter on it. Do this only once each " +
        "turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Group.pumpAndGrantToAll(1, 1, Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl().withKeyword(Keyword.FLYING)))
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().attacking()).die()
        effectOncePerTurn = true
        effect = Effects.May(Effects.Pipeline {
            val choice = chooseExactly(
                1, triggerCaptured, filter = GameObjectFilter.Creature.nontoken().currentlyIn(Zone.GRAVEYARD),
                prompt = "Return an attacking creature that died"
            )
            move(
                choice, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped),
                underOwnersControl = true, addCounterType = CounterType.FLYING
            )
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "450"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76a9b08e-53f7-48d7-a024-3e2bf2318391.jpg?1783904654"
        ruling("2025-10-02", "If you're attacking with Rinoa and one or more other attacking creatures you control die at the same time, Rinoa's last ability will still trigger and see all of those creatures, including Rinoa.")
    }
}
