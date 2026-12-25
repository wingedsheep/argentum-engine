package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFrightfulFour = card("The Frightful Four") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Villain"
    power = 4
    toughness = 4
    oracleText = "Menace\n" +
        "Whenever an opponent casts their first noncreature spell each turn, that player loses life equal " +
        "to that spell's mana value."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.anOpponent.castsNth(1, GameObjectFilter.Noncreature)
        effect = Effects.LoseLife(DynamicAmounts.triggeringManaValue(), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Björn Barends"
        flavorText = "\"Turn, Reed Richards! Turn and face those who will destroy you!\"\n—Wizard"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e792132-de96-47aa-bcd5-58f1e9be5932.jpg?1783903286"
    }
}
