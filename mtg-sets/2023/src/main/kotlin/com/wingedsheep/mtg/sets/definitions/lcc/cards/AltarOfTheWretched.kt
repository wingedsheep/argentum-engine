package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GainKeywordsOfCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordCardPool
import com.wingedsheep.sdk.scripting.KeywordFamily
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val AltarOfTheWretchedFront = card("Altar of the Wretched") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, you may sacrifice a nontoken creature. If you do, draw X cards, then " +
        "mill X cards, where X is that creature's power.\n" +
        "Craft with one or more creatures {2}{B}{B}\n" +
        "{2}{B}: Return this card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Effects.IfYouDo(
            Effects.SacrificeOwn(GameObjectFilter.Creature.nontoken()),
            Effects.Pipeline {
                val power = storeNumber(DynamicAmounts.totalPowerSacrificedThisWay())
                run(Effects.DrawCards(power.amount))
                mill(power.amount)
            },
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    craft(GameObjectFilter.Creature, "{2}{B}{B}")

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2c812bb-19f8-4a22-bda9-f2a6233cf700.jpg?1783951757"
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If any of the exiled cards has a characteristic-defining ability that defines its power and/or toughness, that ability will apply. For example, if you used Souls of the Lost to craft Wretched Bonemass, its power and toughness while in exile are determined by the number of permanent cards in your graveyard, and Wretched Bonemass's power and toughness will change as the number of permanent cards in your graveyard changes. If the characteristic-defining ability can't be applied, then use 0.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
    }
}

private val AltarOfTheWretchedBack = card("Wretched Bonemass") {
    colorIdentity = "B"
    typeLine = "Creature — Skeleton Horror"
    oracleText = "Wretched Bonemass's power and toughness are each equal to the total power of the exiled cards " +
        "used to craft it.\n" +
        "This creature has flying as long as an exiled card used to craft it has flying. The same is true " +
        "for first strike, double strike, deathtouch, haste, hexproof, indestructible, lifelink, menace, " +
        "protection, reach, trample, and vigilance."

    colorIndicator = "B"

    dynamicStats(DynamicAmounts.craftedMaterialsTotalPower())

    staticAbility {
        ability = GainKeywordsOfCards(
            keywords = listOf(
                Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH, Keyword.HASTE,
                Keyword.INDESTRUCTIBLE, Keyword.LIFELINK, Keyword.MENACE, Keyword.REACH, Keyword.TRAMPLE, Keyword.VIGILANCE
            ),
            families = setOf(KeywordFamily.HEXPROOF, KeywordFamily.PROTECTION),
            cards = KeywordCardPool.CRAFT_MATERIALS
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/back/e/2/e2c812bb-19f8-4a22-bda9-f2a6233cf700.jpg?1783951757"
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If any of the exiled cards has a characteristic-defining ability that defines its power and/or toughness, that ability will apply. For example, if you used Souls of the Lost to craft Wretched Bonemass, its power and toughness while in exile are determined by the number of permanent cards in your graveyard, and Wretched Bonemass's power and toughness will change as the number of permanent cards in your graveyard changes. If the characteristic-defining ability can't be applied, then use 0.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
    }
}

val AltarOfTheWretched: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = AltarOfTheWretchedFront,
    backFace = AltarOfTheWretchedBack
)
