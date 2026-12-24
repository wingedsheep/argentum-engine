package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GeneralThunderboltRoss = card("General Thunderbolt Ross") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "First strike\n" +
        "Battalion — Whenever General Thunderbolt Ross and at least two other creatures attack, attacking " +
        "creatures get +1/+0 until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(3)))
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter(GameObjectFilter.Creature.attacking()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "595"
        artist = "Diego Gisbert"
        flavorText = "\"Those costumed clowns had their chance. Now it's our turn.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f352743-383c-4806-8cbd-d2bea6057283.jpg?1783903084"
    }
}
