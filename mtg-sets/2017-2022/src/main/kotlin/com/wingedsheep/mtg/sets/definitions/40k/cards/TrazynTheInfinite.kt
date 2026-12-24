package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards

val TrazynTheInfinite = card("Trazyn the Infinite") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Necron"
    power = 4
    toughness = 6
    oracleText = "Deathtouch\n" +
        "Prismatic Gallery — As long as Trazyn is on the battlefield, it has all activated abilities of " +
        "all artifact cards in your graveyard."

    keywords(Keyword.DEATHTOUCH)

    staticAbility {
        ability = HasAllActivatedAbilitiesOfCards(
            donors = DonorCards.YOUR_GRAVEYARD,
            cardFilter = GameObjectFilter.Artifact
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Michał Miłkowski"
        flavorText = "The Archaeovist of the Solemnace Galleries will not rest until every treasure in the galaxy is safely within his clutches."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ae95cfb-1c3e-43cc-acfa-68f25b0f6e52.jpg?1783920903"
        ruling("2022-10-07", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keywords are activated abilities; they have colons in their reminder text.")
        ruling("2022-10-07", "Trazyn the Infinite gains only activated abilities. It doesn't gain keyword abilities (unless those keyword abilities are activated), triggered abilities, or static abilities.")
        ruling("2022-10-07", "If an activated ability of a card in a graveyard references the card it's printed on by name, treat Trazyn the Infinite's version of that ability as though it referenced Trazyn the Infinite by name instead.")
    }
}
