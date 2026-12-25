package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WizenedMentor = card("Wizened Mentor") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Zombie Cleric"
    power = 2
    toughness = 2
    oracleText = "Whenever an opponent activates an ability of a permanent that isn't a mana ability, you create a " +
        "1/1 white Zombie creature token. This ability triggers only once each turn."

    triggeredAbility {
        trigger = Triggers.anOpponent.activatesAbility(
            of = GameObjectFilter.Permanent.onBattlefield(),
            excludeManaAbilities = true,
        )
        oncePerTurn = true
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Zombie"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/4/d/4d6a4ed0-50ce-4556-a2c3-cbd7501635ec.jpg?1783907674"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Bruno Biazotto"
        flavorText = "It wasn't that his students were better; it was that his students had made *him* better."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f903afd3-01b5-4892-bd78-8da1d2f36252.jpg?1783907751"
    }
}
