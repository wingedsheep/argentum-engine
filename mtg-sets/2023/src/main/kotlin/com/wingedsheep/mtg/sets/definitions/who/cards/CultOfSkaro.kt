package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CultOfSkaro = card("Cult of Skaro") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Artifact Creature — Dalek"
    power = 4
    toughness = 4
    oracleText = "Whenever Cult of Skaro attacks, choose one at random —\n" +
        "• Thay — Put a +1/+1 counter on each artifact creature you control.\n" +
        "• Caan — Draw two cards.\n" +
        "• Sec — Create a 3/3 black Dalek artifact creature token with menace.\n" +
        "• Jast — Each opponent loses 4 life."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = ModalEffect.chooseOneAtRandom(
            Mode.noTarget(Effects.ForEachInGroup(GroupFilter(GameObjectFilter.ArtifactCreature.youControl()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))),
            Mode.noTarget(Effects.DrawCards(2)),
            Mode.noTarget(Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
            )),
            Mode.noTarget(Effects.LoseLife(4, EffectTarget.PlayerRef(Player.EachOpponent)))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/3913111c-6a77-4536-bbb4-0ac5bf18fe53.jpg?1783914640"
    }
}
