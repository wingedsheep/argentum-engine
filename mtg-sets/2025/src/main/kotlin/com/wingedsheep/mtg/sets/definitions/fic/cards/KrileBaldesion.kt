package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KrileBaldesion = card("Krile Baldesion") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Dwarf Wizard"
    power = 2
    toughness = 1
    oracleText = "Lifelink\n" +
        "Trace Aether — Whenever you cast a noncreature spell, you may return target creature card with " +
        "mana value equal to that spell's mana value from your graveyard to your hand. Do this only once " +
        "each turn."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effectOncePerTurn = true
        val t = target(TargetFilter((GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.triggeringSpellManaValue())).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.May(Effects.ReturnToHandFromGraveyard(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Jason Kiantoro"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/125dd19b-98a0-49d9-a870-63214255e12a.jpg?1783906345"
        ruling("2025-06-06", "Krile Baldesion's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2025-06-06", "For spells on the stack with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
        ruling("2025-06-06", "If a card in your graveyard has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
