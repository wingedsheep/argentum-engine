package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfTheForsaken = card("Curse of the Forsaken") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a creature attacks enchanted player, its controller gains 1 life."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingEnchantedPlayer()).attacks()
        effect = Effects.GainLife(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "William Wu"
        flavorText = "\"Purge the damned, for they have no place among the righteous!\"\n—Seeta of Thraben"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f0ff150-e9cc-4e20-96e4-6d6bce8d83c3.jpg?1783939692"
        ruling("2013-10-17", "A Curse spell targets the player it will enchant like any other Aura spell, and a Curse stays on the battlefield like any other Aura. If the enchanted player gains protection from the Curse’s color (or any other characteristic the Curse has), the Curse will be put into its owner’s graveyard.")
        ruling("2013-10-17", "The ability won’t trigger when a creature attacks a planeswalker controlled by the enchanted player.")
        ruling("2013-10-17", "Curse is an enchantment type, not a creature type (or any other kind of subtype).")
        ruling("2013-10-17", "The Curse subtype has no inherent rules meaning, but two cards in the Innistrad set (Bitterheart Witch and Witchbane Orb) refer to Curses.")
        ruling("2013-10-17", "Each of the Curses can be attached to any player, including the player who cast the Curse.")
    }
}
