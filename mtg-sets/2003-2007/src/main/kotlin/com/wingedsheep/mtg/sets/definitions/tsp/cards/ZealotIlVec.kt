package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Zealot il-Vec — Time Spiral #47
 * {2}{W} · Creature — Human Rebel · 1/1 · Common
 *
 * Shadow
 * Whenever this creature attacks and isn't blocked, you may have it deal 1 damage to target
 * creature. If you do, prevent all combat damage this creature would deal this turn.
 *
 * "If you do" follows the choice, not the damage: the prevention applies even when the 1 damage
 * was itself prevented or replaced. Unlike Farrel's Zealot this is real prevention rather than
 * "assigns no combat damage", so it is a combat-only shield on this creature's own damage, which
 * leaves the ability's 1 (noncombat) damage alone.
 */
val ZealotIlVec = card("Zealot il-Vec") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 1
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever this creature attacks and isn't blocked, you may have it deal 1 damage to target creature. If you do, prevent all combat damage this creature would deal this turn."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.DealDamage(1, t) then
                Effects.PreventAllDamageDealtBy(EffectTarget.Self, scope = PreventionScope.CombatOnly),
            descriptionOverride = "You may have this creature deal 1 damage to target creature. If you do, prevent all combat damage this creature would deal this turn",
        )
        description = "Whenever this creature attacks and isn't blocked, you may have it deal 1 damage to target creature. If you do, prevent all combat damage this creature would deal this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a2a2740-68cb-48c9-9716-081d369075e0.jpg?1783943248"
        ruling("2013-04-15", "An ability that triggers when something \"attacks and isn't blocked\" triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2006-09-25", "When Zealot il-Vec attacks and isn't blocked, you must choose a target for its ability even if you don't use it.")
        ruling("2006-09-25", "If you choose to have Zealot il-Vec deal 1 damage to a creature and that damage is prevented or replaced, Zealot il-Vec's combat damage will still be prevented.")
    }
}
