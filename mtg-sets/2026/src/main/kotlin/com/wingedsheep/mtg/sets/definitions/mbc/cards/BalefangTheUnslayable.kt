package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BalefangTheUnslayable = card("Balefang the Unslayable") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Demon Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, trample, protection from Angels and from Archons\n" +
        "Players can't gain life.\n" +
        "When Balefang enters, target opponent creates a tapped Baneslayer Angel token. The token is " +
        "goaded for the rest of the game. (It's a {3}{W}{W} 5/5 Angel creature with flying, first strike, " +
        "lifelink, and protection from Demons and from Dragons.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.protectionFromSubtype("Angel"))

    keywordAbility(KeywordAbility.protectionFromSubtype("Archon"))

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Opponent)
        effect = Effects.CreatePredefinedToken("Baneslayer Angel", controller = t, tapped = true) then
            Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.Goad(EffectTarget.IterationEntity, Duration.Permanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Even Amundsen"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02d08142-59a3-48e3-8897-5aeeb803dc4f.jpg?1792739871"
    }
}
