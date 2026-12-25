package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.events.Recipient

val SakikoMotherOfSummer = card("Sakiko, Mother of Summer") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Snake Shaman"
    power = 3
    toughness = 3
    oracleText = "Whenever a creature you control deals combat damage to a player, add that much {G}. Until end of " +
        "turn, you don't lose this mana as steps and phases end."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddMana(Color.GREEN, DynamicAmounts.triggerDamageAmount(), expiry = ManaExpiry.KEPT_UNTIL_END_OF_TURN)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/774ec405-5127-4475-8c74-b8858bd84379.jpg?1783944181"
    }
}
