package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DreampodDruid = card("Dreampod Druid") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 2
    toughness = 2
    oracleText = "At the beginning of each upkeep, if this creature is enchanted, create a 1/1 green Saproling creature token."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        effect = Effects.CreateToken(1, 1, setOf(Color.GREEN), setOf("Saproling"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Wayne Reynolds"
        flavorText = "\"Don't mistake my creations for mere vegetation. They are my children, loyal and fierce.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2908c551-6798-4f05-826b-714b4ef131f7.jpg?1783940610"
        ruling("2012-06-01", "Notably, if Dreampod Druid leaves the battlefield while its ability is on the stack, that ability will use Dreampod Druid’s last known information to determine whether or not it was enchanted. If it was enchanted when it left the battlefield, the ability will resolve and create a Saproling.")
        ruling("2012-06-01", "Dreampod Druid’s ability checks to see if it’s enchanted at the beginning of each upkeep. If it’s not, the ability won’t trigger. If the ability triggers but Dreampod Druid isn’t enchanted when that ability resolves, the ability will do nothing.")
    }
}
