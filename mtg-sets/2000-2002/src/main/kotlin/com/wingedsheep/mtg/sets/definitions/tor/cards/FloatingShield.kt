package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.ProtectionSpares
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Floating Shield — Torment #5
 * {2}{W} · Enchantment — Aura
 *
 * Enchant creature
 * As this Aura enters, choose a color.
 * Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura.
 * Sacrifice this Aura: Target creature gains protection from the chosen color until end of turn.
 *
 * The sacrificed Aura's color is read from its last-known information (CR 608.2h), which is what
 * [Effects.ForEachChosenColor] does. With white chosen, the enchanted creature can't be the target
 * of the last ability: the target is chosen before the Aura is sacrificed (CR 602.2b, 702.16b).
 */
val FloatingShield = card("Floating Shield") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As this Aura enters, choose a color.\n" +
        "Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura.\n" +
        "Sacrifice this Aura: Target creature gains protection from the chosen color until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(
            filter = GroupFilter.attachedCreature(),
            spares = ProtectionSpares.SELF
        )
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.ForEachChosenColor(effect = Effects.GrantProtectionFromChosenColor(creature))
        description = "Sacrifice this Aura: Target creature gains protection from the chosen color until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Keith Garletts"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dbda39b-a998-4ad9-95df-72ed9556c390.jpg?1783945169"
    }
}
