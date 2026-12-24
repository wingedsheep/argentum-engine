package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

val MoltenLavamancer = card("Molten Lavamancer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warlock Villain"
    power = 2
    toughness = 3
    oracleText = "Prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn.)\n" +
        "Whenever a source you control deals noncombat damage to one or more of your opponents during your " +
        "turn, you create a 1/1 red Elemental creature token. This ability triggers only once each turn."

    prowess()

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.Opponent, damageType = DamageType.NonCombat, batch = true)
        triggerRestriction = Conditions.IsYourTurn
        oncePerTurn = true
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/4/0/40116092-622d-4dbb-9f32-6ccebbd9559b.jpg?1796042407"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "699"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b036661-a94c-46b6-aa8f-adff2ccc5b92.jpg?1783903047"
    }
}
