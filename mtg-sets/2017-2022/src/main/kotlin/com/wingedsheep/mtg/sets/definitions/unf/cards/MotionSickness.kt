package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MotionSickness = card("Motion Sickness") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, tap enchanted creature.\n" +
        "Enchanted creature doesn't untap during its controller's untap step.\n" +
        "Whenever you visit an Attraction, you may attach this Aura to target tapped creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Tap(EffectTarget.EnchantedCreature)
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    triggeredAbility {
        trigger = Triggers.you.visitsAttraction()
        val creature = target(TargetFilter.Creature.tapped())
        effect = Effects.May(Effects.AttachEquipment(creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Raluca Marinescu"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c1d2b1d-d264-4a8e-9c33-c35f5d1e80bc.jpg?1783920593"
        ruling("2022-10-07", "If the target creature has become untapped as the last ability tries to resolve, Motion Sickness stays attached to the creature it's already on.")
        ruling("2022-10-07", "Taking a break and looking at the horizon is said to help those suffering with motion sickness. It won't remove the enchantment, but it can't really hurt either.")
    }
}
