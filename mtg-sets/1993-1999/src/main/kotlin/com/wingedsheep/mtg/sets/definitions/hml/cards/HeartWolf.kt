package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HeartWolf = card("Heart Wolf") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wolf"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "{T}: Target Dwarf creature gets +2/+0 and gains first strike until end of turn. When that " +
        "creature leaves the battlefield this turn, sacrifice this creature. Activate only during combat."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Tap
        val dwarf = target(TargetFilter.Creature.withSubtype(Subtype.DWARF))
        effect = Effects.ModifyStats(2, 0, dwarf) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, dwarf) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.leaves(),
                watchedTarget = dwarf,
                expiry = DelayedTriggerExpiry.EndOfTurn,
                effect = SacrificeSelfEffect
            )
        restrictions = listOf(ActivationRestriction.DuringPhase(Phase.COMBAT))
        description = "{T}: Target Dwarf creature gets +2/+0 and gains first strike until end of turn. " +
            "When that creature leaves the battlefield this turn, sacrifice this creature. Activate only during combat."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Margaret Organ-Kean"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0427dcd-26da-462b-b936-a382d3d8afce.jpg?1783947283"
    }
}
