package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val TheMuckslingerGang = card("The Muckslinger Gang") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Goblin Lizard Beast"
    power = 3
    toughness = 3
    oracleText = "Each other creature you control gets +3/+3 as long as it's not attacking or blocking.\n" +
        "Creature spells you control and creature cards you own in any zone other than the battlefield or " +
        "the stack get +3/+3."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 3, toughnessBonus = 3,
            filter = GroupFilter(
                GameObjectFilter.Creature.youControl()
                    .withStatePredicate(StatePredicate.Not(StatePredicate.IsAttacking))
                    .withStatePredicate(StatePredicate.Not(StatePredicate.IsBlocking)),
                excludeSelf = true
            ),
            includeControlledSpells = true,
            includeOwnedCardsOutsideBattlefield = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Andrew Mar"
        flavorText = "Niv-Mizzet enthusiastically rejected their bid to become an eleventh guild."
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99e4f6ac-c998-4ab3-a554-0503b16e936e.jpg?1792741720"
    }
}
