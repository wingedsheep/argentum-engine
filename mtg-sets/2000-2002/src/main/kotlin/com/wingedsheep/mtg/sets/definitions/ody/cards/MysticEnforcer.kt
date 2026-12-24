package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Mystic Enforcer — Odyssey #290
 * {2}{G}{W} · Creature — Human Nomad Mystic · 3/3
 *
 * Protection from black
 * Threshold — As long as there are seven or more cards in your graveyard, this creature gets +3/+3 and
 * has flying.
 */
val MysticEnforcer = card("Mystic Enforcer") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Human Nomad Mystic"
    power = 3
    toughness = 3
    oracleText = "Protection from black\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets " +
        "+3/+3 and has flying."

    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 3, toughnessBonus = 3, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "290"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb68983d-fd8c-4844-8ceb-afd3cae7e4df.jpg?1783945206"
        ruling(
            "2022-12-08",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, " +
                "nonlethal damage dealt to Mystic Enforcer may become lethal if the number of cards in your " +
                "graveyard falls below seven."
        )
    }
}
