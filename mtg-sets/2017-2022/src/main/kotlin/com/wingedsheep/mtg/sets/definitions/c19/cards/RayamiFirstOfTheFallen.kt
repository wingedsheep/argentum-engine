package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GainKeywordsOfCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordCardPool
import com.wingedsheep.sdk.scripting.KeywordFamily
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RayamiFirstOfTheFallen = card("Rayami, First of the Fallen") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Vampire"
    power = 5
    toughness = 4
    oracleText = "If a nontoken creature would die, exile that card with a blood counter on it instead.\n" +
        "As long as an exiled creature card with a blood counter on it has flying, Rayami has flying. The " +
        "same is true for first strike, double strike, deathtouch, haste, hexproof, indestructible, " +
        "lifelink, menace, protection, reach, trample, and vigilance."

    replacementEffect(
        RedirectZoneChangeWith(
            newDestination = Zone.EXILE,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.nontoken(),
                from = Zone.BATTLEFIELD,
                to = Zone.GRAVEYARD,
            ),
            additionalEffect = Effects.AddCounters(CounterType.BLOOD, 1, EffectTarget.TriggeringEntity),
        ),
    )

    staticAbility {
        ability = GainKeywordsOfCards(
            keywords = listOf(
                Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH, Keyword.HASTE,
                Keyword.INDESTRUCTIBLE, Keyword.LIFELINK, Keyword.MENACE, Keyword.REACH, Keyword.TRAMPLE, Keyword.VIGILANCE,
            ),
            families = setOf(KeywordFamily.HEXPROOF, KeywordFamily.PROTECTION),
            cards = KeywordCardPool.CREATURE_CARDS_IN_EXILE,
            requiredCounter = CounterType.BLOOD,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "48"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6997ad62-f34c-4490-aee4-6d5c08e14709.jpg?1783932797"
        ruling("2019-08-23", "If a nontoken creature that isn't normally a creature (such as a Vehicle) would die, Rayami exiles it with a blood counter on it, although Rayami won't gain any of its abilities.")
        ruling("2019-08-23", "If an exiled creature card has one of the listed keywords only if certain conditions are met, the ability granting that keyword doesn't apply while the card is in exile. Rayami won't gain that ability from that card.")
        ruling("2019-08-23", "If an exiled creature card has one or more variants of the listed keywords (for example, protection from black or hexproof from white), Rayami gains those specific variants.")
        ruling("2019-08-23", "Rayami looks at all exiled creature cards with blood counters, not only those exiled with its ability. It even looks at those exiled by an ability of another player's Rayami, First of the Fallen.")
        ruling("2019-08-23", "Nontoken creatures that would die at the same time that Rayami leaves the battlefield are exiled with blood counters.")
        ruling("2019-08-23", "If multiple replacement effects try to change where a dying creature would go, the controller of the creature chooses one to apply. If Rayami's effect doesn't exile the creature, it won't have a blood counter on it, even if another effect exiles it.")
    }
}
