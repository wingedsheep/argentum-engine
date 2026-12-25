package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Lifeline = card("Lifeline") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a creature dies, if another creature is on the battlefield, return the first card to the " +
        "battlefield under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        interveningIf = Conditions.AnyPlayerControls(GameObjectFilter.Creature.notTriggeringEntity())
        effect = Effects.Pipeline {
            val dead = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            run(Effects.CreateDelayedTrigger(
                step = Step.END, expiry = DelayedTriggerExpiry.Never, fireOnce = true,
                effect = Effects.PutOntoBattlefieldFromGraveyard(dead.asTarget), carry = listOf(dead)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "299"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40cee82f-36b2-48a9-930a-8e23cb2742fc.jpg?1783946304"
        ruling("2010-03-01", "If more than one creature is on the battlefield and all the creatures on the battlefield go to the graveyard at once, then none of them are returned at end of turn. This is because Lifeline’s ability has an intervening-if clause, which means that there must be at least one creature on the battlefield at the time the ability resolves.")
        ruling("2004-10-04", "It fails to bring the creature back if the creature is not still in the graveyard at the end of turn.")
        ruling("2004-10-04", "It works for all players and has errata to remove the “your graveyard” text.")
        ruling("2004-10-04", "The creature comes back even if Lifeline leaves the battlefield after triggering, but before it resolves.")
        ruling("2004-10-04", "If multiple creatures are coming back, they come back one at a time, not all at once. This is because Lifeline triggered once for each creature and set up a separate “at end of turn” effect for each.")
    }
}
