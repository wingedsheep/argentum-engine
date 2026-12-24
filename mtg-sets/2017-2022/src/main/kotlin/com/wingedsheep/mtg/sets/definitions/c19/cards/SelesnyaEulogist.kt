package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SelesnyaEulogist = card("Selesnya Eulogist") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Druid"
    power = 3
    toughness = 3
    oracleText = "{2}{G}: Exile target creature card from a graveyard, then populate. (Create a token that's a copy " +
        "of a creature token you control.)"

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Exile(t) then
            Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Tomasz Jedruszek"
        flavorText = "\"Let the example of the fallen inspire us all to greater courage.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e65d501-6a11-4278-949b-53a3f3502fcc.jpg?1783932803"
        ruling("2019-08-23", "You can't activate Selesnya Eulogist's ability without a target creature card in a graveyard.")
        ruling("2019-08-23", "If the target card is an illegal target by the time Selesnya Eulogist's ability tries to resolve, the ability doesn't resolve. You won't populate.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
    }
}
