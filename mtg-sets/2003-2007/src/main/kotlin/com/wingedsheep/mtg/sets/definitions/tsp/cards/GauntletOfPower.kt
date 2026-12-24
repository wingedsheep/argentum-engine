package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TappedForManaType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Gauntlet of Power
 * {5}
 * Artifact
 * As this artifact enters, choose a color.
 * Creatures of the chosen color get +1/+1.
 * Whenever a basic land is tapped for mana of the chosen color, its controller adds an additional
 * one mana of that color.
 *
 * Caged Sun's shape without "you control": both halves are symmetric, and the bonus goes to the
 * land's controller even when another player tapped it ([BonusManaRecipient.PERMANENT_CONTROLLER]).
 */
val GauntletOfPower = card("Gauntlet of Power") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a color.\n" +
        "Creatures of the chosen color get +1/+1.\n" +
        "Whenever a basic land is tapped for mana of the chosen color, its controller adds an additional one mana of that color."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withChosenColor())
        )
    }

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.BasicLand,
            whenProducing = TappedForManaType.CHOSEN_COLOR,
            recipient = BonusManaRecipient.PERMANENT_CONTROLLER,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "255"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/109f93ac-86e9-42f1-9fba-fec8bcd521b0.jpg?1783943199"
        ruling("2022-12-08", "If Gauntlet of Power is somehow on the battlefield with no color chosen for its first ability, no creatures get +1/+1 and its last ability never triggers. It still won't affect colorless creatures or basic lands tapped for colorless mana.")
        ruling("2022-12-08", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature of the chosen color may become lethal if Gauntlet of Power leaves the battlefield during that turn.")
    }
}
