package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfPredation = card("Curse of Predation") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a creature attacks enchanted player, put a +1/+1 counter on it."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingEnchantedPlayer()).attacks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Jack Wang"
        flavorText = "\"Hunters feed on the fear of their prey.\"\n—Garruk Wildspeaker"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d28f824e-8cd4-4915-a46f-6e3c646c6378.jpg?1783939662"
        ruling("2013-10-17", "Curse is an enchantment type, not a creature type (or any other kind of subtype).")
        ruling("2013-10-17", "The ability won’t trigger when a creature attacks a planeswalker controlled by the enchanted player.")
        ruling("2013-10-17", "Each of the Curses can be attached to any player, including the player who cast the Curse.")
        ruling("2013-10-17", "A Curse spell targets the player it will enchant like any other Aura spell, and a Curse stays on the battlefield like any other Aura. If the enchanted player gains protection from the Curse’s color (or any other characteristic the Curse has), the Curse will be put into its owner’s graveyard.")
        ruling("2013-10-17", "The Curse subtype has no inherent rules meaning, but two cards in the Innistrad set (Bitterheart Witch and Witchbane Orb) refer to Curses.")
    }
}
