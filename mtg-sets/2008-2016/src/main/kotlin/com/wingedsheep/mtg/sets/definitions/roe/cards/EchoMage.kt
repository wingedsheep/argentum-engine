package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.DynamicAmounts

/**
 * Echo Mage
 * {1}{U}{U}
 * Creature — Human Wizard
 * 2/3
 *
 * Level up {1}{U} ({1}{U}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-3 — 2/4, "{U}{U}, {T}: Copy target instant or sorcery spell. You may choose new targets for the copy."
 * LEVEL 4+ — 2/5, "{U}{U}, {T}: Copy target instant or sorcery spell twice. You may choose new targets for the copies."
 */
val EchoMage = card("Echo Mage") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    oracleText = "Level up {1}{U} ({1}{U}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-3\n2/4\n{U}{U}, {T}: Copy target instant or sorcery spell. You may choose new targets for the copy.\n" +
        "LEVEL 4+\n2/5\n{U}{U}, {T}: Copy target instant or sorcery spell twice. You may choose new targets for the copies."
    power = 2
    toughness = 3

    levelUp("{1}{U}")
    levelStriation(2, 3, power = 2, toughness = 4) {
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Tap)
            val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
            effect = Effects.CopyTargetSpell(spell)
        }
    }
    levelStriation(4, power = 2, toughness = 5) {
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Tap)
            val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
            effect = Effects.CopyTargetSpell(spell, copies = DynamicAmounts.fixed(2))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abb327b4-01b0-468c-9916-129c7c64341d.jpg?1783941997"
        ruling("2010-06-15", "Echo Mage's last two activated abilities can target (and copy) any instant or sorcery spell, not just one with targets. It doesn't matter who controls it.")
        ruling("2010-06-15", "If you activate Echo Mage's last ability to copy a spell twice, you may choose new targets for each copy independently. They don't have to have the same targets as one another.")
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
