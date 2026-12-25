package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DalekDrone = card("Dalek Drone") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Dalek"
    power = 3
    toughness = 3
    oracleText = "Flying, menace\n" +
        "Exterminate! — When this creature enters, destroy target creature an opponent controls. That " +
        "player loses 3 life."

    keywords(Keyword.FLYING, Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Destroy(t) then Effects.LoseLife(3, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Bartek Fedyczak"
        flavorText = "\"Elevate.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba77763c-b50c-4787-b352-68af16e4c741.jpg?1783914661"
    }
}
