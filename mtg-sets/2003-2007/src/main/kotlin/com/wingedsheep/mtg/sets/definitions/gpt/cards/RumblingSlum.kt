package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RumblingSlum = card("Rumbling Slum") {
    manaCost = "{1}{R}{G}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 5
    oracleText = "At the beginning of your upkeep, this creature deals 1 damage to each player."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Carl Critchlow"
        flavorText = "The Orzhov contract the Izzet to animate slum districts and banish them to the wastes. The Gruul adopt them and send them back to the city for vengeance."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d891c5c2-55d4-43a9-a56b-a92166fd41b8.jpg"
    }
}
