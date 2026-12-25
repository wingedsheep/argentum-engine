package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DesertWarfare = card("Desert Warfare") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you sacrifice a Desert and whenever a Desert card is put into your graveyard from your " +
        "hand or library, put that card onto the battlefield under your control at the beginning of your " +
        "next end step.\n" +
        "At the beginning of combat on your turn, if you control five or more Deserts, create that many " +
        "1/1 red, green, and white Sand Warrior creature tokens. They gain haste."

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Land.withSubtype("Desert"))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            fireOnPlayer = EffectTarget.Controller,
            effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true),
        )
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Land.ownedByYou().withSubtype("Desert")).changesZone(from = Zone.HAND, to = Zone.GRAVEYARD),
            Triggers.a(GameObjectFilter.Land.ownedByYou().withSubtype("Desert")).changesZone(from = Zone.LIBRARY, to = Zone.GRAVEYARD),
        )
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            fireOnPlayer = EffectTarget.Controller,
            effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true),
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouControlAtLeast(5, GameObjectFilter.Land.withSubtype("Desert"))
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Desert")).count(),
            creatureTypes = setOf("Sand", "Warrior"),
            colors = setOf(Color.RED, Color.GREEN, Color.WHITE),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/1/7/17812f4e-a10c-472b-970f-35a8f392235a.jpg?1783911123"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Alexandre Honoré"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc7778d4-f1b6-4295-adb9-78ba7c185e9d.jpg?1783911419"
        ruling("2024-06-07", "If the Desert leaves your graveyard before the delayed triggered ability created by Desert Warfare's first ability resolves, that Desert won't be put onto the battlefield from its new zone when that ability resolves.")
        ruling("2024-06-07", "Desert Warfare's first ability won't return any Deserts that you sacrificed or that were put into your graveyard from your hand or library before Desert Warfare entered the battlefield.")
    }
}
