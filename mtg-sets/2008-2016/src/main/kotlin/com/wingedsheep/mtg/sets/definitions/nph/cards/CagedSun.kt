package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TappedForManaType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Caged Sun — New Phyrexia #132 (canonical printing)
 * {6} · Artifact · Rare
 *
 * As this artifact enters, choose a color.
 * Creatures you control of the chosen color get +1/+1.
 * Whenever a land's ability causes you to add one or more mana of the chosen color, add an
 * additional one mana of that color.
 *
 * The mana half is a triggered mana ability (CR 605.1b): [AdditionalManaOnSourceTap] over lands
 * you control, gated by [TappedForManaType.CHOSEN_COLOR] to abilities that added the color this
 * artifact chose, with `color = null` making the bonus that chosen color. Only you can activate
 * your lands' mana abilities, so `youControl()` is "causes **you** to add".
 */
val CagedSun = card("Caged Sun") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a color.\n" +
        "Creatures you control of the chosen color get +1/+1.\n" +
        "Whenever a land's ability causes you to add one or more mana of the chosen color, " +
        "add an additional one mana of that color."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withChosenColor())
        )
    }

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.youControl(),
            color = null,
            whenProducing = TappedForManaType.CHOSEN_COLOR
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/506597cc-48f9-4098-a229-2b3b3c0de944.jpg?1783941296"
    }
}
