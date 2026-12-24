package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val SealOfTheGuildpact = card("Seal of the Guildpact") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose two colors.\n" +
        "Each spell you cast costs {1} less to cast for each of the chosen colors it is."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR, colorCount = 2))

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any),
            modification = CostModification.ReduceGenericBy(CostReductionSource.ChosenColorsOfSpell),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Franz Vohwinkel"
        flavorText = "\"I'd rather see the guilds contend together with words in the halls of power, than in the streets with swords.\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6188abb-2402-4ac8-96e9-d4ee8d52ef1b.jpg?1783938104"
        ruling("2015-11-04", "If a spell you cast has {X} in its mana cost, you choose the value of X before calculating the spell's total cost. For example, if that spell's mana cost is {X}{R}{G} and you've chosen red and green, you could choose 5 as the value of X and pay {3}{R}{G} to cast the spell.")
        ruling("2015-11-04", "If there are additional costs to cast a spell, or if the cost to cast a spell is increased by an effect (such as the one created by Thalia, Guardian of Thraben's ability), apply those increases before applying cost reductions.")
        ruling("2015-11-04", "Seal of the Guildpact's last ability doesn't change the mana cost or mana value of any spell. It changes only the total cost you pay.")
        ruling("2015-11-04", "You must choose two different colors.")
        ruling("2015-11-04", "The cost reduction can apply to alternative costs such as evoke costs.")
        ruling("2015-11-04", "Seal of the Guildpact's last ability can't reduce the amount of colored mana you pay for a spell. It reduces only the generic component of that cost.")
    }
}
