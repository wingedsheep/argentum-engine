package com.wingedsheep.mtg.sets.definitions.ydft.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.startYourEngines
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TsaganRaiderWarlord = card("Tsagan, Raider Warlord") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Dinosaur Berserker"
    power = 1
    toughness = 4
    oracleText = "Double strike\n" +
        "Start your engines! (If you have no speed, it starts at 1. It increases once on each of your " +
        "turns when an opponent loses life. Max speed is 4.)\n" +
        "Whenever Tsagan attacks, creatures you control get +1/+0 until end of turn for each creature you " +
        "control with first strike or double strike.\n" +
        "Max speed — Tsagan has deathtouch and other creatures you control have first strike."

    keywords(Keyword.DOUBLE_STRIKE)

    startYourEngines()

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withKeyword(Keyword.FIRST_STRIKE) or GameObjectFilter.Creature.withKeyword(Keyword.DOUBLE_STRIKE)).count(), DynamicAmounts.fixed(0), GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter.source())
        condition = Conditions.HasMaxSpeed(Player.You)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.OtherCreaturesYouControl)
        condition = Conditions.HasMaxSpeed(Player.You)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c766a094-4230-466e-b141-894e389585d1.jpg?1783907491"
    }
}
