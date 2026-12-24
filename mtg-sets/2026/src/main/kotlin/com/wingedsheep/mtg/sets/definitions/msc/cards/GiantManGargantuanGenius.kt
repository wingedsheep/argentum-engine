package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val GiantManGargantuanGenius = card("Giant-Man, Gargantuan Genius") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 6
    toughness = 6
    oracleText = "Reach\n" +
        "At the beginning of your first main phase, add {G} for each creature you control with power 4 or " +
        "greater."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.AddMana(Color.GREEN, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().powerAtLeast(4)).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "722"
        artist = "Vlad Petruchik"
        flavorText = "\"I did it, Jan! Hank Pym will be overlooked no more!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45c6871c-0b6a-4ae1-a2b6-e1049b2225ea.jpg?1783903039"
    }
}
