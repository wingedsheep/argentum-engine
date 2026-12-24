package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BenevolentOffering = card("Benevolent Offering") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose an opponent. You and that player each create three 1/1 white Spirit creature tokens with " +
        "flying.\n" +
        "Choose an opponent. You gain 2 life for each creature you control and that player gains 2 life " +
        "for each creature they control."

    spell {
        fun spirits(controller: EffectTarget) = Effects.CreateToken(
            count = 3,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
            controller = controller,
            imageUri = "https://cards.scryfall.io/normal/front/6/6/66c51c7f-b2d2-4a8a-84c6-57382e06fe7b.jpg?1783938799",
        )
        val opponent = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.ChooseOpponent("Choose an opponent to create three Spirits with you") then
            spirits(EffectTarget.Controller) then spirits(opponent) then
            Effects.ChooseOpponent("Choose an opponent to gain 2 life per creature with you") then
            Effects.GainLife(DynamicAmounts.creaturesYouControl() * 2) then
            Effects.GainLife(DynamicAmounts.battlefield(Player.ChosenOpponent, GameObjectFilter.Creature).count() * 2, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Ryan Yee"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a1603aa-bf6f-4a9d-b370-22f2286d0d36.jpg?1783938874"
        ruling("2014-11-07", "You choose the opponents for each effect as the spell resolves.")
        ruling("2014-11-07", "In some unusual cases, the Spirit tokens will have a toughness of 0 or less as they enter the battlefield, perhaps because an opponent controls an enchantment that gives your creatures -1/-1. Because state-based actions aren't performed in the middle of a spell's resolution, you'll gain 2 life for each of those Spirit tokens. After Benevolent Offering has finished resolving, the Spirit tokens will die and subsequently cease to exist.")
        ruling("2014-11-07", "You may choose the same opponent for each of the effects, or you may choose different opponents. None of the affected players are targets of the spell.")
    }
}
