package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val Caprichrome = card("Caprichrome") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Goat"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Vigilance\n" +
        "Devour artifact 1 (As this creature enters, you may sacrifice any number of artifacts. It enters with that many +1/+1 counters on it.)"

    keywords(Keyword.FLASH, Keyword.VIGILANCE)

    keywordAbility(KeywordAbility.Devour(1, sacrificeFilter = GameObjectFilter.Artifact, variant = "artifact"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Drew Tucker"
        flavorText = "It is what it eats."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8c71a1f-191b-45f6-bb34-fba3e981a711.jpg?1783926895"
        ruling("2021-06-18", "You may choose not to sacrifice any artifacts for the devour artifact ability.")
        ruling("2021-06-18", "If you cast this as a spell, you choose how many and which artifacts to devour as part of the resolution of the spell. (It can't be countered at this point.) The same is true of a spell or ability that lets you put a creature with devour artifact onto the battlefield.")
        ruling("2021-06-18", "Devour artifact is a variant of the devour ability. It allows you to sacrifice artifacts rather than creatures, but otherwise functions identically to devour.")
        ruling("2021-06-18", "All artifacts devoured this way are sacrificed at the same time.")
        ruling("2021-06-18", "You may sacrifice only artifacts that are already on the battlefield. If multiple creatures with devour abilities are entering the battlefield under your control at the same time, they can't devour the same objects. They can't devour each other, themselves, or any other objects entering the battlefield at the same time.")
    }
}
