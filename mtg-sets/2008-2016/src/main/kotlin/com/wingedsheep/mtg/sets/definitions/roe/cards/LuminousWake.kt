package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Luminous Wake — Rise of the Eldrazi #35
 * {2}{W} · Enchantment — Aura
 *
 * Enchant creature
 * Whenever enchanted creature attacks or blocks, you gain 4 life.
 *
 * The trigger stays on the Aura (ATTACHED binding, the Imprison idiom) rather than being granted to
 * the creature: "you" is the Aura's controller, who gains the life even when the Aura enchants an
 * opponent's creature.
 */
val LuminousWake = card("Luminous Wake") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nWhenever enchanted creature attacks or blocks, you gain 4 life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.GainLife(4)
        description = "Whenever enchanted creature attacks or blocks, you gain 4 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Mike Bierek"
        flavorText = "\"If destiny's champions have arisen to fight the Ancient Ones, then let me, too, do my part.\"\n—Ravuel of Graypelt"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f8d5a36-cc29-47fc-bdf7-b753f3bc5197.jpg?1783942005"
        ruling(
            "2010-06-15",
            "When the enchanted creature blocks, Luminous Wake's ability triggers just once, even if that creature somehow blocked multiple attacking creatures."
        )
        ruling(
            "2010-06-15",
            "The controller of Luminous Wake (who is not necessarily the controller of the enchanted creature) controls the triggered ability and gains life when it resolves. In other words, if you enchant your opponent's creature with Luminous Wake, you — not your opponent — gain life whenever that creature attacks or blocks."
        )
    }
}
