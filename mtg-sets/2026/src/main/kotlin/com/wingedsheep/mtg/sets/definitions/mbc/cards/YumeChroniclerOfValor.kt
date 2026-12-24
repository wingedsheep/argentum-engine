package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantAssist
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YumeChroniclerOfValor = card("Yume, Chronicler of Valor") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Druid"
    power = 1
    toughness = 2
    oracleText = "The first spell you cast during each of your turns has assist. When you cast that spell, if " +
        "another player spent mana to cast it, you and that player each draw a card. (As you cast a spell " +
        "with assist, you may choose another player. They may pay some or all of the generic mana in the " +
        "spell's cost.)"

    staticAbility {
        ability = GrantAssist(
            firstSpellOnly = true,
            duringYourTurnOnly = true,
            whenAssisted = Effects.DrawCards(1) then Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Hendry Iwanaga"
        flavorText = "Tales of heroics fill the air between matches at Valor's Reach."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aea14a7-ef88-4d88-9b9b-a450d3507414.jpg?1792739704"
    }
}
