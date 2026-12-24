package com.wingedsheep.mtg.sets.definitions.nac.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantEmergeToOwnSpells

val XekethRevenistFaithful = card("Xeketh, Revenist Faithful") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Squid Warlock"
    power = 3
    toughness = 3
    oracleText = "Each sea monster spell you cast has emerge. The emerge cost is equal to its mana cost. (You may " +
        "cast a Kraken, Leviathan, Octopus, Serpent, or Whale spell by sacrificing a creature and paying " +
        "the emerge cost reduced by that creature's mana value.)\n" +
        "Whenever a creature you control enters, if it emerged, draw two cards, then discard a card."

    staticAbility {
        ability = GrantEmergeToOwnSpells(GameObjectFilter.Any.withAnyOfSubtypes(Subtype.SEA_MONSTER_TYPES))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        interveningIf = Conditions.TriggeringEntityEmerged
        effect = Effects.DrawCards(2) then Effects.Discard(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7edeeae9-26d8-4e9f-8647-93a8f8cfd265.jpg?1796855851"
    }
}
