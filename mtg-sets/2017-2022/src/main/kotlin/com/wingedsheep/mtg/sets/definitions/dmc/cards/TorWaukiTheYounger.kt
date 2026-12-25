package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.NoncombatDamageBonus

val TorWaukiTheYounger = card("Tor Wauki the Younger") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Archer"
    power = 3
    toughness = 3
    oracleText = "Reach, lifelink\n" +
        "If another source you control would deal noncombat damage to a permanent or player, it deals that " +
        "much damage plus 1 to that permanent or player instead.\n" +
        "Whenever you cast an instant or sorcery spell, Tor Wauki deals 2 damage to any target."

    keywords(Keyword.REACH, Keyword.LIFELINK)

    staticAbility {
        ability = NoncombatDamageBonus(1, excludeSelf = true, opponentsOnly = false)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adea296b-b320-4588-9d6e-cbb5db7c39e3.jpg?1783921459"
        ruling("2022-09-09", "Tor Wauki the Younger's triggered ability resolves before the spell that caused it to trigger. The ability will resolve even if that spell is countered.")
    }
}
