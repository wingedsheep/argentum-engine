package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Phyrexian Juggernaut
 * {6}
 * Artifact Creature — Phyrexian Juggernaut
 * 5/5
 * Infect
 * This creature attacks each combat if able.
 */
val PhyrexianJuggernaut = card("Phyrexian Juggernaut") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Juggernaut"
    power = 5
    toughness = 5
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "This creature attacks each combat if able."

    keywords(Keyword.INFECT)

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Kev Walker"
        flavorText = "Where nature impedes, Phyrexians overcome."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9f6ed6c-8095-4a81-b428-36b2916eec88.jpg?1783941366"
    }
}
