package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MindbladeRender = card("Mindblade Render") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Azra Warrior"
    power = 1
    toughness = 3
    oracleText = "Whenever your opponents are dealt combat damage, if any of that damage was dealt by a Warrior, " +
        "you draw a card and you lose 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Warrior")).dealsCombatDamage(Recipient.Opponent, batch = true)
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Mitchell Malloy"
        flavorText = "\"There will be no secrets between us... like it or not.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f994e2b-1784-4bb7-9784-ac2de600cf5f.jpg?1783934861"
        ruling("2018-06-08", "Mindblade Render's ability triggers if a Warrior an opponent controls deals combat damage to another player who's also your opponent. You can't choose not to draw a card or lose 1 life if this happens.")
        ruling("2018-06-08", "Mindblade Render's ability triggers only once, regardless of how many opponents were dealt damage, how much damage they were dealt, or how many Warriors dealt damage.")
    }
}
