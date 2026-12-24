package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ThunderfootBaloth = card("Thunderfoot Baloth") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Lieutenant — As long as you control your commander, this creature gets +2/+2 and other creatures " +
        "you control get +2/+2 and have trample."

    keywords(Keyword.TRAMPLE)

    val lieutenant = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())

    // A composite shares one affected group across layers. The Baloth is outside the trample group.
    staticAbility {
        ability = ConditionalStaticAbility(
            condition = lieutenant,
            ability = ModifyStats(2, 2, GroupFilter.source()),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = lieutenant,
            ability = CompositeStaticAbility(
                listOf(
                    ModifyStats(2, 2, GroupFilter.OtherCreaturesYouControl),
                    GrantKeyword(Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl),
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Marco Nelor"
        flavorText = "If you hear it, it's too late."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9730de49-efa9-42ec-8531-43313fb58a44.jpg?1783938864"
        ruling("2014-11-07", "Lieutenant abilities apply only if your commander is on the battlefield and under your control.")
        ruling("2014-11-07", "If you lose control of your commander, lieutenant abilities of creatures you control will immediately stop applying. If this causes a creature's toughness to become less than or equal to the amount of damage marked on it, the creature will be destroyed.")
        ruling("2014-11-07", "If a triggered ability granted by a lieutenant ability triggers, and in response to that trigger you lose control of your commander (causing the lieutenant to lose that ability), that triggered ability will still resolve.")
        ruling("2014-11-07", "Lieutenant abilities refer only to whether you control your commander, not any other player's commander.")
        ruling("2014-11-07", "If you gain control of a creature with a lieutenant ability owned by another player, that ability will check to see if you control your commander and will apply if you do. It won't check whether its owner controls their commander.")
    }
}
