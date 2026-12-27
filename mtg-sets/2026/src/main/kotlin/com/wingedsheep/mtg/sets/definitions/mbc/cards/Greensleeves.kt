package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Greensleeves = card("Greensleeves") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Planeswalker — Greensleeves"
    oracleText = "+2: Create a Giant Badger token. (It's a {1}{G}{G} 2/2 Badger creature with \"Whenever this token " +
        "blocks, it gets +2/+2 until end of turn.\")\n" +
        "−3: Mill three cards. Put all permanent cards from among them into your hand.\n" +
        "−8: Until end of turn, creatures you control have base power and toughness 8/8 and gain trample.\n" +
        "Greensleeves can be your commander."

    startingLoyalty = 5

    loyaltyAbility(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Badger"),
            colors = setOf(Color.GREEN),
            name = "Giant Badger",
            manaCost = ManaCost.parse("{1}{G}{G}"),
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.self.blocks(),
                effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
            )),
            templateSource = TokenTemplateSource.NOT_PRINTED,
        )
    }

    loyaltyAbility(-3) {
        effect = Effects.Pipeline {
            val milled = mill(3)
            move(milled, CardDestination.ToZone(Zone.HAND), filter = GameObjectFilter.Permanent)
        }
    }

    loyaltyAbility(-8) {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl,
            Effects.SetBasePowerAndToughness(8, 8, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d5a87cf-a472-4047-b731-6bf7fb7e981c.jpg?1792739965"
    }
}
