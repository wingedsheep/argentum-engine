package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.CombatDeclaration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GeneralJarkeld = card("General Jarkeld") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 1
    toughness = 2
    oracleText = "{T}: Choose two target blocked attacking creatures. If each of those creatures could be blocked " +
        "by all creatures that the other is blocked by, each creature that's blocking exactly one of those " +
        "attacking creatures stops blocking it and is blocking the other attacking creature. Activate only " +
        "during the declare blockers step."

    activatedAbility {
        cost = Costs.Tap
        targets(TargetFilter.BlockedCreature.attacking(), count = 2)
        effect = Effects.SwapBlockingAssignments(CombatDeclaration.ATTACKERS)
        restrictions = listOf(ActivationRestriction.DuringStep(Step.DECLARE_BLOCKERS))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Richard Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a4f5a28-0bd2-4cc4-b67f-324e89193caa.jpg?1783947525"
        ruling("2004-10-04", "Does not undo any abilities which triggered due to the declaration of blockers. A creature which is switched away still has any triggered abilities resolve on it.")
        ruling("2004-10-04", "The new blocker does not trigger any abilities which trigger on creatures becoming blockers, because the creatures were already blockers and the simple change of who is blocking does not trigger such abilities.")
    }
}
