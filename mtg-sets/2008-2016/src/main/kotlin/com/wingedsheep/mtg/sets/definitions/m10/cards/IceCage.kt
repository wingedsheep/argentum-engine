package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Ice Cage — Magic 2010 #56 (canonical printing; M11 and M12 contribute `Printing` rows)
 * {1}{U} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature can't attack or block, and its activated abilities can't be activated.
 * When enchanted creature becomes the target of a spell or ability, destroy this Aura.
 *
 * Arrest's three-static lock plus Illusionary Armor's `attachedToBySource()` becomes-target
 * trigger, destroying (not sacrificing) the Aura.
 */
val IceCage = card("Ice Cage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block, and its activated abilities can't be activated.\n" +
        "When enchanted creature becomes the target of a spell or ability, destroy this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attachedToBySource()).becomesTarget()
        effect = Effects.Destroy(EffectTarget.Self)
        description = "When enchanted creature becomes the target of a spell or ability, destroy this Aura."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d18c4d7-c779-473b-9b41-f22b439bb501.jpg?1783942392"
        ruling(
            "2016-06-08",
            "Activated abilities contain a colon. They're generally written " +
                "\"[Cost]: [Effect].\" Some keywords are activated abilities and will have " +
                "colons in their reminder text."
        )
        ruling(
            "2009-10-01",
            "If the enchanted creature becomes the target of a spell or ability, Ice Cage's ability " +
                "triggers and is put on the stack on top of that spell or ability. Ice Cage's ability " +
                "will resolve (causing Ice Cage to be destroyed) first."
        )
    }
}
