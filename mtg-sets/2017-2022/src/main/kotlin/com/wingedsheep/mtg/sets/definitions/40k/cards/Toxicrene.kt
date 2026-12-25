package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Toxicrene = card("Toxicrene") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 2
    toughness = 4
    oracleText = "Reach, deathtouch\n" +
        "Hypertoxic Miasma — All lands have \"{T}: Add one mana of any color\" and lose all other abilities."

    keywords(Keyword.REACH, Keyword.DEATHTOUCH)

    staticAbility {
        ability = LoseAllAbilities(GroupFilter.AllLands)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Tap, effect = Effects.AddAnyColorMana(),
                timing = TimingRule.ManaAbility, isManaAbility = true
            ),
            filter = GroupFilter.AllLands
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101★"
        artist = "Logan Feliciano"
        flavorText = "It emits a stinking cloud composed of millions of nascent microscopic organisms, each possessing a fragment of predatory sentience."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72e05f1d-fdd5-44d3-ab8e-b31d61c6bd76.jpg?1783920868"
        ruling("2022-10-07", "If a permanent has an ability that causes itself to be a land, such as that of Ashaya, Soul of the Wild, that ability will apply to it even though it loses that ability due to Toxicrene. This is because type-changing effects are always applied before any effects that add or remove abilities. It will still have \"{T}: Add one mana of any color\" and lose all other abilities.")
    }
}
