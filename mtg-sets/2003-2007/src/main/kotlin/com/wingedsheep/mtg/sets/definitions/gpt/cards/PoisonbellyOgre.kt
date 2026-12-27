package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PoisonbellyOgre = card("Poisonbelly Ogre") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever another creature enters, its controller loses 1 life."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        effect = Effects.LoseLife(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Some claim it's a failed Simic experiment, others say a Golgari creation. Both guilds deny all responsibility, while secretly studying its strange virulence."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a168b953-eac4-472e-ac74-598febb05f83.jpg"
        ruling("2006-02-01", "The controller of the creature that entered loses the life. This may or may not be the same player as Poisonbelly Ogre's controller.")
    }
}
