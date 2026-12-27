package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Voidslime = card("Voidslime") {
    manaCost = "{G}{U}{U}"
    colorIdentity = "GU"
    typeLine = "Instant"
    oracleText = "Counter target spell, activated ability, or triggered ability. (Mana abilities can't be targeted.)"

    spell {
        target(TargetFilter.SpellOrAbilityOnStack)
        effect = Effects.CounterSpellOrAbility()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Jim Murray"
        flavorText = "\"It is technically an ooze, but its lifespan measures only seconds. In that short time, " +
            "its appetite for magic is extraordinary.\"\n—Simic research notes"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97121d5a-18ab-47cd-808f-562cd865955a.jpg?1783943391"
        ruling(
            "2024-01-12",
            "Abilities that create replacement effects, such as a permanent entering the battlefield tapped or " +
                "with counters on it, can't be targeted. Abilities that apply \"as [this creature] enters the " +
                "battlefield\" are also replacement effects and can't be targeted."
        )
        ruling(
            "2024-01-12",
            "If you counter a delayed triggered ability that triggered at the beginning of the \"next\" " +
                "occurrence of a specified step or phase, that ability won't trigger again the following time " +
                "that phase or step occurs."
        )
    }
}
