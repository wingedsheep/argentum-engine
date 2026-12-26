package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DroolingOgre = card("Drooling Ogre") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre"
    power = 3
    toughness = 3
    oracleText = "Whenever a player casts an artifact spell, that player gains control of this creature. (This " +
        "effect lasts indefinitely.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Artifact)
        effect = Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Brian Snõddy"
        flavorText = "\"Is it the stomping kind or the munching kind?\"\n—Slobad, goblin tinkerer"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2036745a-09ea-476f-ace6-1d06b8502f83.jpg?1783944440"
    }
}
