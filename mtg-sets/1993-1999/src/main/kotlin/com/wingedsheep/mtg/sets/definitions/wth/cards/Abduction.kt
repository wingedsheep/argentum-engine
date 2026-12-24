package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Abduction = card("Abduction") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, untap enchanted creature.\n" +
        "You control enchanted creature.\n" +
        "When enchanted creature dies, return that card to the battlefield under its owner's control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Untap(EffectTarget.EnchantedCreature)
        description = "When this Aura enters, untap enchanted creature."
    }
    staticAbility { ability = ControlEnchantedPermanent }
    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity)
        description = "When enchanted creature dies, return that card to the battlefield under its owner's control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac81264d-0e03-44ac-8ff5-049b9aaebcca.jpg?1783946745"
        ruling("2009-10-01", "Abduction may be cast targeting an untapped creature.")
    }
}
