package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Numbing Dose
 * {3}{U}{U}
 * Enchantment — Aura
 * Enchant artifact or creature
 * Enchanted permanent doesn't untap during its controller's untap step.
 * At the beginning of the upkeep of enchanted permanent's controller, that player loses 1 life.
 */
val NumbingDose = card("Numbing Dose") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or creature\n" +
        "Enchanted permanent doesn't untap during its controller's untap step.\n" +
        "At the beginning of the upkeep of enchanted permanent's controller, that player loses 1 life."

    auraTarget = TargetObject(filter = TargetFilter.CreatureOrArtifact)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Brad Rigney"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f28a0f4-43e1-46df-8b6a-d588c5cceb88.jpg?1783941319"
    }
}
