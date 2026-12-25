package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DuskanaTheRageMother = card("Duskana, the Rage Mother") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Bear"
    power = 5
    toughness = 5
    oracleText = "When Duskana enters, draw a card for each creature you control with base power and toughness 2/2.\n" +
        "Whenever a creature you control with base power and toughness 2/2 attacks, it gets +3/+3 until " +
        "end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.basePower(2).baseToughness(2)).count())
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.basePower(2).baseToughness(2).youControl()).attacks()
        effect = Effects.ModifyStats(3, 3, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Samuel Perin"
        flavorText = "\"A pale bear shall herald the rise of the old gods.\"\n—Gruul prophecy"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31fa9d47-43d6-44b5-ab86-fc94a83eac26.jpg?1783913054"
        ruling("2024-02-02", "If a creature has a characteristic-defining ability that sets its power and toughness, indicated with a */* or similar in the power and toughness box, that ability is taken into account when determining its base power and toughness.")
        ruling("2024-02-02", "Some creatures have base power and toughness 0/0 and an ability that gives them a bonus based on some criteria. Those are not characteristic-defining abilities, and that ability doesn't change its base power and toughness.")
        ruling("2024-02-02", "Normally, a creature's base power and toughness are the power and toughness printed on the card or, for a token, the power and toughness set by the effect that created it. If another effect sets a creature's power and toughness to specific numbers or values, those become its base power and toughness. If an effect modifies a creature's power and/or toughness without setting them, that is not included when determining its base power and toughness.")
    }
}
