package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EdricSpymasterOfTrest = card("Edric, Spymaster of Trest") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elf Rogue"
    power = 2
    toughness = 2
    oracleText = "Whenever a creature deals combat damage to one of your opponents, its controller may draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.Opponent)
        effect = Effects.May(
            Effects.DrawCards(1, EffectTarget.ControllerOfTriggeringEntity),
            decisionMaker = EffectTarget.ControllerOfTriggeringEntity,
            prompt = "Draw a card?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "196"
        artist = "Volkan Baǵa"
        flavorText = "\"I am not at liberty to reveal my sources, but I can assure you, the price on your head is high.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60fc9e0e-7ba5-4c27-b051-c314858cab5d.jpg?1783941180"
        ruling("2011-09-22", "A creature controlled by an opponent that deals combat damage to another opponent will cause Edric's ability to trigger. The creature's controller chooses whether to draw a card.")
        ruling("2011-09-22", "When a creature you control deals combat damage to one of your opponents, you may draw a card.")
        ruling("2015-01-19", "Edric, Spymaster of Trest is banned as a commander in Duel Commander format, but it may be part of your deck.")
    }
}
