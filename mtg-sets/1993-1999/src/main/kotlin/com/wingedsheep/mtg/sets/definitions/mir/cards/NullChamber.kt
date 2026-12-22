package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.references.Player

val NullChamber = card("Null Chamber") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "World Enchantment"
    oracleText = "As this enchantment enters, you and an opponent each choose a card name other than a basic land " +
        "card name.\n" +
        "Spells with the chosen names can't be cast and lands with the chosen names can't be played."

    replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.EXCEPT_BASIC_LAND))
    replacementEffect(
        EntersWithChoice(
            ChoiceType.SECOND_CARD_NAME,
            chooser = Player.AnOpponent,
            cardNamePool = CardNamePool.EXCEPT_BASIC_LAND
        )
    )

    val named = GameObjectFilter.Any.namedFromChosenComponent() or
        GameObjectFilter.Any.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME)

    staticAbility {
        ability = PlayersCantCastSpells(affected = Player.Each, spellFilter = named)
    }

    staticAbility {
        ability = PlayersCantPlayLands(affected = Player.Each, landFilter = named)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Douglas Shuler"
        flavorText = "Discovered by Femeref mages, the Null Chamber is the ultimate testing ground for the uncreative."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/814f8976-6612-438f-a04a-8edb63edb1e7.jpg?1783947118"
        ruling("2013-04-15", "You choose which opponent makes the choice. Null Chamber does not target that opponent.")
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2006-02-01", "If you somehow manage to cast this while other spells are on the stack, those spells won't be countered.")
    }
}
