package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Melee = card("Melee") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat on your turn before blockers are declared.\n" +
        "You choose which creatures block this combat and how those creatures block.\n" +
        "Whenever a creature attacks and isn't blocked this combat, untap it and remove it from combat."

    spell {
        castOnlyIf(Conditions.IsInStep(Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS))
        effect = Effects.ChooseBlockersThisCombat() then Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature).attacksAndIsntBlocked(),
            expiry = DelayedTriggerExpiry.EndOfCombat,
            effect = Effects.Untap(EffectTarget.TriggeringEntity) then
                Effects.RemoveFromCombat(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "200"
        artist = "Dameon Willich"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b13a064d-bff4-4a48-a158-1b61951b0ac3.jpg?1783947486"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it's before the beginning of that phase's Declare Blockers Step.")
        ruling("2013-04-15", "An ability that triggers when something \"attacks and isn't blocked\" triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
