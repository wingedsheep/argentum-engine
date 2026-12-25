package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoctorDoomUnrivaled = card("Doctor Doom, Unrivaled") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Sorcerer Villain"
    power = 4
    toughness = 4
    oracleText = "Lifelink\n" +
        "{T}: You draw a card and lose 1 life. Then if your library has no cards in it, you win the game. " +
        "(You win even if you have 0 life or didn't draw a card.)"

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller) then
            Effects.If(Exists(player = Player.You, zone = Zone.LIBRARY, negate = true), Effects.WinGame())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "654"
        artist = "Vilhelmas Banys"
        flavorText = "\"Those who dare stand against Doom do not stand for long!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2973e855-fe93-41a1-a62e-4699ef2c3d1d.jpg?1783903062"
    }
}
