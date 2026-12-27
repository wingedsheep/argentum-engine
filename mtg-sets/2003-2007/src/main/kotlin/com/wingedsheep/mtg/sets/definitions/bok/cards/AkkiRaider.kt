package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AkkiRaider = card("Akki Raider") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 1
    oracleText = "Whenever a land is put into a graveyard from the battlefield, this creature gets +1/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land).dies()
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Martina Pilcerova"
        flavorText = "Akki were very territorial, attacking and destroying any settlements that came too close to their mountain homes. The more successful their raids, the bolder they became."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8fb34ae-157c-4f4b-bb47-2a9dc394a20c.jpg?1783944192"
    }
}
