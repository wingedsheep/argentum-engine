package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

/**
 * Wort, the Raidmother
 * {4}{R/G}{R/G}
 * Legendary Creature — Goblin Shaman
 * 3/3
 *
 * When Wort enters, create two 1/1 red and green Goblin Warrior creature tokens.
 * Each red or green instant or sorcery spell you cast has conspire. (As you cast the spell, you
 * may tap two untapped creatures you control that share a color with it. When you do, copy it
 * and you may choose new targets for the copy.)
 *
 * The conspire grant is the Raiding Schemes shape ([GrantKeywordToOwnSpells]), narrowed to
 * instants and sorceries that are red or green (checked against the spell's actual colours).
 */
val WortTheRaidmother = card("Wort, the Raidmother") {
    manaCost = "{4}{R/G}{R/G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Goblin Shaman"
    oracleText = "When Wort enters, create two 1/1 red and green Goblin Warrior creature tokens.\n" +
        "Each red or green instant or sorcery spell you cast has conspire. (As you cast the spell, " +
        "you may tap two untapped creatures you control that share a color with it. When you do, " +
        "copy it and you may choose new targets for the copy.)"
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED, Color.GREEN),
            creatureTypes = setOf("Goblin", "Warrior"),
            count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/e/3/e36334f1-afe3-497c-82d9-aaf149934b54.jpg?1783942698"
        )
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.CONSPIRE,
            spellFilter = GameObjectFilter.InstantOrSorcery.withAnyColor(Color.RED, Color.GREEN)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/535189ec-572f-44ed-9741-09b9f575fc40.jpg?1783942718"
    }
}
