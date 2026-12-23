package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ColorIsMostCommon
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val CallToArms = card("Call to Arms") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a color and an opponent.\n" +
        "White creatures get +1/+1 as long as the chosen color is the most common color among nontoken " +
        "permanents the chosen player controls but isn't tied for most common.\n" +
        "When the chosen color isn't the most common color among nontoken permanents the chosen player " +
        "controls or is tied for most common, sacrifice this enchantment."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))
    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    val leads = ColorIsMostCommon(
        player = Player.ChosenOpponent,
        filter = GameObjectFilter.Permanent.nontoken(),
        includeTies = false
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE)))
        condition = leads
    }
    stateTriggeredAbility {
        condition = Conditions.Not(leads)
        effect = SacrificeSelfEffect
        description = "When the chosen color is no longer the single most common color " +
            "among nontoken permanents the chosen opponent controls, sacrifice this enchantment."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a92f0d4a-23d8-47d4-b910-d142e0eefd3d.jpg?1783947529"
        ruling("2009-10-01", "Call to Arms affects all white creatures, not just white creatures you control.")
        ruling("2009-10-01", "If Call to Arms changes controllers, it will continue to check the nontoken permanents controlled by the player chosen as it entered, even if that player isn't an opponent of its current controller.")
        ruling("2009-10-01", "The game continually counts the number of nontoken permanents of each color the chosen player controls. Multicolored ones are counted for each of their colors; colorless ones are ignored. The moment the number of nontoken permanents of the chosen color that player controls is less than or equal to the number of permanents of one of the other colors that player controls, Call to Arms's second ability stops giving white creatures +1/+1 and its third ability triggers. Call to Arms will be sacrificed when the third ability resolves, even if those numbers have changed by then.")
        ruling("2009-10-01", "Call to Arms's third ability is a \"state trigger.\" Once a state trigger triggers, it won't trigger again as long as the ability is on the stack. If the ability is countered and the trigger condition is still true, it will immediately trigger again.")
        ruling("2004-10-04", "You can't choose \"colorless\" as a color.")
    }
}
