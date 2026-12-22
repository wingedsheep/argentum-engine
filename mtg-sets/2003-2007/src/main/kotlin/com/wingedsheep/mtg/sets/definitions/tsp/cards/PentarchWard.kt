package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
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
 * Pentarch Ward
 * {2}{W}
 * Enchantment — Aura
 * Enchant creature
 * As this Aura enters, choose a color.
 * When this Aura enters, draw a card.
 * Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura.
 *
 * "This effect doesn't remove this Aura" is `spares = ProtectionSpares.SELF`, as on Flickering Ward:
 * only this Aura's own grant spares it, so a second source of protection from white still removes it.
 */
val PentarchWard = card("Pentarch Ward") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As this Aura enters, choose a color.\n" +
        "When this Aura enters, draw a card.\n" +
        "Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(
            filter = GroupFilter.attachedCreature(),
            spares = ProtectionSpares.SELF
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10c70894-dd4a-4cbb-b3c1-57135cc151a9.jpg?1783943251"
    }
}
