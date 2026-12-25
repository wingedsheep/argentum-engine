package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AliciaMastersSkilledSculptor = card("Alicia Masters, Skilled Sculptor") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Artificer"
    power = 0
    toughness = 4
    oracleText = "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, create a " +
        "Treasure token.\n" +
        "Sense the Good — At the beginning of your end step, each player gains control of all creatures " +
        "they own."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(Player.OwnerOfIterationEntity)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Erion Makuo"
        flavorText = "\"Ben, I've never needed eyes to see the gentleness of your soul.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3db94749-340c-4454-a15d-ba6353e0c4a4.jpg?1783903286"
    }
}
