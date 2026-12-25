package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val FeastingHobbit = card("Feasting Hobbit") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Halfling Citizen"
    power = 2
    toughness = 2
    oracleText = "Devour Food 3 (As this creature enters, you may sacrifice any number of Foods. It enters with " +
        "three times that many +1/+1 counters on it.)\n" +
        "Creatures with power less than this creature's power can't block it."

    keywords(Keyword.DEVOUR)

    val food = GameObjectFilter.Permanent.withSubtype("Food")

    keywordAbility(KeywordAbility.Devour(3, food, "Food"))

    replacementEffect(EntersWithDevour(3, food, variant = "Food"))

    staticAbility {
        ability = CantBeBlockedByCreaturesWithLessPower()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Lorenzo Mastroianni"
        flavorText = "His name, of course, was Proudfoot."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17662301-7284-40d4-af51-45a496c0eac0.jpg?1783916026"
        ruling("2023-06-16", "The comparison of power is done only when blockers are declared. Decreasing the power of a creature blocking Feasting Hobbit or increasing the power of Feasting Hobbit after this point won't cause Feasting Hobbit to become unblocked.")
        ruling("2023-06-16", "Devour Food is a variant of the devour ability. It allows you to sacrifice Foods rather than creatures, but otherwise functions identically to devour.")
        ruling("2023-06-16", "If you cast this spell, you choose how many and which Foods to devour as part of the resolution of the spell. (It can't be countered at that point.)")
        ruling("2023-06-16", "You may choose not to sacrifice any Foods for the devour Food ability.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Maraleaf Rider's ability (an ability with \"Sacrifice a Food\" in its cost).")
    }
}
