package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoffinQueen = card("Coffin Queen") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    power = 1
    toughness = 1
    oracleText = "You may choose not to untap this creature during your untap step.\n" +
        "{2}{B}, {T}: Put target creature card from a graveyard onto the battlefield under your control. " +
        "When this creature becomes untapped or you lose control of this creature, exile that creature."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Pipeline {
            val card = storeEntity(t)
            val returned = moveTracked(card, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.CreateDelayedTrigger(
                trigger = Triggers.or(
                    Triggers.self.becomesUntapped(),
                    Triggers.self.controlChanges(ControlChangeDirection.LOST),
                    Triggers.self.leaves()
                ),
                watchedTarget = EffectTarget.Self,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                carry = listOf(returned),
                effect = Effects.Exile(returned.asTarget)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edf8af70-c26d-4b78-aad6-bd51b5afc590.jpg?1783946644"
        ruling("2014-02-01", "If Coffin Queen leaves the battlefield before its ability resolves, the delayed trigger condition can never be fulfilled, so the creature will not be exiled. If Coffin Queen is untapped when its ability resolves, the creature will not be exiled until the next time Coffin Queen becomes untapped.")
        ruling("2004-10-04", "If the creature put onto the battlefield leaves the battlefield, the tracking effect ends and the creature will no longer be exiled if something happens to the Coffin Queen.")
        ruling("2004-10-04", "If the creature put onto the battlefield phases out, the tracking effect continues when it phases back in if the Coffin Queen is still on the battlefield. If the Queen left the battlefield while the creature was phased out, the creature phases in as normal.")
    }
}
