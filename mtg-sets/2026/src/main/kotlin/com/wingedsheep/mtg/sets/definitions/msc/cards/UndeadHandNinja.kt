package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UndeadHandNinja = card("Undead Hand Ninja") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Ninja Villain"
    power = 2
    toughness = 1
    oracleText = "Deathtouch\n" +
        "Whenever one or more creature cards leave your graveyard, each opponent loses 1 life and you gain " +
        "1 life."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).leaveYourGraveyard()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "670"
        artist = "Myles Wohl"
        flavorText = "Once the Hand has its hooks in you, there is no escape. Not even in death."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/059bffc0-d509-4c3c-8af3-bd44959f2d82.jpg?1783903056"
    }
}
