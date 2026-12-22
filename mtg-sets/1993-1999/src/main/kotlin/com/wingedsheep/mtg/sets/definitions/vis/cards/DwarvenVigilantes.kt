package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenVigilantes = card("Dwarven Vigilantes") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may have it deal damage equal to its power " +
        "to target creature. If you do, this creature assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val creature = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.DealDamage(DynamicAmounts.sourcePower(), creature) then
                Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn),
            descriptionOverride = "have this creature deal damage equal to its power to that creature. " +
                "If you do, it assigns no combat damage this turn"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Pete Venters"
        flavorText = "Some dwarves can only be pushed so far."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/077d33bb-41bf-440d-939b-67ab5aacb092.jpg?1783946990"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
