package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LaccolithRig = card("Laccolith Rig") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature becomes blocked, you may have it deal damage equal to its power to " +
        "target creature. If you do, the first creature assigns no combat damage this turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.becomesBlocked()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.DealDamage(
                DynamicAmounts.powerOf(EffectTarget.TriggeringEntity),
                t,
                damageSource = EffectTarget.TriggeringEntity
            ) then Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.TriggeringEntity),
            descriptionOverride = "have the blocked creature deal damage equal to its power to the target and assign no combat damage this turn"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Massimiliano Frezzato"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fb92039-03fd-4aee-be74-96997be629d6.jpg?1783945822"
        ruling("2006-10-15", "Moving the enchantment after the ability triggers will not affect which creatures are affected.")
        ruling("2004-10-04", "If this is on an opponent’s creature, the controller of this card (not the creature’s controller) decides whether to use this card’s ability or not, and decides what the target will be.")
        ruling("2004-10-04", "The ability triggers even if a spell or ability makes it blocked, instead of being blocked by a creature.")
        ruling("2004-10-04", "If placed on a Laccolith creature, both this card’s ability and the Laccolith’s ability will trigger and have their effect.")
        ruling("2004-10-04", "The ability allows you to deal damage during the declare blockers step of combat, which is well before even first strike creatures deal damage.")
        ruling("2004-10-04", "The ability is optional. You can decide to allow it to deal combat damage as normal.")
        ruling("2004-10-04", "It can target any creature on the battlefield, not just one of the ones blocking it.")
    }
}
