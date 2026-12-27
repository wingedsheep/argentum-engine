package com.wingedsheep.mtg.sets.definitions.scg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Twisted Abomination
 * {5}{B}
 * Creature — Zombie Mutant
 * 5/3
 * {B}: Regenerate Twisted Abomination.
 * Swampcycling {2} ({2}, Discard this card: Search your library for a Swamp card,
 * reveal it, put it into your hand, then shuffle.)
 */
val TwistedAbomination = card("Twisted Abomination") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Mutant"
    power = 5
    toughness = 3
    oracleText = "{B}: Regenerate this creature. (The next time this creature would be destroyed this turn, instead tap it, remove it from combat, and heal all damage on it.)\n" +
        "Swampcycling {2} ({2}, Discard this card: Search your library for a Swamp card, reveal it, put it into your hand, then shuffle.)"

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.typecycling("Swamp", ManaCost.parse("{2}")))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Daren Bader"
        flavorText = "It oozes through the swamps of Otaria, absorbing and discarding body parts."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/446e672f-87aa-4308-98bb-d00548c5bcef.jpg?1562528106"
    }
}
