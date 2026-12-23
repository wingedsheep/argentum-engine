package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val AutumnWillow = card("Autumn Willow") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Avatar"
    power = 4
    toughness = 4
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "{G}: Until end of turn, Autumn Willow can be the target of spells and abilities controlled by " +
        "target player as though it didn't have shroud."

    keywords(Keyword.SHROUD)

    activatedAbility {
        cost = Costs.Mana("{G}")
        val player = target(Targets.Player)
        effect = Effects.GrantStaticAbility(
            SuppressTargetingKeywordForGroup(
                filter = GroupFilter(GameObjectFilter.Permanent.withStatePredicate(StatePredicate.IsSource)),
                keyword = Keyword.SHROUD
            ),
            player
        )
        description = "{G}: Until end of turn, Autumn Willow can be the target of spells and abilities " +
            "controlled by target player as though it didn't have shroud."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Margaret Organ-Kean"
        flavorText = "\"We must shake her limbs and rattle her brains.\"\n—Grandmother Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cea60340-bbdb-48e2-94a6-5ac1197e978a.jpg?1783947281"
        ruling("2004-10-04", "This spell can be countered. Shroud does not work until it enters.")
    }
}
