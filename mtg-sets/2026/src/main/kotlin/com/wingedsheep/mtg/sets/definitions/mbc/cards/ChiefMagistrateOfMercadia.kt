package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChiefMagistrateOfMercadia = card("Chief Magistrate of Mercadia") {
    manaCost = "{4}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Noble"
    power = 3
    toughness = 3
    oracleText = "When Chief Magistrate of Mercadia enters, you become the monarch.\n" +
        "At the beginning of your upkeep, create a 2/1 red Goblin creature token with haste. Then if " +
        "you're the monarch, for each creature token you control, create a token that's a copy of it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Goblin"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.HASTE),
        ) then
            Effects.If(Conditions.YouAreTheMonarch, Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().token()), Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Paolo Parente"
        flavorText = "The throne was his in appearance only."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aa3f1d6-92e5-4da2-a0e3-2c4df5619e1d.jpg?1796744231"
    }
}
