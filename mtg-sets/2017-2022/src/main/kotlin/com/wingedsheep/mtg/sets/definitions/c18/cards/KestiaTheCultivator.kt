package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats

val KestiaTheCultivator = card("Kestia, the Cultivator") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Enchantment Creature — Nymph"
    power = 4
    toughness = 4
    oracleText = "Bestow {3}{G}{W}{U} (If you cast this card for its bestow cost, it's an Aura spell with enchant " +
        "creature. It becomes a creature again if it's not attached.)\n" +
        "Enchanted creature gets +4/+4.\n" +
        "Whenever an enchanted creature or enchantment creature you control attacks, draw a card."

    keywordAbility(KeywordAbility.bestow("{3}{G}{W}{U}"))

    staticAbility {
        ability = ModifyStats(4, 4, Filters.EnchantedCreature)
    }

    triggeredAbility {
        trigger = Triggers.a(
            (GameObjectFilter.Creature.enchanted() or (GameObjectFilter.Creature and GameObjectFilter.Enchantment)).youControl(),
        ).attacks()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Zezhou Chen"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d49d5e5-fca7-47ec-89f0-282641413245.jpg?1783934328"
        ruling("2018-07-13", "If a permanent with bestow enters the battlefield by any method other than being cast, it will be an enchantment creature. You can't choose to pay the bestow cost and have it become an Aura.")
        ruling("2018-07-13", "If multiple enchanted or enchantment creatures you control attack, you draw that many cards.")
        ruling("2018-07-13", "A spell with bestow is either a creature spell or an Aura spell. It's never both. Similarly, a permanent with bestow is either a creature or an Aura, but not both.")
        ruling("2018-07-13", "Unlike other Aura spells, an Aura spell with bestow still resolves if its target is illegal. Instead of entering the battlefield as an Aura, the effect making it an Aura spell ends, it loses enchant creature, and it resolves and enters the battlefield as an enchantment creature.")
        ruling("2018-07-13", "The phrase \"you control\" applies to both \"enchanted creature\" and \"enchantment creature.\" That is, Kestia's ability triggers when an enchanted creature you control attacks, not any player's enchanted creature.")
        ruling("2018-07-13", "Bestow is an alternative cost to cast the spell with bestow. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\"")
        ruling("2018-07-13", "Unlike other Auras, an Aura with bestow isn't put into its owner's graveyard if the enchanted creature leaves the battlefield or becomes an illegal creature for the Aura to enchant. Rather, the effect making it an Aura ends, it loses enchant creature, and it remains on the battlefield as an enchantment creature. It can attack (and its abilities can be activated, if it has any) on the turn it becomes unattached if it's been under your control continuously, even as an Aura, since your most recent turn began.")
        ruling("2018-07-13", "If an enchanted enchantment creature attacks, you draw only one card for it.")
        ruling("2018-07-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a bestow cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2018-07-13", "Auras attached to a creature don't become tapped when the creature becomes tapped. Except in some rare cases, an Aura with bestow remains untapped when it becomes unattached and becomes a creature.")
    }
}
