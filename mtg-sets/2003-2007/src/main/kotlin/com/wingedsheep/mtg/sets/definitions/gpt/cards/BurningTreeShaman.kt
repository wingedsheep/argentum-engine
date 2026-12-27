package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BurningTreeShaman = card("Burning-Tree Shaman") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Centaur Shaman"
    power = 3
    toughness = 4
    oracleText = "Whenever a player activates an ability that isn't a mana ability, this creature deals 1 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.activatesAbility(excludeManaAbilities = true)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Dan Murayama Scott"
        flavorText = "Gruul shamans are bent on punishing the civilized. Any act more complex than rubbing sticks together or eating with utensils is met with the stinging burn of their magic."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/133863fc-e820-4be6-a354-a02e7fe25eae.jpg"
        ruling("2006-02-01", "A mana ability is an ability that adds mana, not one that costs mana to activate.")
        ruling("2013-04-15", "A mana ability is an ability that (1) isn't a loyalty ability, (2) doesn't target, and (3) could add mana when it resolves.")
    }
}
