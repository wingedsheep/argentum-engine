package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbyssalNocturnus = card("Abyssal Nocturnus") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 2
    oracleText = "Whenever an opponent discards a card, this creature gets +2/+2 and gains fear until end of turn. (It can't be blocked except by artifact creatures and/or black creatures.)"

    triggeredAbility {
        trigger = Triggers.anOpponent.discards()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FEAR, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Jon Foster"
        flavorText = "\"I fear to keep an open mind, for there are those who would use it as a door to my soul.\"\n—Voka Schlak, Mauzam Asylum inmate, diary"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe094903-45a6-4b11-b80e-aabe915c4b7c.jpg"
        ruling("2006-02-01", "If your opponent discards any cards during their cleanup step to get down to the maximum hand size, the ability will trigger and players will receive priority. After that cleanup step ends, a new one will begin and Abyssal Nocturnus's effect will end. It won't carry over into the next turn.")
        ruling("2006-02-01", "If your opponent discards multiple cards to a single effect, this will trigger multiple times.")
    }
}
