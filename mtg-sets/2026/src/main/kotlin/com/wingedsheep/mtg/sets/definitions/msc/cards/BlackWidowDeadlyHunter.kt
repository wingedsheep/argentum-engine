package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackWidowDeadlyHunter = card("Black Widow, Deadly Hunter") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Assassin Hero"
    power = 3
    toughness = 3
    oracleText = "Deathtouch\n" +
        "Whenever a creature you control with deathtouch deals combat damage to a player, you draw a card " +
        "and lose 1 life."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEATHTOUCH)).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "648"
        artist = "Victor Adame Minguez"
        flavorText = "\"Does the spider offer mercy to the fly?\""
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c51a2ec4-2a8b-451b-b0b4-a778b9377948.jpg?1783903065"
    }
}
