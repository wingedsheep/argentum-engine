package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CheeringFanatic = card("Cheering Fanatic") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, choose a card name. Spells with the chosen name cost {1} less to cast this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val name = chooseCardName()
            run(Effects.ReduceSpellCosts(
                GameObjectFilter.Any.namedFromVariable(name), DynamicAmounts.fixed(1), player = Player.Each
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Filip Burburan"
        flavorText = "\"Punch 'em, kick 'em, bite 'em, beat 'em! Burn 'em all and we'll defeat 'em!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88cf8e2b-482e-4d40-a8d7-1a74cec3d983.jpg?1783934859"
        ruling("2018-06-08", "You don’t need to choose the name of a card anyone intends to cast this turn. You also don’t need to choose the name of a card that can have its cost reduced. For example, some Cheering Fanatics are enthusiastic about Shock or Mountain.")
        ruling("2018-06-08", "Effects that reduce the generic mana cost of a spell can’t reduce that spell’s colored mana requirements.")
    }
}
