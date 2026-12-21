package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spell Burst — Time Spiral #79 (canonical printing)
 * {X}{U} · Instant
 *
 * Buyback {3}
 * Counter target spell with mana value X.
 *
 * X is announced as the spell is cast, before targets are chosen, so the target restriction reads
 * the announced X (`manaValueEqualsX()`, as on Spell Blast / Repeal). The buyback {3} is an
 * additional cost on top of {X}{U} and never feeds X.
 */
val SpellBurst = card("Spell Burst") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Counter target spell with mana value X."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        target(TargetFilter.SpellOnStack.manaValueEqualsX())
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Terese Nielsen"
        flavorText = "The brutish mage's version of thinking."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f95c8015-fd7d-4329-ab23-aec37a824083.jpg?1783943240"
        ruling(
            "2021-03-19",
            "For spells with {X} in their mana costs, use the value chosen for X to determine the spell's mana value."
        )
    }
}
