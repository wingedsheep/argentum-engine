package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Grappling Hook — Zendikar #203
 * {4} · Artifact — Equipment
 *
 * Equipped creature has double strike.
 * Whenever equipped creature attacks, you may have target creature block it this turn if able.
 * Equip {4}
 *
 * The target is chosen when the trigger goes on the stack; the "you may" is decided on resolution
 * ([Effects.May]), per the 2009-10-01 ruling. "It" is the creature that attacked —
 * [EffectTarget.TriggeringEntity] — so moving or losing the Hook in response doesn't change which
 * creature must be blocked (second ruling). [Effects.ForceBlock] lays the requirement down until end
 * of turn and the block validator ignores it when the creature can't legally block (tapped, flying
 * attacker, not the defending player's), matching the remaining rulings.
 */
val GrapplingHook = card("Grappling Hook") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has double strike.\n" +
        "Whenever equipped creature attacks, you may have target creature block it this turn if able.\n" +
        "Equip {4}"

    staticAbility { ability = GrantKeyword(Keyword.DOUBLE_STRIKE, Filters.EquippedCreature) }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        val blocker = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.ForceBlock(blocker, attacker = EffectTarget.TriggeringEntity),
            prompt = "Have the targeted creature block the equipped creature this turn if able?",
        )
        description = "Whenever equipped creature attacks, you may have target creature block it this turn if able."
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "203"
        artist = "Philip Straub"
        flavorText = "Part tool, part weapon, part of the kor."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54c29a90-639b-479d-b822-d5fb54b1d690.jpg?1783942126"
        ruling("2009-10-01", "If you control the triggered ability, you decide whether to have the targeted creature block the attacking creature at the time the ability resolves, not at the time blockers are declared.")
        ruling("2009-10-01", "If you choose to have the targeted creature block, the creature it must block is the one that was equipped by Grappling Hook at the time the ability triggered. It doesn’t matter if Grappling Hook leaves the battlefield or somehow becomes attached to another creature.")
        ruling("2009-10-01", "If you choose to have the targeted creature block the creature that was equipped with Grappling Hook, but it isn’t able to do so as blockers are declared (for example, because the attacking creature has flying and the targeted creature doesn’t), the requirement to block does nothing. The targeted creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2009-10-01", "Tapped creatures, creatures that can’t block as the result of an effect, creatures with unpaid costs to block (such as those from War Cadence), and creatures that aren’t controlled by the defending player are exempt from effects that would require them to block. Such creatures can be targeted by the ability, but the requirement to block does nothing.")
    }
}
