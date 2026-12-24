package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MarshlandBloodcaster = card("Marshland Bloodcaster") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warlock"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "{1}{B}, {T}: Rather than pay the mana cost of the next spell you cast this turn, you may pay life " +
        "equal to that spell's mana value."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap)
        effect = Effects.GrantNextSpellAlternativeCost(
            Costs.additional.PayLifeEqualToManaValueOfSpell,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Jodie Muir"
        flavorText = "Blood magic is more artery than science."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/024ab7f9-1891-4c71-9fcf-cf124b1c6d10.jpg?1783927597"
        ruling("2021-04-16", "Marshland Bloodcaster's ability affects the next spell you cast after the ability has resolved. If you cast any spells in response to the ability, those spells are cast as normal.")
        ruling("2021-04-16", "If the next spell you cast has {X} in its mana cost, you must choose 0 as the value of X if you pay life rather than pay its mana cost.")
        ruling("2021-04-16", "Even after the ability resolves, you may choose to not pay life rather than pay mana cost of the next spell you cast that turn. However, if you do this, you won't have the opportunity to pay life for any other spells you cast that turn (unless you activate the ability again).")
        ruling("2021-04-16", "If you cast a spell for another cost \"rather than pay its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Draconic Intervention, those must be paid to cast the card.")
    }
}
