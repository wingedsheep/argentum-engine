package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SawhornNemesis = card("Sawhorn Nemesis") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dinosaur"
    power = 2
    toughness = 4
    oracleText = "As this creature enters, choose a player.\n" +
        "If a source would deal damage to the chosen player or a permanent they control, it deals double " +
        "that damage instead."

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER))

    replacementEffect(
        DoubleDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.AnyOf(listOf(
                    Recipient.Player(Player.ChosenPlayer),
                    Recipient.Object(GameObjectFilter.Permanent.targetPlayerControls(EffectTarget.PlayerRef(Player.ChosenPlayer))),
                ))
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Monztre"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29b33e43-ffd5-4697-8261-9b4f5de36a19.jpg?1783911421"
        ruling("2024-06-07", "The protector of a battle with the Siege subtype is not that battle's controller.")
        ruling("2024-06-07", "If damage dealt is being divided or assigned among multiple permanents or players, that damage is divided or assigned before any effects that modify how much damage will be dealt. For example, if you attack the chosen player with a 5/5 creature with trample and it's blocked by a 2/2 creature they control, you can assign 2 damage to the blocker and 3 damage to the defending player. Those amounts are then doubled to 4 and 6, respectively.")
        ruling("2024-06-07", "If another effect (or effects) modifies how much damage a source would deal to the chosen player or a permanent they control (for example, by preventing some of that damage), the player being dealt damage or the controller of the permanent being dealt damage chooses the order in which any such effects, including the effect of Sawhorn Nemesis, apply. If all of the damage is prevented before Sawhorn Nemesis's effect would apply, its effect no longer applies.")
        ruling("2024-06-07", "The damage is dealt by the same source as the original source of damage. The doubled damage isn't dealt by Sawhorn Nemesis unless it was the original source of damage.")
    }
}
