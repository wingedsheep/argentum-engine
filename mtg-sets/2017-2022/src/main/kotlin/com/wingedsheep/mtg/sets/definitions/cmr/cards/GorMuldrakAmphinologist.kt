package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.GrantProtectionToController
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val GorMuldrakAmphinologist = card("Gor Muldrak, Amphinologist") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Scout"
    power = 3
    toughness = 2
    oracleText = "You and permanents you control have protection from Salamanders.\n" +
        "At the beginning of your end step, each player who controls the fewest creatures creates a 4/3 " +
        "blue Salamander Warrior creature token."

    val salamanders = ProtectionScope.Subtype("Salamander")

    staticAbility {
        ability = GrantProtectionToController(salamanders)
    }

    staticAbility {
        ability = GrantProtectionFromToGroup(salamanders, GroupFilter(GameObjectFilter.Permanent.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val least = DynamicAmounts.leastAmongPlayers(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count())
        effect = Effects.Pipeline {
            // Who controls the fewest is settled once, before anyone's token arrives.
            val fewest = filter(Player.Each, Conditions.CompareAmounts(DynamicAmounts.creaturesYouControl(), ComparisonOperator.EQ, least))
            run(Effects.ForEachPlayer(
                fewest.asPlayers,
                Effects.CreateToken(
                    power = 4, toughness = 3,
                    colors = setOf(Color.BLUE),
                    creatureTypes = setOf("Salamander", "Warrior"),
                    imageUri = "https://cards.scryfall.io/normal/front/4/c/4c0a6832-677f-4226-bd8d-f93eeeffd02d.jpg?1783928590"
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "277"
        artist = "Steven Belledin"
        flavorText = "\"The day of reckoning is coming. Knowledge of the amphin may be our only refuge.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40b006f9-a287-4e64-915f-ca71712b8d27.jpg?1783928773"
        ruling("2020-11-10", "Gor Muldrak's last ability checks how many creatures each player controls as it resolves. If other abilities trigger at the beginning of your end step (such as the delayed triggered ability of an encore ability) you choose the order in which they resolve.")
        ruling("2020-11-10", "Gor Muldrak's first ability affects itself.")
    }
}
