package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrcishSquatters = card("Orcish Squatters") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature attacks and isn't blocked, you may gain control of target land defending " +
        "player controls for as long as you control this creature. If you do, this creature assigns no " +
        "combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val land = target(TargetFilter(GameObjectFilter.Land.defendingPlayerControls()))
        effect = Effects.May(
            Effects.GainControl(land, Duration.WhileYouControlSource()) then
                Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3ee7bd5-612b-4916-a914-1294805b8f64.jpg?1783947485"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2008-10-01", "If you lose control of Orcish Squatters before its ability resolves, you won’t gain control of the targeted land at all.")
        ruling("2004-10-04", "The ability triggers on the declaration of blockers if no blockers are declared for it.")
    }
}
