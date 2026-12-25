package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ScreamerKiller = card("Screamer-Killer") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Tyranid"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Bio-Plasmic Scream — Whenever you cast a creature spell with mana value 5 or greater, this " +
        "creature deals 5 damage to any target."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.manaValueAtLeast(5))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(5, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "David Auden Nash"
        flavorText = "Its shriek is unintelligible, but armored bulkheads seem to understand the intent well enough."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/078b560f-9b86-401a-afff-21ddb1ebed61.jpg?1783920883"
    }
}
