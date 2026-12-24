package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val BronzeGuardian = card("Bronze Guardian") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Golem"
    toughness = 5
    oracleText = "Double strike\n" +
        "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {2}.)\n" +
        "Other artifacts you control have ward {2}.\n" +
        "Bronze Guardian's power is equal to the number of artifacts you control."

    keywords(Keyword.DOUBLE_STRIKE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    staticAbility {
        ability = GrantWard(WardCost.Mana("{2}"), GroupFilter(GameObjectFilter.Artifact.youControl(), excludeSelf = true))
    }

    dynamicPower(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cd5cc66-2ade-4142-9269-7d9905b029e5.jpg?1783927610"
        ruling("2021-04-16", "If a player casts a spell that targets multiple permanents their opponent controls with ward, each of those ward abilities will trigger. If that player doesn't pay for all of them, the spell will be countered.")
        ruling("2021-04-16", "Once a ward ability has triggered, it doesn't matter if the artifact loses ward (most likely because Bronze Guardian leaves the battlefield in response) before the ability resolves. The controller of the spell or ability will still have to pay {2} or the spell or ability will be countered.")
        ruling("2021-04-16", "The ability that defines Bronze Guardian's power applies in all zones, not only while it is on the battlefield.")
    }
}
