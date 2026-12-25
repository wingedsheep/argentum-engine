package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbilityScope
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

val HandToHand = card("Hand to Hand") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "During combat, players can't cast instant spells or activate abilities that aren't mana abilities."

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Instant,
            condition = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false)
        )
    }

    staticAbility {
        ability = PlayersCantActivateAbilities(
            affected = Player.Each,
            condition = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false),
            abilities = ActivatedAbilityScope.NON_MANA,
            anyZone = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "180"
        artist = "Carl Frank"
        flavorText = "The match between Tahngarth and Greven was close only in the mind of the minotaur."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af4cb86a-db01-4d9a-99e9-bb50ce23507f.jpg?1783946629"
    }
}
