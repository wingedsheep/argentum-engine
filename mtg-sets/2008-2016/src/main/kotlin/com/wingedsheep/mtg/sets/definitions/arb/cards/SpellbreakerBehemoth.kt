package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantBeCountered

/**
 * Spellbreaker Behemoth
 * {1}{R}{G}{G}
 * Creature — Beast
 * 5/5
 * This spell can't be countered.
 * Creature spells you control with power 5 or greater can't be countered.
 */
val SpellbreakerBehemoth = card("Spellbreaker Behemoth") {
    manaCost = "{1}{R}{G}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "This spell can't be countered.\nCreature spells you control with power 5 or greater can't be countered."

    cantBeCountered = true

    staticAbility {
        ability = GrantCantBeCountered(
            filter = GameObjectFilter.Creature.youControl().powerAtLeast(5)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Jason Chan"
        flavorText = "\"Some think its immunity to countermagic evolved because of the constant mage attacks on Naya. I think it just ate a bunch of wizards.\"\n—Broka, drumhunter"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a197e3f2-e69f-4716-9979-a304a87506c3.jpg?1783942428"
        ruling("2009-05-01", "Any spells or abilities that would counter Spellbreaker Behemoth or (once it's on the battlefield) a creature spell you control with power 5 or greater can still be cast or activated and will still resolve. They just won't counter that spell. Any other effects they have will happen as normal.")
        ruling("2009-05-01", "Effects that affect a creature's power (such as the one from Glorious Anthem, for example) apply only to creatures on the battlefield, not to creature spells on the stack.")
        ruling("2009-05-01", "If a creature card has \"*\" in its power, the ability that defines \"*\" works in all zones, including the stack.")
    }
}
