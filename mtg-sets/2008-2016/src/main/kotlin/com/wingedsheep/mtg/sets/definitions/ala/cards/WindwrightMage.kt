package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Windwright Mage
 * {W}{U}{B}
 * Artifact Creature — Human Wizard
 * 2/2
 * Lifelink
 * This creature has flying as long as an artifact card is in your graveyard.
 */
val WindwrightMage = card("Windwright Mage") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)\n" +
        "This creature has flying as long as an artifact card is in your graveyard."

    keywords(Keyword.LIFELINK)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING, GroupFilter.source()),
            condition = Conditions.GraveyardContains(GameObjectFilter.Artifact)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "208"
        artist = "Chippy"
        flavorText = "She knows the names and secrets of each of Esper's twenty-three winds."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aba0e7d-9146-402f-898e-16a0ff08d368.jpg?1783942536"
    }
}
