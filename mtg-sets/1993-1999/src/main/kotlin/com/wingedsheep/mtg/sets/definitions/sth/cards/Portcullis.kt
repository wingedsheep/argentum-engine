package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Portcullis = card("Portcullis") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a creature enters, if there are two or more other creatures on the battlefield, exile " +
        "that creature. Return that card to the battlefield under its owner's control when this artifact " +
        "leaves the battlefield."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.notTriggeringEntity()).count(),
            ComparisonOperator.GTE, 2
        )
        effect = Effects.Pipeline {
            val entrant = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            exile(entrant)
            // Each creature gets its own delayed return, even if the artifact later loses its abilities.
            run(Effects.CreateDelayedTrigger(
                trigger = Triggers.self.leaves(),
                watchedTarget = EffectTarget.Self,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                carry = listOf(entrant),
                effect = Effects.Pipeline {
                    move(entrant, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4de4af2-fa75-4a87-b0e1-0117727917a5.jpg?1783946536"
        ruling("2009-10-01", "The creature does enter, so any other abilities that trigger on it entering trigger. This follows the normal rules for timing triggered abilities: first, the current player puts their abilities on the stack in any order, then each other player in turn order does the same. Portcullis' own ability is included in this, so it could result in the creature being exiled after some abilities have resolved, but before others.")
        ruling("2009-10-01", "The \"when Portcullis leaves the battlefield\" ability is set up as part of the ability that exiles the creature. It will trigger when Portcullis leaves the battlefield even if Portcullis has somehow lost its abilities at that time.")
        ruling("2004-10-04", "Creatures which are phasing in will not trigger this card's ability.")
        ruling("2004-10-04", "If the creature that triggered Portcullis is no longer on the battlefield when the ability resolves, then it fails to do anything.")
        ruling("2004-10-04", "You check the count of the number of creatures on the battlefield again during resolution. The creature will not be exiled if the count is 2 or less.")
    }
}
