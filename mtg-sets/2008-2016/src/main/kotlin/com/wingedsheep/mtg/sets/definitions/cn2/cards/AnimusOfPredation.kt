package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.dsl.DynamicAmounts

val AnimusOfPredation = card("Animus of Predation") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Avatar"
    power = 4
    toughness = 4
    oracleText = "Draft this card face up.\n" +
        "As you draft a card, you may remove it from the draft face up. (It isn't in your card pool.)\n" +
        "If you removed a creature card with flying from the draft with cards named Animus of Predation, this creature has flying. The same is true for first strike, double strike, deathtouch, haste, hexproof, indestructible, lifelink, menace, reach, and vigilance."

    draftAbility = DraftAbility.ANIMUS_OF_PREDATION

    listOf(
        Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH,
        Keyword.HASTE, Keyword.HEXPROOF, Keyword.INDESTRUCTIBLE, Keyword.LIFELINK,
        Keyword.MENACE, Keyword.REACH, Keyword.VIGILANCE
    ).forEach { earned ->
        staticAbility {
            condition = Conditions.CompareAmounts(
                DynamicAmounts.draftCount(DraftAbility.ANIMUS_OF_PREDATION, earned), ComparisonOperator.GTE, 1
            )
            ability = GrantKeyword(earned, GroupFilter.source())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Richard Wright"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5e8f955-4fa5-4d57-ac77-2a7be95ed4ad.jpg?1783937345"
        ruling("2016-08-23", "The last ability of Animus of Predation functions only if Animus of Predation is on the battlefield. For example, Animus of Predation is not a creature card with flying in your library or graveyard.")
        ruling("2016-08-23", "If a card you remove requires you to reveal it as you draft it, do so and follow any additional instructions it may have related to drafting it. However, if a card you remove instructs you to draft it face up, it has no effect while face up and can't be turned face down to use an ability.")
        ruling("2016-08-23", "Some cards allow you to exile other cards you've drafted that aren't in your deck before the game starts. Cards you removed from the draft with Animus of Predation can't be exiled this way because they aren't in your card pool.")
        ruling("2016-08-23", "You can remove from the draft any card you draft after Animus of Predation.")
        ruling("2020-01-24", "If one of those creature cards has one or more variants of the listed keywords (for example, hexproof from white), this creature gains those specific variants.")
    }
}
