package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GainKeywordsOfCards
import com.wingedsheep.sdk.scripting.KeywordCardPool
import com.wingedsheep.sdk.scripting.KeywordFamily
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeathMaskDuplicant = card("Death-Mask Duplicant") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Shapeshifter"
    power = 5
    toughness = 5
    oracleText = "Imprint — {1}: Exile target creature card from your graveyard.\n" +
        "As long as a card exiled with this creature has flying, this creature has flying. The same is " +
        "true for fear, first strike, double strike, haste, landwalk, protection, and trample."

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.ExileLinkedToSource(t)
    }

    staticAbility {
        ability = GainKeywordsOfCards(
            keywords = listOf(
                Keyword.FLYING, Keyword.FEAR, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.HASTE, Keyword.TRAMPLE
            ),
            families = setOf(KeywordFamily.LANDWALK, KeywordFamily.PROTECTION),
            cards = KeywordCardPool.CARDS_EXILED_WITH_SOURCE
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01e8d67d-3b49-4158-b2bf-8dd0607de51f.jpg?1783944426"
        ruling("2004-12-01", "Death-Mask Duplicant has an activated imprint ability. This ability can be activated any number of times, so multiple creature cards can become imprinted on this creature.")
        ruling("2004-12-01", "Death-Mask Duplicant gains all landwalk and protection abilities of the imprinted creature cards. If Death-Mask Duplicant imprints a card with protection from red and a card with protection from creatures, it has protection from red and from creatures.")
    }
}
