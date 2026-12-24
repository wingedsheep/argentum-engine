package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val CelestialJudgment = card("Celestial Judgment") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "For each different power among creatures on the battlefield, choose a creature with that power. " +
        "Destroy each creature not chosen this way."

    spell {
        effect = Effects.Pipeline {
            val (_, doomed) = chooseExactlySplit(
                DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).distinctValues(CardNumericProperty.POWER),
                gather(GameObjectFilter.Creature),
                restrictions = listOf(SelectionRestriction.OnePerPower),
                selectedLabel = "Keep",
                remainderLabel = "Destroy",
                prompt = "Choose a creature of each power. Destroy the rest."
            )
            destroy(doomed)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Alexander Mokhov"
        flavorText = "\"I was going to suggest silver, but a beam of pure angelic fury works even better.\"\n—Rem Karolus, Fiendslayer"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fd29cd7-9950-49c0-9e71-d6b0f944292c.jpg?1783925382"
        ruling("2021-09-24", "If there are multiple creatures with the same power on the battlefield, you may choose any of them, even if one of them wouldn't be destroyed. For example, if you control a 2-power creature with indestructible and a 2-power creature with no abilities, you may choose the second one even though the first one can't be destroyed by Celestial Judgment.")
        ruling("2021-09-24", "All creatures that aren't chosen are destroyed simultaneously. They see each other leave the battlefield for the purpose of triggered abilities.")
        ruling("2021-09-24", "No creatures are targeted by Celestial Judgment, so all choices are made as the spell resolves. Notably, no players may respond or take any actions between the creatures being chosen and the other creatures being destroyed.")
    }
}
